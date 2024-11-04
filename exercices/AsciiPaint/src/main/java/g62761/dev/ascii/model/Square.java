package g62761.dev.ascii.model;

public class Square extends Rectangle {
    public Square(Point upperLeft, double width, double height, char color) {
        super(upperLeft, width, height, color);
    }

    @Override
    public String toString() {
        return "Square";
    }
}

