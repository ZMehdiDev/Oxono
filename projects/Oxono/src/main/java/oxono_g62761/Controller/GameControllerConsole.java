package oxono_g62761.Controller;

import oxono_g62761.Model.*;
import oxono_g62761.Model.Command.CommandMgr;

import java.util.Stack;

/**
 * This class manages the interaction between players.
 * It contains the logic for orchestrating the player's turns, and delegating game rules to the model.
 */
public class GameControllerConsole {

    private final Game game;
    private final CommandMgr commandMgr;

    // Constructor
    public GameControllerConsole() {
        this.game = new Game();
        this.commandMgr = new CommandMgr();
    }

    public void play() {
        game.displayMessage("Welcome in Oxono");
        // Display initial board
        game.displayBoard();

        // While the game is not won, keep playing
        while (!game.isWin()) {
            game.play();
            game.displayBoard();
        }
        // Display end game message
    }
}
