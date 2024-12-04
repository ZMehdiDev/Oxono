package oxono_g62761.model.entities;

/**
 * Represents a totem in the game, which is a type of pawn.
 * Totems are special entities on the game board that can be moved by players
 * according to specific game rules. Each totem is associated with a symbol (X or O)
 * and a display color.
 */
public class Totem extends Pawn {

    /**
     * Constructs a new totem with a given symbol and display color.
     *
     * @param symbol The symbol (X or O) representing the totem.
     * @param color The display color of the totem (e.g., cyan).
     */
    public Totem(Symbol symbol, String color) {
        super(symbol, color); // Calls the parent class constructor to set the symbol and display color.
    }
}
