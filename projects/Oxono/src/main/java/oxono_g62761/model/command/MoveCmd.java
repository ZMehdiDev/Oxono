package oxono_g62761.model.command;

import oxono_g62761.model.entities.Position;
import oxono_g62761.model.entities.Totem;
import oxono_g62761.model.facade.ModelFacade;

/**
 * Represents a command to move a totem to a new position on the board.
 */
public class MoveCmd implements Command {

    private final ModelFacade modelFacade;
    private final Position origin;
    private final Position target;
    private final Totem totem;

    /**
     * Constructs a new Move Command with the given parameters.
     *
     * @param modelFacade The facade managing game logic and board interactions.
     * @param origin The original position of the totem.
     * @param target The target position of the totem.
     * @param totem The totem to be moved.
     */
    public MoveCmd(ModelFacade modelFacade, Position origin, Position target, Totem totem) {
        this.modelFacade = modelFacade;
        this.origin = origin;
        this.target = target;
        this.totem = totem;
    }

    /**
     * Executes the move command by moving the totem to the target position.
     */
    @Override
    public void execute() {
        modelFacade.moveTotem(totem, target);
    }

    /**
     * Undoes the move command by moving the totem back to its original position.
     */
    @Override
    public void unexecute() {
        modelFacade.moveTotem(totem, origin);
    }

    @Override
    public String toString() {
        return "MoveCmd{" +
                "origin=" + origin +
                ", target=" + target +
                ", totem=" + totem +
                '}';
    }
}
