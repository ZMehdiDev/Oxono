package g62761.dev.ascii.model;

public class AsciiPaint {

    private final Drawing drawing;

    public AsciiPaint(Drawing drawing) {
        this.drawing = drawing;
    }

    public void addCircle(double centerX, double centerY,
                          double radius, char color){
        Circle circle = new Circle(new Point(centerX, centerY),
                radius, color);
        drawing.getShapes().add(circle);
    }
    public void addRectangle(double upperLeftX, double upperLeftY,
                             double height, double width, char color){
        Rectangle rectangle = new Rectangle(new Point(upperLeftX, upperLeftY),
                width, height, color);
        drawing.getShapes().add(rectangle);
    }

    public void addSquare(double upperLeftX, double upperLeftY,
                             double height, double width, char color){
        Square square = new Square(new Point(upperLeftX, upperLeftY),
                width, height, color);
        drawing.getShapes().add(square);
    }

    public char getColorAt(int x, int y){
        for (Shape s: drawing.getShapes()){
            if (s.isInside(new Point(x, y))){
                return s.getColor();
            }
        }
        return ' ';
    }

    public int getWidth(){
        return drawing.getWidth();
    }

    public int getHeight(){
        return drawing.getHeight();
    }

    public void setColor(int index, char color){
        drawing.getShapes().get(index).setColor(color);
    }

    public void moveShape(int index, double dx, double dy){
        drawing.getShapes().get(index).move(dx, dy);
    }

    public void removeShape(int index){
        drawing.getShapes().remove(index);
    }


    public void group(int... index){
        char color = drawing.getShapes().get(index.length).getColor();
        Group group = new Group(color);
        for (int i : index){
            group.addShape(drawing.getShapes().get(i));
        }
        for (int i : index){
            drawing.getShapes().remove(i);
        }
        drawing.getShapes().add(group);
    }

    public void ungroup(int index){
        Group group = (Group) drawing.getShapes().get(index);
        for (Shape shape : group.getShapes()){
            drawing.getShapes().add(shape);
        }
        for (Shape shape : group.getShapes()){
            group.getShapes().remove(shape);
        }
    }
}
