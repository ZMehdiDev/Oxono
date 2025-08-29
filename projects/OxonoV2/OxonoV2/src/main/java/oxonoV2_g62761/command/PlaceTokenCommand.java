package oxonoV2_g62761.command;


import oxonoV2_g62761.model.api.GamePort;
import oxonoV2_g62761.model.core.Position;
import oxonoV2_g62761.model.core.Token;

public final class PlaceTokenCommand implements Command {
    private final GamePort game;
    private final Position pos;
    private Token placed;

    public PlaceTokenCommand(GamePort game, Position pos) {
        this.game = game;
        this.pos = pos;
    }
    @Override public void execute()
    { placed = game.placeToken(pos);
    }
    @Override public void undo() {
        game.removeToken(pos, placed);
    }
}
