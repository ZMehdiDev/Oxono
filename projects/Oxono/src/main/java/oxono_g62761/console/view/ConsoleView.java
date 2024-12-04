package oxono_g62761.console.view;

import oxono_g62761.model.entities.Pawn;
import oxono_g62761.model.entities.Player;
import oxono_g62761.model.observer.Observer;

import java.util.Scanner;

/**
 * Displays the state of the game and handles user interactions via the console.
 * Implements the Observer pattern to react to updates in the game's state.
 */
public class ConsoleView implements Observer {

    private final Scanner scan = new Scanner(System.in);

    /**
     * Displays the current state of the game board.
     *
     * @param board The 2D array representing the game board.
     */
    public void displayBoard(Pawn[][] board) {
        int rows = board.length;
        int cols = board[0].length;

        // Display column numbers
        System.out.print("    ");
        for (int col = 1; col <= cols; col++) {
            System.out.print(" " + col + "  ");
        }
        System.out.println();

        // Display board structure
        System.out.print("   +");
        for (int col = 0; col < cols; col++) {
            System.out.print("===+");
        }
        System.out.println();

        // Display rows with their respective content
        for (int row = 0; row < rows; row++) {
            System.out.print(" " + (row + 1) + " |");
            for (int col = 0; col < cols; col++) {
                if (board[row][col] != null) {
                    System.out.print(" " + board[row][col].getDisplayValue() + " |");
                } else {
                    System.out.print("   |");
                }
            }
            System.out.println();

            // Display row separator
            System.out.print("   +");
            for (int col = 0; col < cols; col++) {
                System.out.print("===+");
            }
            System.out.println();
        }
    }

    /**
     * Displays a welcome message at the start of the game.
     */
    public void displayWelcomeMessage() {
        System.out.println("Welcome to the Oxono game");
        System.out.println("==========================");
    }

    /**
     * Displays the current player's information.
     *
     * @param player The player whose turn it is.
     */
    public void displayCurrentPlayer(Player player) {
        System.out.println("Current player: " + player.getColor());
    }

    /**
     * Displays a generic message.
     *
     * @param message The message to display.
     */
    public void displayMessage(String message) {
        System.out.println(message);
    }

    /**
     * Displays an error message in the console.
     *
     * @param error The error message to display.
     */
    public void displayError(String error) {
        System.err.println(error);
    }

    /**
     * Captures and validates a string input from the user.
     *
     * @param prompt The prompt message to display.
     * @return The user's input as a string.
     */
    public String captureInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scan.nextLine().trim();

            // Ensure the input is not a numeric value
            try {
                Integer.parseInt(input);
                System.err.println("Invalid input. Please enter a valid string, not a number.");
            } catch (NumberFormatException e) {
                return input; // Valid string input
            }
        }
    }

    /**
     * Captures and validates an integer input from the user.
     *
     * @param message The prompt message to display.
     * @return A valid integer input from the user.
     */
    public int capturePos(String message) {
        while (true) {
            System.out.print(message);
            try {
                return Integer.parseInt(scan.nextLine().trim()); // Valid integer input
            } catch (NumberFormatException e) {
                System.err.println("Invalid input. Please enter a valid integer.");
            }
        }
    }

    /**
     * Reacts to updates in the game state. Updates the console display when notified.
     *
     * @param data The updated game data, expected to be a 2D array of Pawns.
     */
    @Override
    public void update(Object data) {
        if (data instanceof Pawn[][] board) {
            System.out.println("ConsoleView: The game state has been updated.");
        } else {
            displayError("Unsupported update data type.");
        }
    }
}
