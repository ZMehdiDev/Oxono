package oxono_g62761.model.entities;

import oxono_g62761.model.strategy.Strategy;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Represents a player in the game. Each player has a color,
 * a set of tokens, and may optionally use a strategy for automated play.
 * The player can be either human-controlled or AI-controlled.
 * Tokens are initialized based on the player's color.
 */
public class Player {

    // Attributes
    private final Color color; // The color associated with the player
    private final List<Token> nbTokens; // The list of tokens available to the player
    private Strategy strategy; // The strategy used by the player (if AI-controlled)

    /**
     * Constructs a player with a specified color and initializes their tokens.
     *
     * @param color The color associated with the player.
     */
    public Player(Color color) {
        this.color = color;
        this.nbTokens = new ArrayList<>();

        // Initialize tokens based on the player's color
        if (color == Color.PINK) {
            for (int i = 0; i < 8; i++) {
                nbTokens.add(new Token(Symbol.X, ConsoleColors.PURPLE, Color.PINK));
                nbTokens.add(new Token(Symbol.O, ConsoleColors.PURPLE, Color.PINK));
            }
        } else if (color == Color.BLACK) {
            for (int i = 0; i < 8; i++) {
                nbTokens.add(new Token(Symbol.X, ConsoleColors.WHITE, Color.BLACK));
                nbTokens.add(new Token(Symbol.O, ConsoleColors.WHITE, Color.BLACK));
            }
        }
    }

    /**
     * Returns the count of remaining tokens for each symbol.
     *
     * @return A map where the key is the token's symbol and the value is the count.
     */
    public Map<Symbol, Long> getTokenCounts() {
        return nbTokens.stream()
                .collect(Collectors.groupingBy(Token::getSymbol, Collectors.counting()));
    }

    /**
     * Returns a copy of the player's token list.
     *
     * @return A list of tokens.
     */
    public List<Token> getNbTokens() {
        return new ArrayList<>(nbTokens);
    }

    /**
     * Returns the color of the player.
     *
     * @return The player's color.
     */
    public Color getColor() {
        return color;
    }

    /**
     * Removes a token of the specified type from the player's token list.
     *
     * @param token The token to remove.
     */
    public void decreaseToken(Token token) {
        for (int i = 0; i < nbTokens.size(); i++) {
            if (nbTokens.get(i).getSymbol().equals(token.getSymbol())) {
                nbTokens.remove(i); // Removes the first matching token
                return;
            }
        }
    }

    /**
     * Adds a token back to the player's token list.
     *
     * @param token The token to add.
     */
    public void addToken(Token token) {
        nbTokens.add(token);
    }

    /**
     * Returns the strategy used by the player.
     *
     * @return The player's strategy, or null if the player is human-controlled.
     */
    public Strategy getStrategy() {
        return strategy;
    }

    /**
     * Sets the strategy for the player (used for AI-controlled players).
     *
     * @param strategy The strategy to assign to the player.
     */
    public void setStrategy(Strategy strategy) {
        this.strategy = strategy;
    }

    /**
     * Checks if the player is human-controlled.
     *
     * @return True if the player is human, false if AI-controlled.
     */
    public boolean isHuman() {
        return strategy == null;
    }

    public int getIntTokens(){
        return getNbTokens().size();
    }
    // Retourne le prochain jeton disponible
    public Token getNextToken() {
        if (!nbTokens.isEmpty()) {
            return nbTokens.removeFirst(); // Retourne et retire le premier jeton de la liste
        } else {
            throw new IllegalStateException("No more tokens available for player: " + color);
        }
    }


    @Override
    public String toString() {
        return "Player{" +
                "color=" + color +
                '}';
    }
}
