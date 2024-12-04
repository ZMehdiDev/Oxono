package oxono_g62761.model.entities;

/**
 * Represents a position on the game board using x and y coordinates.
 *
 * This class is immutable and utilizes the `record` feature for simplicity.
 */
public record Position(int x, int y) {

    /**
     * Provides a string representation of the position in the format:
     * Position{x=<x-coordinate>, y=<y-coordinate>}.
     *
     * @return A string representing the position.
     */
    @Override
    public String toString() {
        return "Position{" +
                "x=" + (x+1) +
                ", y=" + (y+1) +
                '}';
    }
}
