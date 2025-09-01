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

    /**
     * Checks if a given position is available to play on.
     * A spot is considered free if:
     * - it's inside the board,
     * - there's no token already on it,
     * - and it's not currently occupied by one of the two totems.
     *
     * @param pos the position we want to check
     * @return true if the spot is free, false otherwise
     */
    public boolean isFree(Position pos) {
        return isInside(pos) && grid[pos.x()][pos.y()] == null
                && !pos.equals(totemX.getPosition())
                && !pos.equals(totemO.getPosition());
    }

    //============ BOARD INFORMATION ============

    /**
     * Finds all the free spots directly next to a given position.
     * It only looks up, down, left and right (no diagonals).
     * A spot counts as "free" if it’s inside the board, not occupied,
     * and not on a totem.
     *
     * @param from the starting position to check around
     * @return a list of all free adjacent positions
     */
    public List<Position> getFreeAdjacent(Position from) {
        return Arrays.stream(new int[][]{
                        {0, 1}, {1, 0}, {-1, 0}, {0, -1}
                })
                .map(dir -> new Position(from.x() + dir[0], from.y() + dir[1]))
                .filter(this::isFree)
                .toList();
    }

    //============ TOTEM MOVEMENT AND INFORMATION ============

    /**
     * Gets every possible move a totem can make on the board.
     * It checks all positions and only keeps the ones where the totem
     * (with the given symbol) can legally move, based on the game rules.
     *
     * @param symbol the symbol (X or O) of the totem we want to move
     * @return a list of valid target positions for that totem
     */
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

    /**
     * Checks if a totem can legally move to a given target position.
     * Rules covered here:
     * - The target must be inside the board.
     * - If the totem isn’t stuck (not enclave):
     *   → it can only move in a straight line (same row or same column),
     *   → the target must be free,
     *   → and the path between the start and target must be clear (no pieces in the way).
     * - If the totem is enclave (surrounded):
     *   → Case C: if both its row and column are blocked, it can move to any free spot.
     *   → Otherwise, it can “jump” over obstacles until the first empty cell in the same row or column.
     *
     * @param symbol the symbol (X or O) of the totem we want to move
     * @param target the target position we want to move to
     * @return true if the move is valid, false otherwise
     */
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

    /**
     * Finds the first free cell in a straight line after at least one obstacle.
     *
     * The method starts from a given position and moves step by step in the
     * direction of the target. If it meets an obstacle, it keeps going until it
     * finds the first empty spot right after. If no such spot exists, it returns null.
     *
     * @param from the starting position (where the totem currently is)
     * @param target the direction we want to look toward
     * @return the first free position after obstacles, or null if none found
     */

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

    /**
     * Counts how many tokens are aligned in a given direction
     * starting from a position (not including the starting spot itself).
     *
     * It keeps moving step by step (dx, dy) until:
     * - it goes out of the board,
     * - or it finds an empty cell,
     * - or it finds a token that doesn’t match the given symbol or color.
     *
     * @param pos the starting position (the reference point)
     * @param dx the horizontal step (e.g. -1, 0, or 1)
     * @param dy the vertical step (e.g. -1, 0, or 1)
     * @param symbol the symbol to match (X/O), can be null if only color matters
     * @param color the color to match (Black/Pink), can be null if only symbol matters
     * @return the number of consecutive tokens found in that direction
     */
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
