import java.util.*;

public class project2{
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        int totalScore = 0;
        int rounds = 3; // number of rounds
        int maxAttempts = 10; // attempts per round

        System.out.println("🎮 Welcome to Guess the Number Game!");
        System.out.println("You have " + rounds + " rounds to play.");
        System.out.println("Each round: Guess the number between 1 and 100.");
        System.out.println("You get " + maxAttempts + " attempts per round.\n");

        for (int round = 1; round <= rounds; round++) {
            int numberToGuess = (int)(Math.random() * 100 + 1);
            int attempts = 0;
            boolean guessedCorrectly = false;

            System.out.println("🔹 Round " + round + " begins!");

            while (attempts < maxAttempts) {
                System.out.print("Enter your guess (1-100): ");
                int userGuess = sc.nextInt();
                attempts++;

                if (userGuess == numberToGuess) {
                    System.out.println("✅ Correct! You guessed the number in " + attempts + " attempts.");
                    int roundScore = (maxAttempts - attempts + 1) * 10; 
                    totalScore += roundScore;
                    System.out.println("You earned " + roundScore + " points this round.\n");
                    guessedCorrectly = true;
                    break;
                } else if (userGuess > numberToGuess) {
                    System.out.println("Too high! Try again.");
                } else {
                    System.out.println("Too low! Try again.");
                }
            }

            if (!guessedCorrectly) {
                System.out.println("❌ Out of attempts! The number was: " + numberToGuess);
                System.out.println("No points earned this round.\n");
            }
        }

        System.out.println("🏆 Game Over! Your final score: " + totalScore);
        sc.close();
    }
}
