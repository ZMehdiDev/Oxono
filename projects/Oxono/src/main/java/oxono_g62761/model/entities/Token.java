package oxono_g62761.model.entities;

/**
 * Represents a token in the game, which is a type of pawn with a specific color.
 *
 * Tokens are used by players to interact with the game board and follow the game rules.
 * Each token is associated with a specific symbol and player color.
 */
public class Token extends Pawn {

    // Attributes
    private final Color color; // The color of the token, corresponding to the player's color.

    /**
     * Constructs a new token with a given symbol, display color, and player color.
     *
     * @param symbol The symbol (X or O) representing the token.
     * @param color The display color of the token (e.g., cyan, purple, etc.).
     * @param colorPawn The player's color associated with the token (PINK or BLACK).
     */
    public Token(Symbol symbol, String color, Color colorPawn) {
        super(symbol, color); // Calls the parent class constructor to set the symbol and display color.
        this.color = colorPawn;
    }

    public Color getColor() {
        return color;
    }
}
