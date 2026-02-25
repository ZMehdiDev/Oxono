package oxonoV2_g62761.command;


import oxonoV2_g62761.model.api.GamePort;
import oxonoV2_g62761.model.core.Position;
import oxonoV2_g62761.model.core.Token;

/**
 * Command that places a token on the board.
 *
 * Workflow:
 * - On {@code execute()}, it asks the game to place a token at the given position
 *   and remembers the exact token instance returned by the model.
 * - On {@code undo()}, it tells the game to remove that token from the same position,
 *   giving it back to the player’s reserve.
 *
 * Notes:
 * - The {@code placed} field is set during execution so the same token
 *   can be restored correctly on undo.
 * - Used together with {@link MoveTotemCommand} inside a TurnCommand
 *   to represent a full Oxono turn.
 */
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
