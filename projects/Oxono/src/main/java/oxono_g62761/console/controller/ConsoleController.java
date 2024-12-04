package oxono_g62761.console.controller;

import oxono_g62761.console.view.ConsoleView;
import oxono_g62761.model.command.InsertCmd;
import oxono_g62761.model.command.MoveCmd;
import oxono_g62761.model.entities.*;
import oxono_g62761.model.facade.ModelFacade;
import oxono_g62761.model.strategy.RandomStrategy;
import oxono_g62761.model.strategy.Strategy;

import java.util.Map;

/**
 *
 * Manage the user interactions (with ConsoleView)
 * , the actions on the model (with ModelFacade)
 * and the user's input
 *
 */
public class ConsoleController {

    private final ModelFacade modelFacade; // Facade for interacting with the game logic
    private final ConsoleView consoleView; // Handles console-based user interactions

    /**
     * Constructs a new ConsoleController, initializing the model and view components.
     */
    public ConsoleController() {
        this.modelFacade = new ModelFacade();
        this.consoleView = new ConsoleView();
        this.modelFacade.addObserver(consoleView);

    }

    /**
     * Initialize and manage the procedure of the game
     */
    public void startGame() {
        consoleView.displayWelcomeMessage();

        boolean isBotMode = isABot();

        if (isBotMode){
            do {
                consoleView.displayBoard(modelFacade.getBoardState());
                Player currentPlayer = modelFacade.getCurrentPlayer();
                if (currentPlayer.isHuman()) {
                    handleMoveTotem();
                    consoleView.displayBoard(modelFacade.getBoardState());
                    handleInsertToken();
                    modelFacade.switchPlayer();
                    displayPlayerTokens();
                } else {
                    handleAutomatedPlayer();
                    modelFacade.switchPlayer();
                    consoleView.displayBoard(modelFacade.getBoardState());
                    displayPlayerTokens();
                }
            }while (isBoardFull());
        }else {
            do {
                consoleView.displayBoard(modelFacade.getBoardState());
                handleMoveTotem();
                consoleView.displayBoard(modelFacade.getBoardState());
                handleInsertToken();
                modelFacade.switchPlayer();
                displayPlayerTokens();
            } while (isBoardFull());

        }
        consoleView.displayMessage("Game Over! Thanks for playing.");
    }


    /**
     * Handles the movement of a totem for the current player.
     * Supports undo/redo functionality.
     */
    public void handleMoveTotem() {

        consoleView.displayCurrentPlayer(modelFacade.getCurrentPlayer());

        Totem totem = null;
        boolean undoHappen = false;
        boolean redoHappend = false;
        boolean isPosOk = false;


        boolean isATotemPlay = false;
        while (!isATotemPlay) {
            //Asking for a totem position
            while (totem == null && !redoHappend) {
                if (undoHappen) {
                    consoleView.displayMessage("Enter redo if you want to redo your last undone action: ");
                }
                String choice = consoleView.captureInput("Totem X or Totem O: ");
                switch (choice) {
                    case "X", "x" -> {
                        totem = modelFacade.getTotemBySymbol(Symbol.X);
                        isPosOk = false;
                    }
                    case "O", "o" -> {
                        totem = modelFacade.getTotemBySymbol(Symbol.O);
                        isPosOk = false;
                    }
                    case "redo" -> {
                        if (undoHappen) {
                            redoLastCommand();
                            consoleView.displayBoard(modelFacade.getBoardState());
                            redoHappend = true;
                            isPosOk = true;
                            isATotemPlay = true;
                        } else {
                            consoleView.displayError("Invalid choice, please enter a valid totem");
                        }
                    }
                    default -> consoleView.displayError("Invalid choice, please enter a valid totem");
                }
            }
            //Asking a position for the totem
            consoleView.displayMessage("Now, choose a position for your totem: ");
            while (!isPosOk) {
                int posX = consoleView.capturePos("Enter a valid X position: ");
                int posY = consoleView.capturePos("Now a Y valid position: ");
                Position targetPos = new Position(posX - 1, posY - 1);
                try {
                    Position totemPos = modelFacade.getTotemPosition(totem);
                    MoveCmd moveCmd = new MoveCmd(modelFacade, totemPos, targetPos, totem);
                    modelFacade.doAction(moveCmd);
                    isPosOk = true;

                    consoleView.displayMessage("Totem moved successfully to (" + posX + ", " + posY + ").");

                    consoleView.displayMessage("If you want to undo your last command enter 'undo'.");
                    consoleView.displayMessage("Otherwise just press enter:");

                    while (true) {
                        String choice = consoleView.captureInput("");
                        if (choice.isEmpty()) {
                            isATotemPlay = true;
                            break;
                        } else if (choice.equalsIgnoreCase("undo")) {
                            undoLastCommand();
                            consoleView.displayBoard(modelFacade.getBoardState());
                            totem = null;
                            undoHappen = true;
                            break;
                        } else {
                            consoleView.displayError("Invalid input. Please enter 'undo' or press 'Enter'.");
                        }
                    }
                } catch (IllegalArgumentException e) {
                    consoleView.displayError(e.getMessage());
                }
            }
        }
    }

