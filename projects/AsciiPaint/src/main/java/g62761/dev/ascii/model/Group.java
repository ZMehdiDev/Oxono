package g62761.dev.ascii.model;

import java.util.ArrayList;
import java.util.List;

public class Group extends ColoredShape {

    private final List<Shape> shapes;

    public Group(char color, List<Shape> shapes) {
        super(color);
        this.shapes = new ArrayList<>(shapes); // Initialise avec les formes passées en paramètre
    }

    @Override
    public void move(double dx, double dy) {
        // Déplace chaque forme dans le groupe de dx et dy
        for (Shape shape : shapes) {
            shape.move(dx, dy);
        }
    }

    @Override
    public boolean isInside(Point p) {
        // Vérifie si le point p est dans l'une des formes du groupe
        for (Shape shape : shapes) {
            if (shape.isInside(p)) {
                return true;
            }
        }
        return false;
    }

    protected void addShape(Shape shape) {
        shapes.add(shape);
    }

    protected List<Shape> getShapes() {
        // Affiche et retourne les formes du groupe
        for (Shape s : shapes) {
            System.out.println("Forme : " + s);
        }
        return shapes;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Group avec les formes :\n");
        for (Shape s : shapes) {
            sb.append(s.toString()).append("\n");
        }
        return sb.toString();
    }
}
