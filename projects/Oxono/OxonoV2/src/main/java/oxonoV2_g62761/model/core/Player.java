package oxonoV2_g62761.model.core;

import oxonoV2_g62761.model.ia.MoveStrategy; // ✅ Ajout nécessaire

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;



/**
 * Represents a player in the Oxono game.
 * A player can be human or AI, and is always tied to one color (PINK or BLACK).
 *
 * Each player starts with 16 tokens: 8 X and 8 O, managed in separate piles (deques).
 * The class handles:
 * - keeping track of tokens,
 * - adding/removing tokens when they’re played,
 * - checking how many tokens are left,
 * - and optionally delegating moves to an AI strategy.
 *
 * If a strategy is set, the player is considered AI-controlled and will choose moves
 * automatically. Otherwise, the moves come from the human player.
 */

public class Player {

    //============ ATTRIBUTES ============

    private final Color color;
    private final EnumMap<Symbol, Deque<Token>> tokens = new EnumMap<>(Symbol.class);
    private MoveStrategy strategy;

    public Player(Color color, String displayColor) {
        this.color = color;
        for (Symbol symbol : Symbol.values()) {
            Deque<Token> pile = new ArrayDeque<>(8);
            for (int i = 0; i < 8; i++) {
                pile.addLast(new Token(symbol, displayColor, color));
            }
            tokens.put(symbol, pile);
        }
    }

    //============ GETTER AND SETTER ============

    public Color getColor() {
        return color;
    }

    public boolean isAI() {
        return strategy != null;
    }

    public void setStrategy(MoveStrategy strategy) {
        this.strategy = strategy;
    }

    /**
     * Lets the AI choose a move (only valid if strategy ≠ null).
     * @param board game board
     * @param symbol totem symbol (X or O)
     * @return Position[]{posTotem, posJeton}
     */
    public Position[] play(Board board, Symbol symbol) {
        if (strategy == null)
            throw new IllegalStateException("This player is not controlled by an AI.");
        return strategy.chooseMove(board, symbol, color);
    }

    //============ TOKEN MANAGE ============

    public boolean hasToken(Symbol symbol) {
        return !tokens.get(symbol).isEmpty();
    }

    public Token getNextToken(Symbol symbol) {
        Deque<Token> pile = tokens.get(symbol);
        if (pile.isEmpty()) {
            throw new IllegalStateException("No more " + symbol + " tokens for player: " + color);
        }
        return pile.removeFirst();
    }

    public List<Token> getAllTokens() {
        return List.copyOf(tokens.values()
                .stream().flatMap(Deque::stream).toList());
    }

    public void addToken(Token token) {
        if (token.getColorPawn() != this.color)
            throw new IllegalArgumentException("Token color mismatch for player " + color);
        tokens.get(token.getSymbol()).addFirst(token);
    }


    public int getTotalTokens() {
        return tokens.values().stream().mapToInt(Deque::size).sum();
    }

    public Map<Symbol, Long> getTokenCounts() {
        return tokens.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> (long) e.getValue().size()));
    }

    @Override
    public String toString() {
        return "Player{" + color + '}';
    }
}
