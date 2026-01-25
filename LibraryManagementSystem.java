import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.regex.Pattern;

public class LibraryManagementSystem extends JFrame {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/librarydb?serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "root";

    private static final int MAX_BORROW_DAYS = 60;
    private static final double FINE_PER_DAY = 1.0;

    private String currentUser;

    private DefaultTableModel booksModel, borrowModel;
    private JTable booksTable, borrowTable;
    private JTextField tfBookId, tfDays;
    private JSpinner spQty;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LibraryManagementSystem::login);
    }

    private static void login() {
        String id = JOptionPane.showInputDialog(
                null,
                "Enter User ID (1602-24-733-131 to 195)", "Login",
                JOptionPane.PLAIN_MESSAGE);

        if (id == null) System.exit(0);

        if (!Pattern.matches("1602-24-733-(13[1-9]|14[0-9]|15[0-9]|16[0-9]|17[0-9]|18[0-9]|19[0-5])", id)) {
            JOptionPane.showMessageDialog(null, "Invalid User ID");
            login();
            return;
        }

        new LibraryManagementSystem(id).setVisible(true);
    }

    public LibraryManagementSystem(String user) {
        currentUser = user;
        setTitle("Library Fine Management System");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        ensureSchema();
        initUI();
        loadBooks();
        loadBorrowRecords();
    }

    private void initUI() {
        JMenuBar bar = new JMenuBar();
        JMenu admin = new JMenu("Admin");
        admin.setVisible(currentUser.endsWith("195"));

        JMenuItem reset = new JMenuItem("Reset Database");
        reset.addActionListener(e -> resetDB());
        admin.add(reset);

        bar.add(admin);
        setJMenuBar(bar);

        booksModel = new DefaultTableModel(
                new String[]{"ID", "Title", "Author", "Category", "Total", "Available"}, 0);
        booksTable = new JTable(booksModel);

        borrowModel = new DefaultTableModel(
                new String[]{"Borrow ID", "Book", "Qty", "Borrow Date",
                        "Due Date", "Return Date", "Fine"}, 0);
        borrowTable = new JTable(borrowModel);

        JSplitPane split = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(booksTable),
                new JScrollPane(borrowTable));
        split.setDividerLocation(350);

        JPanel bottom = new JPanel();
        tfBookId = new JTextField(5);
        tfDays = new JTextField(4);
        spQty = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));

        JButton borrow = new JButton("Borrow");
        JButton ret = new JButton("Return");

        borrow.addActionListener(e -> borrowBook());
        ret.addActionListener(e -> returnBook());

        bottom.add(new JLabel("Book ID"));
        bottom.add(tfBookId);
        bottom.add(new JLabel("Days"));
        bottom.add(tfDays);
        bottom.add(new JLabel("Qty"));
        bottom.add(spQty);
        bottom.add(borrow);
        bottom.add(ret);

        add(split, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    private void ensureSchema() {
        try (Connection c = connect(); Statement s = c.createStatement()) {

            s.execute("""
                CREATE TABLE IF NOT EXISTS books(
                id INT PRIMARY KEY,
                title VARCHAR(200),
                author VARCHAR(200),
                category VARCHAR(100),
                total_qty INT,
                available_qty INT)
            """);

            s.execute("""
                CREATE TABLE IF NOT EXISTS borrow_records(
                id INT AUTO_INCREMENT PRIMARY KEY,
                user_id VARCHAR(50),
                book_id INT,
                quantity INT,
                borrow_date DATE,
                due_date DATE,
                return_date DATE,
                fine DOUBLE DEFAULT 0,
                FOREIGN KEY(book_id) REFERENCES books(id))
            """);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void resetDB() {
        try (Connection c = connect(); Statement s = c.createStatement()) {
            s.execute("DROP TABLE IF EXISTS borrow_records");
            s.execute("DROP TABLE IF EXISTS books");
            ensureSchema();
            JOptionPane.showMessageDialog(this, "Database Reset Successful");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void loadBooks() {
        booksModel.setRowCount(0);
        try (Connection c = connect();
             ResultSet r = c.createStatement().executeQuery("SELECT * FROM books")) {

            while (r.next()) {
                booksModel.addRow(new Object[]{
                        r.getInt(1), r.getString(2), r.getString(3),
                        r.getString(4), r.getInt(5), r.getInt(6)
                });
            }
        } catch (Exception ignored) {}
    }

    private void loadBorrowRecords() {
        borrowModel.setRowCount(0);
        try (Connection c = connect();
             PreparedStatement p = c.prepareStatement("""
                SELECT br.id,b.title,br.quantity,br.borrow_date,
                       br.due_date,br.return_date,br.fine
                FROM borrow_records br
                JOIN books b ON br.book_id=b.id
                WHERE user_id=?
             """)) {

            p.setString(1, currentUser);
            ResultSet r = p.executeQuery();

            while (r.next()) {
                borrowModel.addRow(new Object[]{
                        r.getInt(1), r.getString(2), r.getInt(3),
                        r.getDate(4), r.getDate(5),
                        r.getDate(6), r.getDouble(7)
                });
            }
        } catch (Exception ignored) {}
    }

    private void borrowBook() {
        if (tfBookId.getText().isEmpty() || tfDays.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter Book ID and Days");
            return;
        }

        int bookId = Integer.parseInt(tfBookId.getText());
        int days = Integer.parseInt(tfDays.getText());
        int qty = (int) spQty.getValue();

        if (days <= 0 || days > MAX_BORROW_DAYS) {
            JOptionPane.showMessageDialog(this, "Max borrow days is " + MAX_BORROW_DAYS);
            return;
        }

        try (Connection c = connect()) {
            c.setAutoCommit(false);

            PreparedStatement check = c.prepareStatement(
                    "SELECT available_qty FROM books WHERE id=?");
            check.setInt(1, bookId);
            ResultSet rs = check.executeQuery();

            if (!rs.next() || rs.getInt(1) < qty) {
                JOptionPane.showMessageDialog(this, "Insufficient copies");
                c.rollback();
                return;
            }

            LocalDate today = LocalDate.now();

            PreparedStatement insert = c.prepareStatement(
                    "INSERT INTO borrow_records(user_id,book_id,quantity,borrow_date,due_date) VALUES(?,?,?,?,?)");
            insert.setString(1, currentUser);
            insert.setInt(2, bookId);
            insert.setInt(3, qty);
            insert.setDate(4, Date.valueOf(today));
            insert.setDate(5, Date.valueOf(today.plusDays(days)));
            insert.executeUpdate();

            PreparedStatement update = c.prepareStatement(
                    "UPDATE books SET available_qty=available_qty-? WHERE id=?");
            update.setInt(1, qty);
            update.setInt(2, bookId);
            update.executeUpdate();

            c.commit();
            loadBooks();
            loadBorrowRecords();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Borrow Failed");
        }
    }

    private void returnBook() {
        int row = borrowTable.getSelectedRow();
        if (row == -1) return;

        int id = (int) borrowModel.getValueAt(row, 0);

        try (Connection c = connect()) {
            PreparedStatement p = c.prepareStatement(
                    "SELECT due_date,book_id,quantity,return_date FROM borrow_records WHERE id=?");
            p.setInt(1, id);
            ResultSet r = p.executeQuery();

            if (!r.next() || r.getDate("return_date") != null) {
                JOptionPane.showMessageDialog(this, "Already Returned");
                return;
            }

            LocalDate due = r.getDate("due_date").toLocalDate();
            int book = r.getInt("book_id");
            int qty = r.getInt("quantity");

            long late = Math.max(0, ChronoUnit.DAYS.between(due, LocalDate.now()));
            double fine = late * FINE_PER_DAY;

            c.setAutoCommit(false);

            PreparedStatement upd1 = c.prepareStatement(
                    "UPDATE borrow_records SET return_date=CURDATE(), fine=? WHERE id=?");
            upd1.setDouble(1, fine);
            upd1.setInt(2, id);
            upd1.executeUpdate();

            PreparedStatement upd2 = c.prepareStatement(
                    "UPDATE books SET available_qty=available_qty+? WHERE id=?");
            upd2.setInt(1, qty);
            upd2.setInt(2, book);
            upd2.executeUpdate();

            c.commit();
            JOptionPane.showMessageDialog(this, "Fine: ₹" + fine);

            loadBooks();
            loadBorrowRecords();

        } catch (Exception ignored) {}
    }
}
