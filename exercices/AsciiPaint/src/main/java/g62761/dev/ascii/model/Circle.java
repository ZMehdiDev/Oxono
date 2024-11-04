package g62761.dev.ascii.model;

public class Circle extends ColoredShape {

    private double radius;
    private Point center;

    public Circle(Point center, double radius, char color) {
        super(color);
        this.radius = radius;
        this.center = center;
    }


    @Override
    public void move(double dx, double dy) {
        center.setX(center.getX() + dx);  // Ajout de dx à la coordonnée x actuelle
        center.setY(center.getY() + dy);  // Ajout de dy à la coordonnée y actuelle
    }


    @Override
    public boolean isInside(Point p) {
        double distance =
                Math.sqrt(Math.pow(p.getX() - center.getX(), 2)
                        + Math.pow(p.getY() - center.getY(), 2));
        return distance <= radius;
    }

    @Override
    public String toString() {
        return "Circle";
    }
}
