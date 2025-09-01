package oxonoV2_g62761.model.core;
/**
 * Represents a totem in the game.
 * A totem is special compared to regular tokens:
 * - it has a symbol (X or O),
 * - a display color,
 * - and a current position on the board.
 *
 * Totems move around each turn and define which symbol
 * the player must place next. Their position changes as
 * the game progresses.
 */

public class Totem extends Pawn {
    private Position position;

    public Totem(Symbol symbol, String color, Position position) {
        super(symbol, color);
        this.position = position;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }
}