    /**
     * Handles the insertion of a token for the current player.
     * Supports undo/redo functionality.
     */
    public void handleInsertToken() {
        boolean undoHappen = false;

        boolean isInsertOk = false;
        while (!isInsertOk) {
            consoleView.displayMessage("Perfect, now place a token");
            if (undoHappen) {
                consoleView.displayMessage("If you want to redo your last undone action, enter 'redo'");
                consoleView.displayMessage("Otherwise just press enter: ");

                while (true) {
                    String choice = consoleView.captureInput("");
                    if (choice.isEmpty()) {
                        break;
                    } else if (choice.equals("redo")) {
                        redoLastCommand();
                        consoleView.displayBoard(modelFacade.getBoardState());
                        return;
                    } else {
                        consoleView.displayError("Invalid input, Please enter 'redo' or press 'Enter'");
                    }
                }
            }
            int posX = consoleView.capturePos("Enter your X position: ");
            int posY = consoleView.capturePos("Now the Y position: ");

            Position targetPos = new Position(posX - 1, posY - 1);

            try {
                InsertCmd insertCmd = new InsertCmd(modelFacade, targetPos);
                modelFacade.doAction(insertCmd);
                consoleView.displayMessage("Token placed successfully at (" + posX + ", " + posY + ").");
                consoleView.displayBoard(modelFacade.getBoardState());

                consoleView.displayMessage("If you want to undo your last command enter 'undo'.");
                consoleView.displayMessage("Otherwise just press enter:");

                while (true) {
                    String choice = consoleView.captureInput("");
                    if (choice.isEmpty()) {
                        isInsertOk = true;

                        if (checkVictory(targetPos)) {
                            consoleView.displayBoard(modelFacade.getBoardState());
                            System.exit(0);
                        }
                        break;
                    } else if (choice.equalsIgnoreCase("undo")) {
                        undoLastCommand();
                        consoleView.displayBoard(modelFacade.getBoardState());
                        undoHappen = true;
                        break;
                    } else {
                        consoleView.displayError("Invalid input. Please enter 'undo' or press 'Enter'.");
                    }
                }
            } catch (IllegalArgumentException e) {
                consoleView.displayError(e.getMessage());
            }
        }
    }

    /**
     * Displays the available tokens for the current player.
     */
    private void displayPlayerTokens() {
        Player currentPlayer = modelFacade.getCurrentPlayer();

        Map<Symbol, Long> tokenCounts = currentPlayer.getTokenCounts();

        consoleView.displayMessage("Tokens available for player " + currentPlayer.getColor() + ":");
        for (Map.Entry<Symbol, Long> entry : tokenCounts.entrySet()) {
            consoleView.displayMessage("- " + entry.getKey() + ": " + entry.getValue());
        }
    }

