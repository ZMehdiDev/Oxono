package oxono_g62761.model.command;

import oxono_g62761.model.entities.Position;
import oxono_g62761.model.entities.Totem;
import oxono_g62761.model.facade.ModelFacade;

/**
 * Command implementation for moving a totem on the game board.
 * Supports undo and redo functionality by interacting with the ModelFacade.
 */
public class MoveCmd implements Command {

    private final ModelFacade modelFacade;
    private final Position origin;
    private final Position target;
    private final Totem totem;

    /**
     * Constructs a Move Command for moving a totem from its origin to a target position.
     *
     * @param modelFacade the facade managing the game state.
     * @param origin      the original position of the totem.
     * @param target      the target position for the totem.
     * @param totem       the totem to be moved.
     */
    public MoveCmd(ModelFacade modelFacade, Position origin, Position target, Totem totem) {
        this.modelFacade = modelFacade;
        this.origin = origin;
        this.target = target;
        this.totem = totem;
    }

    /**
     * Executes the move command, moving the totem to the target position.
     */
    @Override
    public void execute() {
        modelFacade.moveTotem(totem, target);
    }

    /**
     * Reverses the move command (undo operation),
     * moving the totem back to its original position.
     */
    @Override
    public void unexecute() {
        modelFacade.moveTotem(totem, origin);
    }

    /**
     * Provides a string representation of the command, primarily for debugging purposes.
     *
     * @return a string describing the move command.
     */
    @Override
    public String toString() {
        return "The totem is placed in its previous position: " + origin + ".";
    }
}
