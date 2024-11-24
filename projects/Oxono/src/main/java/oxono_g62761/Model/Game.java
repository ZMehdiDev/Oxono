package oxono_g62761.Model;

/**
 * Represents the main game logic for Oxono, managing players, the board,
 * and game state transitions.
 */
public class Game {

    // Attributs
    // ---------
    private final Player playerBlack;  // The player using black tokens
    private final Player playerPink;   // The player using pink tokens
    private Player currentPlayer; // The player whose turn it is to play
    private final Totem totemX;        // The X totem, used during gameplay
    private final Totem totemO;        // The O totem, used during gameplay
    private final Board board;         // The game board

    // Constructeur
    // ------------
    /**
     * Initializes a new game with two players (black and pink),
     * two totems (X and O), and an empty board.
     */
    public Game() {
        this.playerBlack = new Player(Color.BLACK);
        this.playerPink = new Player(Color.PINK);
        this.currentPlayer = playerPink;
        this.totemX = new Totem(Symbol.X, ConsoleColors.CYAN);
        this.totemO = new Totem(Symbol.O, ConsoleColors.CYAN);
        this.board = new Board(totemX, totemO);
    }

    // Getters
    /**
     * @return The X totem used in the game.
     */
    public Totem getTotemX() {
        return totemX;
    }

    /**
     * @return The O totem used in the game.
     */
    public Totem getTotemO() {
        return totemO;
    }

    /**
     * @return The current player whose turn it is.
     */
    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    /**
     * @return The game board.
     */
    public Board getBoard() {
        return board;
    }

    public Player getPlayerBlack() {
        return playerBlack;
    }

    public Player getPlayerPink() {
        return playerPink;
    }

    // Méthodes
    /**
     * Checks if the current player has won the game by aligning
     * four tokens starting from the given position.
     *
     * @param position The position to check for a winning alignment.
     * @return true if the current player has won, false otherwise.
     */
    public boolean won(Position position) {
        return board.checkFourLine(position);
    }

    /**
     * Switches the current player to the other player.
     */
    public void switchPlayer() {
        if (currentPlayer.equals(playerPink)) {
            currentPlayer = playerBlack;
        } else {
            currentPlayer = playerPink;
        }
    }

    /**
     * Moves a totem to the specified position on the board.
     *
     * @param pos   The position to move the totem to.
     * @param totem The totem to move.
     * @throws IllegalArgumentException if the move is invalid.
     */
    public void moveTotem(Position pos, Totem totem) {
        try {
            board.moveTotem(totem, pos);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("An unexpected error occurred: " + e.getMessage());
        }
    }

    /**
     * Inserts a token into the board at the specified position. Checks for a win,
     * decreases the token count of the current player, and switches to the other player.
     *
     * @param pos   The position to insert the token at.
     * @param token The token to insert.
     * @throws IllegalArgumentException if the insertion is invalid.
     */
    public void insertToken(Position pos, Token token) {
        try {
            board.insertToken(token, pos);
            won(pos); // Check for a win after insertion

            if (currentPlayer.getColor() == Color.PINK) {
                currentPlayer.decreasePink(token);
            } else {
                currentPlayer.decreaseBlack(token);
            }
            switchPlayer(); // Switch to the next player

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("An unexpected error occurred: " + e.getMessage());
        }
    }
}
