package g62761.dev.ascii.model;

public class Rectangle extends ColoredShape{

    private double width;
    private double height;
    private Point upperLeft;

    public Rectangle(Point upperLeft, double width,
                     double height, char color) {
        super(color);
        this.upperLeft = upperLeft;
        this.width = width;
        this.height = height;
    }

    @Override
    public void move(double dx, double dy) {
        upperLeft.setX(dx);
        upperLeft.setY(dy);
    }

    @Override
    public boolean isInside(Point p) {
        double x = p.getX();
        double y = p.getY();
        double left = upperLeft.getX();
        double top = upperLeft.getY();
        double right = left + width;
        double bottom = top + height;
        return x >= left && x <= right
                && y >= top && y <= bottom;
    }

    @Override
    public String toString() {
        return "Rectangle";
    }
}
