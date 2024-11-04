package g62761.dev.ascii.model.command;

import g62761.dev.ascii.model.Drawing;
import g62761.dev.ascii.model.Shape;

public class DeleteCommand implements Command{

    private Drawing drawing;
    private int index;
    private Shape shape;


    public DeleteCommand(Drawing drawing, int index) {
        this.drawing = drawing;
        this.index = index;
        this.shape = drawing.getShapes().get(index);
    }

    //Supprime la forme
    @Override
    public void execute() {
        drawing.getShapes().remove(index);
    }

    //Restaure la forme
    @Override
    public void unexecute() {
        drawing.getShapes().add(index, shape);

    }

}
