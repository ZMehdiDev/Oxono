package oxono_g62761.model.entities;

/**
 * Represents a Pawn in the game. A Pawn can be a token or a totem
 * and is characterized by its symbol and color.
 * Pawns are displayed on the game board with a specific color
 * for better visibility during the game.
 * This class provides methods to retrieve the Pawn's symbol,
 * display it with proper formatting, and represent it as a string.
 * Author: Zak
 */
public class Pawn {

    // Attributes
    private final Symbol symbol;  // The symbol representing the Pawn (e.g., X, O)
    private final String color;  // The ANSI color code for this Pawn

    /**
     * Constructor to initialize a Pawn with a specific symbol and color.
     *
     * @param symbol The symbol representing the Pawn.
     * @param color  The ANSI color code to display the Pawn in the console.
     */
    public Pawn(Symbol symbol, String color) {
        this.symbol = symbol;
        this.color = color;
    }

    /**
     * Gets the symbol of the Pawn.
     *
     * @return The symbol representing the Pawn.
     */
    public Symbol getSymbol() {
        return symbol;
    }

    /**
     * Returns a string representing the Pawn for display purposes.
     * The returned string includes the Pawn's color and symbol,
     * followed by a reset to the default console style.
     *
     * @return The formatted string representing the Pawn for the console.
     */
//    public String getDisplayValue() {
//        return color + symbol + ConsoleColors.RESET;
//    }

    /**
     * Returns a string representation of the Pawn.
     * The string includes the Pawn's color and symbol.
     *
     * @return The string representation of the Pawn.
     */
    @Override
    public String toString() {
        return color + symbol + ConsoleColors.RESET;
    }

}
