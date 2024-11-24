package oxono_g62761.Model;

public record Position(int x, int y) {

    @Override
    public String toString() {
        return "Position{" +
                "x=" + x +
                ", y=" + y +
                '}';
    }
}
