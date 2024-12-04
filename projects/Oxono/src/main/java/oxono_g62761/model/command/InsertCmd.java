package oxono_g62761.model.command;

import oxono_g62761.model.facade.ModelFacade;
import oxono_g62761.model.entities.Position;
import oxono_g62761.model.entities.Token;

/**
 * Command implementation for inserting a token into the game board.
 * Supports undo and redo functionality by interacting with the ModelFacade.
 */
public class InsertCmd implements Command {

    private final ModelFacade modelFacade;
    private final Position position;

    /**
     * Constructs an Insert Command for a specific token insertion at a given position.
     *
     * @param modelFacade the facade managing the game state.
     * @param position    the position where the token will be inserted.
     */
    public InsertCmd(ModelFacade modelFacade, Position position) {
        this.modelFacade = modelFacade;
        this.position = position;
    }

    /**
     * Executes the token insertion by interacting with the ModelFacade.
     */
    @Override
    public void execute() {
        modelFacade.insertToken(position);
    }

    /**
     * Reverses the token insertion (undo operation).
     * Removes the token from the position and returns it to the current player's inventory.
     */
    @Override
    public void unexecute() {
        // Retrieve the token from the specified position
        Token tokenToRemove = (Token) modelFacade.getPawnAt(position);

        // Remove the token from the board
        modelFacade.removeToken(position);

        // Return the token to the current player's inventory
        modelFacade.getCurrentPlayer().addToken(tokenToRemove);
    }
}
