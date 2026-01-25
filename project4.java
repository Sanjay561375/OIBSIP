import java.util.*;

// Question class
class Question {
    String questionText;
    String[] options;
    int correctAnswer;

    Question(String questionText, String[] options, int correctAnswer) {
        this.questionText = questionText;
        this.options = options;
        this.correctAnswer = correctAnswer;
    }
}

// User class
class User {
    String userId;
    String password;
    String name;

    User(String userId, String password, String name) {
        this.userId = userId;
        this.password = password;
        this.name = name;
    }

    public boolean authenticate(String id, String pass) {
        return userId.equals(id) && password.equals(pass);
    }

    public void updateProfile(String newName) {
        this.name = newName;
        System.out.println("Profile updated successfully!");
    }

    public void updatePassword(String newPass) {
        this.password = newPass;
        System.out.println("Password updated successfully!");
    }
}

// Exam class
class Exam {
    List<Question> questions;
    Map<Integer, Integer> answers;
    int score;

    Exam(List<Question> questions) {
        this.questions = questions;
        this.answers = new HashMap<>();
        this.score = 0;
    }

    public void startExam(int durationSeconds) {
        Scanner sc = new Scanner(System.in);
        long endTime = System.currentTimeMillis() + durationSeconds * 1000;

        for (int i = 0; i < questions.size(); i++) {
            if (System.currentTimeMillis() > endTime) {
                System.out.println("\nTime up! Auto-submitting...");
                break;
            }

            Question q = questions.get(i);
            System.out.println("\nQ" + (i+1) + ": " + q.questionText);
            for (int j = 0; j < q.options.length; j++) {
                System.out.println((j+1) + ". " + q.options[j]);
            }
            System.out.print("Select option: ");
            int ans = sc.nextInt();
            answers.put(i, ans);

            if (ans == q.correctAnswer) score++;
        }

        System.out.println("\nExam submitted. Your score: " + score + "/" + questions.size());
    }
}

// Main class
public class project4 {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // Demo user
        User user = new User("sanjay", "1234", "Sanjay");

        System.out.println("Welcome to Online Exam System");
        System.out.print("Enter User ID: ");
        String id = sc.nextLine();
        System.out.print("Enter Password: ");
        String pass = sc.nextLine();

        if (user.authenticate(id, pass)) {
            System.out.println("Login Successful!");

            int choice;
            do {
                System.out.println("\nMenu:");
                System.out.println("1. Update Profile");
                System.out.println("2. Update Password");
                System.out.println("3. Start Exam");
                System.out.println("4. Logout");
                System.out.print("Enter choice: ");
                choice = sc.nextInt(); sc.nextLine();

                switch (choice) {
                    case 1:
                        System.out.print("Enter new name: ");
                        String newName = sc.nextLine();
                        user.updateProfile(newName);
                        break;
                    case 2:
                        System.out.print("Enter new password: ");
                        String newPass = sc.nextLine();
                        user.updatePassword(newPass);
                        break;
                    case 3:
                        List<Question> qList = new ArrayList<>();
                        qList.add(new Question("Capital of India?", new String[]{"Delhi","Mumbai","Kolkata","Chennai"}, 1));
                        qList.add(new Question("2+2=?", new String[]{"3","4","5","6"}, 2));
                        Exam exam = new Exam(qList);
                        exam.startExam(30); // 30 seconds timer
                        break;
                    case 4:
                        System.out.println("Session closed. Logged out.");
                        break;
                    default:
                        System.out.println("Invalid choice!");
                }
            } while (choice != 4);
        } else {
            System.out.println("Invalid credentials!");
        }
    }
}