    /**
     * Checks if the last move resulted in a win.
     *
     * @param lastMove The position of the last move.
     * @return True if the current player has won, false otherwise.
     */
    private boolean checkVictory(Position lastMove) {
        if (modelFacade.checkWin(lastMove)) {
            consoleView.displayMessage("Congratulations! Player " + modelFacade.getCurrentPlayer().getColor() + " has won the game!");
            return true;
        }
        return false;
    }

    /**
     * Undo the last command
     */
    public void undoLastCommand() {
        try {
            modelFacade.undoAction();
            consoleView.displayMessage("Last action undone.");
        } catch (IllegalArgumentException e) {
            consoleView.displayError("No actions to undo.");
        }
    }

    /**
     * Redo the last Command
     */
    public void redoLastCommand() {
        try {
            modelFacade.redoAction();
            consoleView.displayMessage("Action redone.");
        } catch (IllegalArgumentException e) {
            consoleView.displayError("No actions to redo.");
        }
    }

    /**
     * Check if the board is full
     *
     * @return True if the board is full, otherwise false
     */
    public boolean isBoardFull() {
        return modelFacade.isBoardFull();
    }

    /**
     * Handles an automated player's turn using the assigned strategy.
     */
    private void handleAutomatedPlayer() {
        Player currentPlayer = modelFacade.getCurrentPlayer();
        if (!currentPlayer.isHuman()) {
            consoleView.displayMessage("Automated player " + currentPlayer.getColor() + " is thinking...");

            Strategy strategy = currentPlayer.getStrategy();

            try {
                Totem totem = strategy.chooseTotem();
                if (totem == null) {
                    throw new IllegalStateException("Strategy did not return a valid totem.");
                }
                consoleView.displayMessage("Automated player chose totem: " + totem.getSymbol());

                Position totemTarget = strategy.chooseTotemPosition(totem);
                if (totemTarget == null || !modelFacade.getValidTotemPos(totem).contains(totemTarget)) {
                    throw new IllegalStateException("Strategy chose an invalid totem position: " + totemTarget);
                }
                modelFacade.moveTotem(totem, totemTarget);
                consoleView.displayMessage("Totem moved to position: " + totemTarget);

                try {
                    Position tokenPosition = strategy.chooseTokenPosition();
                    if (tokenPosition == null || !modelFacade.getValidInsertPos().contains(tokenPosition)) {
                        throw new IllegalStateException("Strategy chose an invalid token position: " + tokenPosition);
                    }
                    modelFacade.insertToken(tokenPosition);
                    consoleView.displayMessage("Token placed at position: " + tokenPosition);
                    if (checkVictory(tokenPosition)) {
                        consoleView.displayBoard(modelFacade.getBoardState());
                        System.exit(0);
                    }
                } catch (Exception e) {
                    consoleView.displayError("Error during token placement: " + e.getMessage());
                }
            }catch (Exception e){
                consoleView.displayError(e.getMessage());
            }
        }
    }

    /**
     * Asks the user whether they want to play against a bot or another player.
     *
     * @return True if the bot mode is selected, false otherwise.
     */
    private boolean isABot(){

        int nbPlayer = 0;
        while (!(nbPlayer == 1) && !(nbPlayer ==2)) {
            consoleView.displayMessage("There's two player or just one ?");
            nbPlayer = consoleView.capturePos("Enter 2 if there's two players or 1 if there's one player: ");
        }
            if (nbPlayer == 1) {
                // Configure player BLACK as a bot
                modelFacade.switchPlayer();
                Player botPlayer = modelFacade.getCurrentPlayer(); // Assuming BLACK is the first player
                modelFacade.switchPlayer();
                botPlayer.setStrategy(new RandomStrategy(modelFacade));
                return true;
            }
        return false;
    }
}
