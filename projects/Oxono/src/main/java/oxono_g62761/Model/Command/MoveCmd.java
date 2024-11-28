package oxono_g62761.Model.Command;

import oxono_g62761.Model.Game;
import oxono_g62761.Model.Position;
import oxono_g62761.Model.Totem;

public class MoveCmd implements Command{
    private final Game game;
    private final Position origin;
    private final Position target;
    private final Totem totem;

    public MoveCmd(Game game, Position origin, Position target, Totem totem) {
        this.game = game;
        this.origin = origin;
        this.target = target;
        this.totem = totem;
    }

    @Override
    public void execute() {
        game.moveTotem(totem, target);
    }

    @Override
    public void unexecute() {
        game.moveTotem(totem, origin);

    }
}
