package oxono_g62761.model.command;

import oxono_g62761.model.entities.Board;
import oxono_g62761.model.facade.ModelFacade;
import oxono_g62761.model.entities.Position;
import oxono_g62761.model.entities.Token;
import oxono_g62761.model.services.GameService;

/**
 * Command implementation for inserting a token into the game board.
 * Supports undo and redo functionality by interacting with the ModelFacade.
 */
public class InsertCmd implements Command {

    private final GameService gameService;
    private final Board board;
    private final Position position;

    /**
     * Constructs an Insert Command for a specific token insertion at a given position.
     *
     * @param gameService the facade managing the game state.
     * @param position    the position where the token will be inserted.
     */
    public InsertCmd(GameService gameService, Board board, Position position) {
        this.gameService = gameService;
        this.board = board;
        this.position = position;
    }

    /**
     * Executes the token insertion by interacting with the ModelFacade.
     */
    @Override
    public void execute() {
        System.out.println("Executing insert command at: " + position);
        gameService.insertToken(position);
    }

    /**
     * Reverses the token insertion (undo operation).
     * Removes the token from the position and returns it to the current player's inventory.
     */
    @Override
    public void unexecute() {
        // Retrieve the token from the specified position
        Token tokenToRemove = (Token) board.getPawnAt(position);
        // Remove the token from the board
        board.removeToken(position);

        // Return the token to the current player's inventory
        board.getCurrentPlayer().addToken(tokenToRemove);
    }
}
