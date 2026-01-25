import java.util.*;

// Transaction class
class Transaction {
    String type;
    double amount;
    Date date;

    Transaction(String type, double amount) {
        this.type = type;
        this.amount = amount;
        this.date = new Date();
    }

    @Override
    public String toString() {
        return type + ": " + amount + " on " + date;
    }
}

// BankAccount class
class BankAccount {
    private double balance;
    private List<Transaction> history;

    BankAccount(double initialBalance) {
        this.balance = initialBalance;
        this.history = new ArrayList<>();
    }

    public void deposit(double amount) {
        balance += amount;
        history.add(new Transaction("Deposit", amount));
        System.out.println("Deposit successful. Current Balance: " + balance);
    }

    public void withdraw(double amount) {
        if (amount <= balance) {
            balance -= amount;
            history.add(new Transaction("Withdraw", amount));
            System.out.println("Withdrawal successful. Current Balance: " + balance);
        } else {
            System.out.println("Insufficient balance!");
        }
    }

    public void transfer(BankAccount target, double amount) {
        if (amount <= balance) {
            balance -= amount;
            target.balance += amount;
            history.add(new Transaction("Transfer to another account", amount));
            System.out.println("Transfer successful. Current Balance: " + balance);
        } else {
            System.out.println("Insufficient balance!");
        }
    }

    public void showHistory() {
        if (history.isEmpty()) {
            System.out.println("No transactions yet.");
        } else {
            for (Transaction t : history) {
                System.out.println(t);
            }
        }
    }

    public double getBalance() {
        return balance;
    }
}

// User class
class User {
    private String userId;
    private String pin;
    private BankAccount account;

    User(String userId, String pin, double initialBalance) {
        this.userId = userId;
        this.pin = pin;
        this.account = new BankAccount(initialBalance);
    }

    public boolean authenticate(String enteredId, String enteredPin) {
        return userId.equals(enteredId) && pin.equals(enteredPin);
    }

    public BankAccount getAccount() {
        return account;
    }
}

// ATM class
class ATM {
    private User user;
    private Scanner sc;

    ATM(User user) {
        this.user = user;
        this.sc = new Scanner(System.in);
    }

    public void start() {
        System.out.println("Welcome to Java ATM");
        System.out.print("Enter User ID: ");
        String id = sc.nextLine();
        System.out.print("Enter PIN: ");
        String pin = sc.nextLine();

        if (user.authenticate(id, pin)) {
            System.out.println("Login Successful!");
            menu();
        } else {
            System.out.println("Invalid credentials!");
        }
    }

    private void menu() {
        int choice;
        do {
            System.out.println("\nChoose an option:");
            System.out.println("1. Transaction History");
            System.out.println("2. Withdraw");
            System.out.println("3. Deposit");
            System.out.println("4. Transfer");
            System.out.println("5. Quit");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    user.getAccount().showHistory();
                    break;
                case 2:
                    System.out.print("Enter amount to withdraw: ");
                    double w = sc.nextDouble();
                    user.getAccount().withdraw(w);
                    break;
                case 3:
                    System.out.print("Enter amount to deposit: ");
                    double d = sc.nextDouble();
                    user.getAccount().deposit(d);
                    break;
                case 4:
                    System.out.print("Enter amount to transfer: ");
                    double t = sc.nextDouble();
                    // For demo, transfer to a dummy account
                    BankAccount dummy = new BankAccount(0);
                    user.getAccount().transfer(dummy, t);
                    break;
                case 5:
                    System.out.println("Thank you for using Java ATM!");
                    break;
                default:
                    System.out.println("Invalid choice!");
            }
        } while (choice != 5);
    }
}

// Main class
public class project3 {
    public static void main(String[] args) {
        User demoUser = new User("12345", "6789", 10000);
        ATM atm = new ATM(demoUser);
        atm.start();
    }
}