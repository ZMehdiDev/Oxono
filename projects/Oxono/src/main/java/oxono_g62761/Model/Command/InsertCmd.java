package oxono_g62761.Model.Command;

import oxono_g62761.Model.Game;
import oxono_g62761.Model.Position;
import oxono_g62761.Model.Token;

public class InsertCmd implements Command{

    private final Game game;
    private final Position position;
    private final Token token;

    public InsertCmd(Game game, Position position, Token token) {
        this.game = game;
        this.position = position;
        this.token = token;
    }

    @Override
    public void execute() {
        game.insertToken(token, position);
    }

    @Override
    public void unexecute() {
        game.insertToken(token, null);

    }
}
