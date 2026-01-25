import java.util.*;

// Reservation class
class Reservation {
    String pnr;
    String passengerName;
    int age;
    String trainNumber;
    String trainName;
    String classType;
    String dateOfJourney;
    String from;
    String to;

    Reservation(String pnr, String passengerName, int age, String trainNumber,
                String trainName, String classType, String dateOfJourney,
                String from, String to) {
        this.pnr = pnr;
        this.passengerName = passengerName;
        this.age = age;
        this.trainNumber = trainNumber;
        this.trainName = trainName;
        this.classType = classType;
        this.dateOfJourney = dateOfJourney;
        this.from = from;
        this.to = to;
    }

    @Override
    public String toString() {
        return "PNR: " + pnr + "\nPassenger: " + passengerName + " (Age: " + age + ")\n"
                + "Train: " + trainNumber + " - " + trainName + "\nClass: " + classType
                + "\nJourney Date: " + dateOfJourney + "\nFrom: " + from + " To: " + to;
    }
}

// DatabaseManager (simulated with HashMap)
class DatabaseManager {
    private Map<String, Reservation> reservations = new HashMap<>();

    public void insertReservation(Reservation r) {
        reservations.put(r.pnr, r);
    }

    public Reservation getReservation(String pnr) {
        return reservations.get(pnr);
    }

    public void cancelReservation(String pnr) {
        reservations.remove(pnr);
    }
}

// Login class
class Login {
    private String userId = "admin";
    private String password = "1234";

    public boolean authenticate(String id, String pass) {
        return userId.equals(id) && password.equals(pass);
    }
}

// ReservationSystem class
class ReservationSystem {
    private DatabaseManager db;
    private Scanner sc;

    ReservationSystem(DatabaseManager db) {
        this.db = db;
        this.sc = new Scanner(System.in);
    }

    public void makeReservation() {
        System.out.print("Enter Passenger Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Age: ");
        int age = sc.nextInt(); sc.nextLine();
        System.out.print("Enter Train Number: ");
        String trainNo = sc.nextLine();
        String trainName = "Express Train"; // auto-filled for demo
        System.out.print("Enter Class Type: ");
        String classType = sc.nextLine();
        System.out.print("Enter Date of Journey: ");
        String date = sc.nextLine();
        System.out.print("From: ");
        String from = sc.nextLine();
        System.out.print("To: ");
        String to = sc.nextLine();

        String pnr = UUID.randomUUID().toString().substring(0, 8); // generate PNR
        Reservation r = new Reservation(pnr, name, age, trainNo, trainName, classType, date, from, to);
        db.insertReservation(r);

        System.out.println("\nReservation Successful!");
        System.out.println("Your PNR: " + pnr);
    }

    public void cancelReservation() {
        System.out.print("Enter PNR Number: ");
        String pnr = sc.nextLine();
        Reservation r = db.getReservation(pnr);
        if (r != null) {
            System.out.println("\nTicket Details:\n" + r);
            System.out.print("Confirm Cancellation? (Y/N): ");
            String confirm = sc.nextLine();
            if (confirm.equalsIgnoreCase("Y")) {
                db.cancelReservation(pnr);
                System.out.println("Ticket Cancelled Successfully!");
            } else {
                System.out.println("Cancellation Aborted.");
            }
        } else {
            System.out.println("Invalid PNR Number!");
        }
    }
}

// Main class 
public class project1 {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Login login = new Login();
        DatabaseManager db = new DatabaseManager();
        ReservationSystem rs = new ReservationSystem(db);

        System.out.println("Welcome to Online Reservation System");
        System.out.print("Enter User ID: ");
        String id = sc.nextLine();
        System.out.print("Enter Password: ");
        String pass = sc.nextLine();

        if (login.authenticate(id, pass)) {
            System.out.println("Login Successful!");
            int choice;
            do {
                System.out.println("\nChoose an option:");
                System.out.println("1. Make Reservation");
                System.out.println("2. Cancel Reservation");
                System.out.println("3. Quit");
                System.out.print("Enter choice: ");
                choice = sc.nextInt(); sc.nextLine();

                switch (choice) {
                    case 1: rs.makeReservation(); break;
                    case 2: rs.cancelReservation(); break;
                    case 3: System.out.println("Thank you for using Online Reservation System!"); break;
                    default: System.out.println("Invalid choice!");
                }
            } while (choice != 3);
        } else {
            System.out.println("Invalid credentials!");
        }
    }
}
