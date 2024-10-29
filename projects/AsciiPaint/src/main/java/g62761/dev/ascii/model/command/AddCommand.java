package g62761.dev.ascii.model.command;

import g62761.dev.ascii.model.Drawing;
import g62761.dev.ascii.model.Shape;

public class AddCommand implements Command{

    private Drawing drawing;
    private Shape shape;

    public AddCommand(Drawing drawing, Shape shape) {
        this.drawing = drawing;
        this.shape = shape;
    }

    @Override
    public void execute() {
        drawing.getShapes().add(shape);
    }

    @Override
    public void unexecute() {
        drawing.getShapes().remove(shape);
    }

    @Override
    public String toString() {
        return "AddCommand{" +
                "drawing=" + drawing +
                ", shape=" + shape +
                '}';
    }
}
