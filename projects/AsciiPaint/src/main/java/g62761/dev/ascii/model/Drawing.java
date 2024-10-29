package g62761.dev.ascii.model;

import java.util.ArrayList;
import java.util.List;

public class Drawing {

    private int width;
    private int height;
    private List<Shape> shapes;

    public Drawing(int width, int height) {
        this.width = width;
        this.height = height;
        this.shapes = new ArrayList<>();
    }

    @Override
    public String toString() {
        return "Drawing{" +
                "width=" + width +
                ", height=" + height +
                ", shapes=" + shapes +
                '}';
    }

    private void add(Shape shape){
        shapes.add(shape);
    }
    private void remove(Shape shape){
        shapes.remove(shape);
    }
    private void remove(int index){
        shapes.remove(index);
    }
   private Shape getShapeAt(Point point){
        for (Shape s : shapes){
            if (s.isInside(point)){
                return s;
            }
        }
        return null;
    }
    private Shape getShapeAt(int index){
        return shapes.get(index);
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public List<Shape> getShapes() {
        return shapes;
    }


}
