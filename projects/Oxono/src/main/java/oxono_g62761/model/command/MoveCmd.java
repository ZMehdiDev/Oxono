package oxono_g62761.model.command;

import oxono_g62761.model.entities.Board;
import oxono_g62761.model.entities.Position;
import oxono_g62761.model.entities.Symbol;
import oxono_g62761.model.entities.Totem;
import oxono_g62761.model.facade.ModelFacade;

public class MoveCmd implements Command{
    private final ModelFacade modelFacade;
    private final Position origin;
    private final Position target;
    private final Totem totem;

    public MoveCmd(ModelFacade modelFacade, Position origin, Position target, Totem totem) {
        this.modelFacade = modelFacade;
        this.origin = origin;
        this.target = target;
        this.totem = totem;
    }

    @Override
    public void execute() {
        modelFacade.moveTotem(totem, target);
    }

    @Override
    public void unexecute() {
        modelFacade.moveTotem(totem, origin);

    }

    @Override
    public String toString() {
        return "The totem is placed in his previous position: " +
                origin +".";
    }
}
