package oxonoV2_g62761.model.ia;

import oxonoV2_g62761.model.core.*;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Strategy that plays randomly: chooses any valid totem move and token placement.
 */
public class RandomStrategy implements MoveStrategy {

    private final Random rng = new Random();

    @Override
    public Position[] chooseMove(Board board, Symbol symbol, Color color) {
        Totem totem = board.getTotem(symbol);
        Position from = totem.getPosition();
        int size = board.getSize();

        // === Étape 1 : récupérer tous les déplacements valides du totem (O(n)) ===
        List<Position> validTotemMoves =
                IntStream.range(0, size)
                        .boxed()
                        .flatMap(i -> Stream.of(
                                new Position(from.x(), i),
                                new Position(i, from.y())))
                        .filter(p -> !p.equals(from))
                        .filter(p -> board.isFree(p) && board.canMoveTotem(symbol, p))
                        .toList();

        if (validTotemMoves.isEmpty())
            throw new IllegalStateException("No valid totem move for " + symbol);

        // === Étape 2 : tirer un déplacement au hasard ===
        Position chosenTotemPos = validTotemMoves.get(rng.nextInt(validTotemMoves.size()));

        // === Étape 3 : déterminer les positions valides de placement ===
        List<Position> validTokenPlacements;

        if (board.isEnclave(chosenTotemPos)) {
            // Seul endroit potentiellement O(n²), mais limité à un filtre, sans double boucle
            validTokenPlacements = IntStream.range(0, size * size)
                    .mapToObj(i -> new Position(i / size, i % size))
                    .filter(board::isFree)
                    .collect(Collectors.toList());
        } else {
            validTokenPlacements = board.getFreeAdjacent(chosenTotemPos);
        }

        if (validTokenPlacements.isEmpty())
            throw new IllegalStateException("No valid token placement after totem move.");

        // === Étape 4 : tirer un placement au hasard ===
        Position chosenTokenPos = validTokenPlacements.get(rng.nextInt(validTokenPlacements.size()));

        return new Position[]{chosenTotemPos, chosenTokenPos};
    }
}
