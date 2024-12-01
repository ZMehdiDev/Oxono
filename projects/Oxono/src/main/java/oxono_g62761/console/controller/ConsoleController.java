package oxono_g62761.console.controller;

import oxono_g62761.console.view.ConsoleView;
import oxono_g62761.model.command.CommandMgr;
import oxono_g62761.model.command.InsertCmd;
import oxono_g62761.model.command.MoveCmd;
import oxono_g62761.model.entities.*;
import oxono_g62761.model.facade.ModelFacade;

import java.util.Map;
import java.util.Stack;

/**
 *
 * Manage the user interactions (with ConsoleView)
 * , the actions on the model (with ModelFacade)
 * and the user's input
 *
 */
public class ConsoleController {

    private final ModelFacade modelFacade;
    private final ConsoleView consoleView;
    private final CommandMgr commandMgr;

    public ConsoleController() {
        this.modelFacade = new ModelFacade();
        this.consoleView = new ConsoleView();
        this.commandMgr = new CommandMgr(new Stack<>(), new Stack<>());

    }

    /**
     * Initialize and manage the procedure of the game
     */
    public void startGame() {
        consoleView.displayWelcomeMessage();

        while (true) {
            consoleView.displayBoard(modelFacade.getBoardState());
            consoleView.displayCurrentPlayer(modelFacade.getCurrentPlayer());

            String choice = consoleView.captureInput("Choose the totem to move, X or O");
            switch (choice.toLowerCase()) {
                    handleMoveTotem();
                    handleInsertToken();
                    break;
                case "undo":
                    undoLastCommand();
                    break;
                case "redo":
                    redoLastCommand();
                    break;
                default:
                    consoleView.displayError("Invalid choice.");

            }
        }
    }

    /**
     * Handle totem's move
     */
    public void handleMoveTotem(){
        Totem totem = null;

        //Asking for a totem position
        while (totem == null) {
            String choice = consoleView.captureInput("Totem X or Totem O: ");
            if (choice.equals("X") || choice.equals("x")) {
                totem = modelFacade.getTotemX();
            } else if (choice.equals("O") || choice.equals("o")) {
                totem = modelFacade.getTotemO();
            }else {
                consoleView.displayError("Invalid choice, please enter a valid totem");
            }
        }
        //Asking a position for the totem
        consoleView.displayMessage("Now, choose a position for your totem");
        boolean isPosOk = false;
        while (!isPosOk) {
            int posX = consoleView.capturePos("Enter a valid X position: ");
            int posY = consoleView.capturePos("Now a Y valid position: ");
            Position targetPos = new Position(posX-1, posY-1);
            try {
                Position totemPos = modelFacade.whereIsTotem(totem);
                MoveCmd moveCmd = new MoveCmd(modelFacade, totemPos, targetPos, totem);
                commandMgr.Do(moveCmd);
                isPosOk = true;
                consoleView.displayMessage("Totem moved successfully to (" + posX + ", " + posY + ").");
            } catch (IllegalArgumentException e) {
                consoleView.displayError(e.getMessage());
            }
        }
    }

    /**
     * Handle token insertions
     */
    public void handleInsertToken(){
        consoleView.displayMessage("Perfect, now place a token");

        boolean isInsertOk = false;
        while (!isInsertOk) {
            int posX = consoleView.capturePos("Enter your X position: ");
            int posY = consoleView.capturePos("Now the Y position");

            Position targetPos = new Position(posX-1, posY-1);

            try {
                InsertCmd insertCmd = new InsertCmd(modelFacade, targetPos);
                commandMgr.Do(insertCmd);
                consoleView.displayMessage("Token placed successfully at (" + posX + ", " + posY + ").");
                isInsertOk = true;

                // Vérifier la victoire
                if (checkVictory(targetPos)) {
                    consoleView.displayBoard(modelFacade.getBoardState());
                    System.exit(0);
                }
                modelFacade.switchPlayer();
                displayPlayerTokens();
            }catch (IllegalArgumentException e){
                consoleView.displayError(e.getMessage());
            }
        }
    }

    private void displayPlayerTokens() {
        Player currentPlayer = modelFacade.getCurrentPlayer();

        Map<Symbol, Long> tokenCounts = currentPlayer.getTokenCounts();

        consoleView.displayMessage("Tokens available for player " + currentPlayer.getColor() + ":");
        for (Map.Entry<Symbol, Long> entry : tokenCounts.entrySet()) {
            consoleView.displayMessage("- " + entry.getKey() + ": " + entry.getValue());
        }
    }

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
    public void undoLastCommand(){
        try {
            commandMgr.undo();
            consoleView.displayMessage("Last action undone.");
        } catch (IllegalArgumentException e) {
            consoleView.displayError("No actions to undo.");
        }
    }

    /**
     * Redo the last Command
     */
    public void redoLastCommand(){
        try {
            commandMgr.redo();
            consoleView.displayMessage("Action redone.");
        } catch (IllegalArgumentException e) {
            consoleView.displayError("No actions to redo.");
        }
    }

    public Pawn[][] getBoardCopy(){
        return modelFacade.getBoardState();
    }

    public boolean isBoardFull(){
        return modelFacade.isBoardFull();
    }

}
