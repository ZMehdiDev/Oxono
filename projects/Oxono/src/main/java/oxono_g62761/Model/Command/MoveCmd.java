package oxono_g62761.Model.Command;

import oxono_g62761.Model.Board;
import oxono_g62761.Model.Game;
import oxono_g62761.Model.Position;
import oxono_g62761.Model.Totem;

public class MoveCmd implements Command{
    private final Board board;
    private final Position origin;
    private final Position target;
    private final Totem totem;

    public MoveCmd(Board board, Position origin, Position target, Totem totem) {
        this.board = board;
        this.origin = origin;
        this.target = target;
        this.totem = totem;
    }

    @Override
    public void execute() {
        board.moveTotem(totem, target);
    }

    @Override
    public void unexecute() {
        board.moveTotem(totem, origin);

    }
}
