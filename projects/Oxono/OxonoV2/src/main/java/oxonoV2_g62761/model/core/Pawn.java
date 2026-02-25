package oxonoV2_g62761.model.core;

/**
 * Abstract parent for Totem and Token.
 * Contains a Symbol and a display color string (used for console or FX).
 */
public class Pawn {
    private final Symbol symbol;
    private final String color; // can be ANSI or CSS class or hex RGB

    public Pawn(Symbol symbol, String color) {
        this.symbol = symbol;
        this.color = color;
    }

    public Symbol getSymbol() {
        return symbol;
    }

    public String getColor() {
        return color;
    }

    @Override
    public String toString() {
        return symbol.toString();
    }

}
