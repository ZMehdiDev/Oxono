package g62761.dev.ascii.model;

import java.util.ArrayList;
import java.util.List;

public class Group extends ColoredShape{

    private List<Shape> shapeList;

    public Group(char color) {
        super(color);


    }

    @Override
    public void move(double dx, double dy) {

    }

    @Override
    public boolean isInside(Point p) {
        return false;
    }

    protected void addShape(Shape shape){
        shapeList.add(shape);
    }

    protected List<Shape> getShapes(){
        for (Shape s : shapeList){
            System.out.println("forme s"+ s);
        }
        return shapeList;
    }
}
