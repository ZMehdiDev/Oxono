package oxonoV2_g62761.model.core;
/**
 * Simple record representing a position on the board.
 * Stores x and y coordinates (0-based), but its toString()
 * shows them as 1-based for easier reading.
 */

public record Position(int x, int y) {
    @Override
    public String toString() {
        return "Position{" + "x=" + (x + 1) + ", y=" + (y + 1) + '}';
    }
}