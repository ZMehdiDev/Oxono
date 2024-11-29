package oxono_g62761.Model.Command;

import oxono_g62761.Model.Board;
import oxono_g62761.Model.Game;
import oxono_g62761.Model.Position;
import oxono_g62761.Model.Totem;

public class MoveCmd implements Command{
    private final Board board;
    private final Position origin;
    private final Position target;
    private final char totem;

    public MoveCmd(Board board, Position origin, Position target, char totem) {
        this.board = board;
        this.origin = origin;
        this.target = target;
        this.totem = totem;
    }

    @Override
    public void execute() {
        board.moveTotemBySymbol(totem, target);
    }

    @Override
    public void unexecute() {
        board.moveTotemBySymbol(totem, origin);

    }

    @Override
    public String toString() {
        return "The totem is placed in his previous position: " +
                origin +".";
    }
}
