package oxonoV2_g62761.model.ia;

import oxonoV2_g62761.model.core.*;

import java.util.*;

/**
 * Strategy that always plays a winning move if one exists (X or O).
 * Otherwise, plays a random valid move with any symbol.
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
        // Petite astuce : vérifie si le joueur a encore un totem valide et que des positions sont jouables
        Totem totem = board.getTotem(symbol);
        if (totem == null) return false;
        return true; // On suppose que le test sur tokenCount est fait dans Player
    }
}
