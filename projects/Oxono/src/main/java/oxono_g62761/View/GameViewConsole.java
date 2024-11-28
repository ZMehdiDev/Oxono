package oxono_g62761.View;

/**
 * This class is responsible for displaying the game board and messages to the console.
 */
public class GameViewConsole {

    /**
     * Displays a message to the console.
     *
     * @param message The message to display.
     */
    public void printMessage(String message) {
        System.out.println(message);
    }

    /**
     * Displays the current state of the game board.
     *
     * @param boardRepresentation The representation of the board as a string.
     */
    public void displayBoard(String boardRepresentation) {
        System.out.println(boardRepresentation);
    }

    /**
     * Displays an error message to the console.
     *
     * @param errorMessage The error message to display.
     */
    public void printError(String errorMessage) {
        System.err.println(errorMessage);
    }
}
