package oxonoV2_g62761.model.core;
/**
 * Represents a regular token placed by a player.
 * A token has:
 * - a symbol (X or O),
 * - a display color (for UI),
 * - and the player’s color (PINK or BLACK).
 *
 * Tokens are used to play on the board and are tied
 * to the player who owns them.
 */

public class Token extends Pawn {
    private final Color colorPawn;

    public Token(Symbol symbol, String displayColor, Color colorPawn) {
        super(symbol, displayColor);
        this.colorPawn = colorPawn;
    }

    public Color getColorPawn() {
        return colorPawn;
    }
}
