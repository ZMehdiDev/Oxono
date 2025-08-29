package oxonoV2_g62761.model.core;

public record Position(int x, int y) {
    @Override
    public String toString() {
        return "Position{" + "x=" + (x + 1) + ", y=" + (y + 1) + '}';
    }
}