package oxono_g62761.model.entities;

/**
 * A utility class that defines ANSI escape codes for console text colors.
 * This class provides constants to apply color formatting in the console
 * and to reset text styles. It is especially useful for improving the visual
 * presentation of text output in the terminal during the game.
 * Supported colors include:
 * - CYAN: Used for highlighting specific game elements.
 * - WHITE: Default text color, typically for neutral elements.
 * - PURPLE: Used for decorative or special emphasis.
 * The RESET constant is used to clear any applied text formatting.
 * Author: Zak
 */
public class ConsoleColors {

    /**
     * Resets the console text style to default.
     */
    public static final String RESET = "\u001B[0m";

    /**
     * ANSI escape code for the cyan color.
     */
    public static final String CYAN = "\u001B[36m";

    /**
     * ANSI escape code for the white color.
     */
    public static final String WHITE = "\u001B[37m";

    /**
     * ANSI escape code for the purple color.
     */
    public static final String PURPLE = "\u001B[35m";

}
