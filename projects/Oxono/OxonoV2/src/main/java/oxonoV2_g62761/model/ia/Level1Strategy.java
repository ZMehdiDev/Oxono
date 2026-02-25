package oxonoV2_g62761.model.ia;

import oxonoV2_g62761.model.core.*;

import java.util.*;

/**
 * Level-1 AI strategy for Oxono.
 *
 * Goal & vibe:
 * - If there is a one-move win on the table, it will find it and play it (for X or O).
 * - If not, it falls back to a safe random move.
 *
 * How it plays (high-level):
 * 1) For each symbol (tries X then O):
 *    - For every legal totem move (same row/column per rules, incl. enclave cases),
 *      it simulates all legal token placements:
 *        • Adjacent cells if the totem isn’t enclave at its target,
 *        • Any free cell if it is enclave.
 *    - It temporarily drops a “fake” token on each candidate cell,
 *      checks victory on that cell, then rolls back.
 *    - If any simulation wins, it returns that (totemTarget, tokenTarget) combo.
 * 2) If no instant win exists:
 *    - Picks a playable symbol at random,
 *    - Delegates the actual move to {@code RandomStrategy}.
 *
 * Notes:
 * - Non-destructive: all simulations move the totem and place/remove a token, then restore state.
 * - Enclave logic respected (adjacent vs anywhere) exactly like the board rules.
 * - Returns a 2-slot array: { totemTarget, tokenTarget }.
 * - Time cost is fine for typical board sizes (it scans row/column targets and tests placements).
 *
 * Board API used (expected behavior):
 * - {@code getTotem(symbol)}, {@code canMoveTotem(symbol, to)}, {@code isEnclave(pos)},
 *   {@code getFreeAdjacent(pos)}, {@code isFree(pos)}, {@code placeToken(pos, token)},
 *   {@code removeToken(pos)}, {@code checkVictory(pos)}, {@code getSize()}.
 */

public class Level1Strategy implements MoveStrategy {

    private final Random rng = new Random();

    @Override
    public Position[] chooseMove(Board board, Symbol ignored, Color color) {
        // === Étape 1 : essayer X puis O pour trouver un coup gagnant
        for (Symbol symbol : Symbol.values()) {
            if (!hasAvailableToken(board, symbol, color)) continue;

            Totem totem = board.getTotem(symbol);
            Position from = totem.getPosition();
            int size = board.getSize();

            for (int i = 0; i < size; i++) {
                Position[] candidates = {
                        new Position(from.x(), i),
                        new Position(i, from.y())
                };

                for (Position totemTarget : candidates) {
                    if (totemTarget.equals(from)) continue;
                    if (!board.canMoveTotem(symbol, totemTarget)) continue;

                    // Simuler déplacement
                    Position originalPos = totem.getPosition();
                    totem.setPosition(totemTarget);

                    List<Position> placementOptions = board.isEnclave(totemTarget)
                            ? getAllFreePositions(board)
                            : board.getFreeAdjacent(totemTarget);

                    for (Position tokenTarget : placementOptions) {
                        if (!canPlaceTokenSimu(board, totemTarget, tokenTarget)) continue;

                        Token fake = new Token(symbol, "invisible", color);
                        board.placeToken(tokenTarget, fake);
                        boolean win = board.checkVictory(tokenTarget);
                        board.removeToken(tokenTarget); // rollback

                        if (win) {
                            totem.setPosition(originalPos);
                            return new Position[]{totemTarget, tokenTarget};
                        }
                    }

                    totem.setPosition(originalPos);
                }
            }
        }

        // === Sinon : fallback Random avec symbole choisi au hasard ===
        List<Symbol> playable = Arrays.stream(Symbol.values())
                .filter(sym -> hasAvailableToken(board, sym, color))
                .toList();

        if (playable.isEmpty())
            throw new IllegalStateException("Aucun coup valide disponible pour le joueur IA.");

        Symbol chosen = playable.get(rng.nextInt(playable.size()));   // X ou O au hasard
        return new RandomStrategy().chooseMove(board, chosen, color);
    }

    private List<Position> getAllFreePositions(Board board) {
        List<Position> positions = new ArrayList<>();
        int size = board.getSize();
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                Position p = new Position(x, y);
                if (board.isFree(p)) positions.add(p);
            }
        }
        return positions;
    }

    private boolean canPlaceTokenSimu(Board board, Position totemPos, Position target) {
        if (!board.isFree(target)) return false;
        if (board.isEnclave(totemPos)) return true;
        return board.getFreeAdjacent(totemPos).contains(target);
    }

    private boolean hasAvailableToken(Board board, Symbol symbol, Color color) {
        Totem totem = board.getTotem(symbol);
        return totem != null;
    }
}
