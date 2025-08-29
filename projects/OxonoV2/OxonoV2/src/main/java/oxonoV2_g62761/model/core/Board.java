package oxonoV2_g62761.model.core;

import java.util.*;

/**
 * Represents the Oxono game board, containing token and totem placements,
 * and providing the core logic for movements and victory checking.
 */
public class Board {

    //============ ATTRIBUTES ============

    private final int size;
    private final Token[][] grid;
    private final Totem totemX;
    private final Totem totemO;
    private Totem lastMovedTotem;

    /**
     * Constructs the game board and places the totems at the center.
     *
     * @param size Size of the board (must be >= 4)
     */
    public Board(int size) {
        if (size < 4) throw new IllegalArgumentException("Board size must be >= 4");
        this.size = size;
        this.grid = new Token[size][size];

        // Center positions
        int mid = size / 2;
        this.totemX = new Totem(Symbol.X, "cyan", new Position(mid - 1, mid - 1));
        this.totemO = new Totem(Symbol.O, "cyan", new Position(mid, mid));
        this.lastMovedTotem = null;
    }

    //============ GETTER AND SETTER ============

    public int getSize() {
        return size;
    }

    public Token getTokenAt(Position pos) {
        if (!isInside(pos)) throw new IllegalArgumentException("Out of board: " + pos);
        return grid[pos.x()][pos.y()];
    }


    public Totem getTotem(Symbol symbol) {
        return symbol == Symbol.X ? totemX : totemO;
    }


    public boolean isInside(Position pos) {
        return pos.x() >= 0 && pos.y() >= 0 && pos.x() < size && pos.y() < size;
    }

    public boolean isFree(Position pos) {
        return isInside(pos) && grid[pos.x()][pos.y()] == null
                && !pos.equals(totemX.getPosition())
                && !pos.equals(totemO.getPosition());
    }

    //============ BOARD INFORMATION ============

    public List<Position> getFreeAdjacent(Position from) {
        return Arrays.stream(new int[][]{
                        {0, 1}, {1, 0}, {-1, 0}, {0, -1}
                })
                .map(dir -> new Position(from.x() + dir[0], from.y() + dir[1]))
                .filter(this::isFree)
                .toList();
    }

    //============ TOTEM MOVEMENT AND INFORMATION ============

    public List<Position> getValidMovesForTotem(Symbol symbol) {
        Position from = getTotem(symbol).getPosition();
        return java.util.stream.IntStream.range(0, size)
                .boxed()
                .flatMap(x -> java.util.stream.IntStream.range(0, size)
                        .mapToObj(y -> new Position(x, y)))
                .filter(p -> !p.equals(from))
                .filter(p -> canMoveTotem(symbol, p))
                .toList();
    }

    public boolean canMoveTotem(Symbol symbol, Position target) {
        Totem totem = getTotem(symbol);
        Position from = totem.getPosition();

        if (!isInside(target)) return false;

        if (!isEnclave(from)) {
            if (from.x() != target.x() && from.y() != target.y()) return false;
            if (!isFree(target)) return false;
            int dx = Integer.compare(target.x(), from.x());
            int dy = Integer.compare(target.y(), from.y());
            for (int x = from.x() + dx, y = from.y() + dy; x != target.x() || y != target.y(); x += dx, y += dy) {
                if (!isFree(new Position(x, y))) return false;
            }
            return true;
        }

        // Enclavé : cas C -> rangée ET colonne bouchées => n'importe où libre
        if (isRowBlocked(from) && isColBlocked(from)) {
            return isFree(target); // pas de contrainte d'axe ici (règle C)
        }

        // Enclavé standard : saut jusqu'à la première case libre dans l’axe
        if (from.x() != target.x() && from.y() != target.y()) return false;
        Position sautPossible = findFirstEmptyAfterObstacles(from, target);
        return target.equals(sautPossible);
    }

    private boolean isRowBlocked(Position p){
        for (int y = 0; y < size; y++) {
            Position q = new Position(p.x(), y);
            if (isFree(q)) return false;
        }
        return true;
    }
    private boolean isColBlocked(Position p){
        for (int x = 0; x < size; x++) {
            Position q = new Position(x, p.y());
            if (isFree(q)) return false;
        }
        return true;
    }

    public boolean isEnclave(Position pos) {
        for (Position adj : getFreeAdjacent(pos)) {
            return false; // Au moins une case libre autour
        }
        return true;
    }

    public Position findFirstEmptyAfterObstacles(Position from, Position target) {
        int dx = Integer.compare(target.x(), from.x());
        int dy = Integer.compare(target.y(), from.y());

        int x = from.x() + dx;
        int y = from.y() + dy;

        boolean foundObstacle = false;

        while (isInside(new Position(x, y))) {
            Position current = new Position(x, y);
            if (isFree(current)) {
                return foundObstacle ? current : null;
            } else {
                foundObstacle = true;
            }
            x += dx;
            y += dy;
        }

        return null;
    }

    public void moveTotem(Symbol symbol, Position target) {
        if (!canMoveTotem(symbol, target)) {
            throw new IllegalArgumentException("Invalid totem movement to " + target);
        }
        Totem totem = getTotem(symbol);
        totem.setPosition(target);
        lastMovedTotem = totem;
    }

    //============ TOKEN PLACEMENT ============

    public List<Position> getValidTokenPlacements() {
        int size = getSize();

        return java.util.stream.IntStream.range(0, size)
                .boxed()
                .flatMap(x -> java.util.stream.IntStream.range(0, size)
                        .mapToObj(y -> new Position(x, y)))
                .filter(this::isFree)
                .toList();
    }

    public void placeToken(Position pos, Token token) {
        if (!isFree(pos)) {
            throw new IllegalArgumentException("Position " + pos + " is not available");
        }
        grid[pos.x()][pos.y()] = token;
    }

    public void removeToken(Position pos) {
        if (!isInside(pos) || grid[pos.x()][pos.y()] == null) {
            throw new IllegalArgumentException("No token to remove at " + pos);
        }
        grid[pos.x()][pos.y()] = null;
    }

    //============ WIN/DRAW CHECKS ============

    public boolean isBoardFull() {
        return java.util.stream.IntStream.range(0, size * size)
                .mapToObj(i -> new Position(i / size, i % size))
                .noneMatch(this::isFree);
    }

    public boolean checkVictory(Position pos) {
        Token token = grid[pos.x()][pos.y()];
        if (token == null) return false;

        Symbol symbol = token.getSymbol();
        Color color = token.getColorPawn();

        return isAligned(pos, symbol, null) || isAligned(pos, null, color);
    }

    private boolean isAligned(Position pos, Symbol symbol, Color color) {
        return countConsecutive(pos, 1, 0, symbol, color) + countConsecutive(pos, -1, 0, symbol, color) + 1 >= 4
                || countConsecutive(pos, 0, 1, symbol, color) + countConsecutive(pos, 0, -1, symbol, color) + 1 >= 4;
    }

    private int countConsecutive(Position pos, int dx, int dy, Symbol symbol, Color color) {
        int count = 0;
        int x = pos.x() + dx, y = pos.y() + dy;

        while (x >= 0 && y >= 0 && x < size && y < size) {
            Token token = grid[x][y];
            if (token == null) break;
            if ((symbol != null && token.getSymbol() != symbol)
                    || (color != null && token.getColorPawn() != color)) break;
            count++;
            x += dx;
            y += dy;
        }
        return count;
    }
}
