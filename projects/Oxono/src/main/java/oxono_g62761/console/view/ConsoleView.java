package oxono_g62761.console.view;

import oxono_g62761.console.controller.ConsoleController;
import oxono_g62761.model.entities.Pawn;
import oxono_g62761.model.entities.Player;

import java.util.Scanner;

/**
 *
 * Display the information's state of the board and the game
 *
 */
public class ConsoleView {

    private final Scanner scan = new Scanner(System.in);

    /**
     * Display the actual state of the board
     */
    public void displayBoard(Pawn[][] board) {


        int rows = board.length;
        int cols = board[0].length;

        System.out.print("    ");
        for (int col = 1; col <= cols; col++) {
            System.out.print(" " + col + "  ");
        }
        System.out.println();

        System.out.print("   +");
        for (int col = 0; col < cols; col++) {
            System.out.print("===+");
        }
        System.out.println();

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

            System.out.print("   +");
            for (int col = 0; col < cols; col++) {
                System.out.print("===+");
            }
            System.out.println();
        }
    }

    /**
     * Display a message
     */
    public void displayWelcomeMessage(){
        System.out.println("Welcome to the Oxono game");
    }

    public void displayCurrentPlayer(Player player){
        System.out.println("Current player: "+ player.getColor());
    }

    public void displayMessage(String message) {
        System.out.println(message);
    }

    public void displayError(String error) {
        System.err.println(error);
    }

    public String captureInput(String prompt) {
        System.out.print(prompt);
        return scan.nextLine();
    }

    public int capturePos(String message){
        int pos = scan.nextInt();
        scan.nextLine();
        return pos;
    }

}