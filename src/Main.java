/*
 * Name: Praveen Paramanathan
 * Date: July 6, 2026
 * Description: A two-player projectile artillery game where players take turns
 * inputting launch power and angles to hit each other's random positions.
 */

import java.util.Scanner;
import java.util.Random;

public class Main {

  // Global Constants to avoid hardcoded numeric literals
  private static final double GRAVITY = 9.81;
  private static final double MIN_POSITION = 0.0;
  private static final double MAX_POSITION = 120.0;
  private static final double MIN_POWER = 1.0;
  private static final double MAX_POWER = 1000.0;
  private static final double MIN_ANGLE = 0.0;
  private static final double MAX_ANGLE = 180.0;
  private static final double HIT_THRESHOLD = 1.0;

  // Class-level Scanner for user input
  private static final Scanner input = new Scanner(System.in);

  public static void main(String[] args) {
    String p1Name = "";
    String p2Name = "";
    int p1Score = 0;
    int p2Score = 0;
    String playAgain = "yes";

    System.out.println("Welcome to the Projectile Artillery Simulation Game!");

    // Request names for each player
    System.out.print("Enter Name for Player 1: ");
    p1Name = input.next();
    System.out.print("Enter Name for Player 2: ");
    p2Name = input.next();

    // Game loop controlled by user decision
    while (!playAgain.equalsIgnoreCase("no")) {
      int winner = runGame(p1Name, p2Name);

      if (winner == 1) {
        p1Score++;
        System.out.println("\n*** " + p1Name + " wins this round! ***");
      } else {
        p2Score++;
        System.out.println("\n*** " + p2Name + " wins this round! ***");
      }

      // Display current scoreboard
      System.out.println("\n--- Current Standings ---");
      System.out.println(p1Name + ": " + p1Score + " points");
      System.out.println(p2Name + ": " + p2Score + " points");
      System.out.println("-------------------------");

      System.out.print("Would you like to play another game? (yes/no): ");
      playAgain = input.next();
    }

    System.out.println("\nThank you for playing! Final Score - " + p1Name + ": " + p1Score + " | " + p2Name + ": " + p2Score);
  }

  // Prompt and validate the user's power/velocity value
  public static double getPower() {
    double power = 0.0;
    boolean isValid = false;

    while (!isValid) {
      System.out.print("Enter power/velocity value (" + MIN_POWER + " - " + MAX_POWER + "): ");
      if (input.hasNextDouble()) {
        power = input.nextDouble();
        if (power >= MIN_POWER && power <= MAX_POWER) {
          isValid = true;
        } else {
          System.out.println("Invalid range. Please try again.");
        }
      } else {
        System.out.println("Invalid input type. Please enter a number.");
        input.next(); // Clear the invalid token
      }
    }

    return power; // Single return statement
  }

  // Prompt and validate the user's launch angle
  public static double getAngle() {
    double angle = 0.0;
    boolean isValid = false;

    while (!isValid) {
      System.out.print("Enter initial projectile angle in degrees (" + MIN_ANGLE + " - " + MAX_ANGLE + "): ");
      if (input.hasNextDouble()) {
        angle = input.nextDouble();
        if (angle >= MIN_ANGLE && angle <= MAX_ANGLE) {
          isValid = true;
        } else {
          System.out.println("Invalid range. Please try again.");
        }
      } else {
        System.out.println("Invalid input type. Please enter a number.");
        input.next(); // Clear the invalid token
      }
    }

    return angle; // Single return statement
  }

  // Calculate where the shot lands using physics equations
  public static double getShot(double startingX) {
    double v0 = getPower();
    double degrees = getAngle();

    // Convert degrees to radians for standard Java Math library functions
    double theta = Math.toRadians(degrees);

    // Calculate time of flight (t) when dy <= 0 (ignoring t = 0)
    // Formula: t = (2 * v0 * sin(theta)) / g
    double t = (2.0 * v0 * Math.sin(theta)) / GRAVITY;

    // Calculate final horizontal landing position
    // Formula: x = (v0 * cos(theta) * t) + startingX
    double landingX = (v0 * Math.cos(theta) * t) + startingX;

    return landingX; // Single return statement
  }

  // Orchestrates a single game match
  public static int runGame(String player1, String player2) {
    Random rand = new Random();

    // Generate random positions between 0 and 120
    double p1X = MIN_POSITION + (MAX_POSITION - MIN_POSITION) * rand.nextDouble();
    double p2X = MIN_POSITION + (MAX_POSITION - MIN_POSITION) * rand.nextDouble();

    int winner = 0;
    boolean gameOver = false;
    int currentTurn = 1; // 1 for Player 1, 2 for Player 2

    System.out.println("\n=== Match Started ===");
    System.out.println(player1 + " is stationed at x = " + String.format("%.2f", p1X));
    System.out.println(player2 + " is stationed at x = " + String.format("%.2f", p2X));
    System.out.println();

    while (!gameOver) {
      if (currentTurn == 1) {
        System.out.println(">>> " + player1 + "'s Turn to Fire! <<<");
        double shotTarget = p2X;
        double resultX = getShot(p1X);

        System.out.println("The shot landed at x = " + String.format("%.2f", resultX));
        double distance = Math.abs(resultX - shotTarget);
        System.out.println("Distance from target: " + String.format("%.2f", distance) + "\n");

        if (distance < HIT_THRESHOLD) {
          winner = 1;
          gameOver = true;
        } else {
          currentTurn = 2; // Switch turns
        }
      } else {
        System.out.println(">>> " + player2 + "'s Turn to Fire! <<<");
        double shotTarget = p1X;
        double resultX = getShot(p2X);

        System.out.println("The shot landed at x = " + String.format("%.2f", resultX));
        double distance = Math.abs(resultX - shotTarget);
        System.out.println("Distance from target: " + String.format("%.2f", distance) + "\n");

        if (distance < HIT_THRESHOLD) {
          winner = 2;
          gameOver = true;
        } else {
          currentTurn = 1; // Switch turns
        }
      }
    }

    return winner; // Single return statement
  }
}