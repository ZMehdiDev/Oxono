package g62761.dev.ascii.model.command;

import g62761.dev.ascii.model.Drawing;
import g62761.dev.ascii.model.Shape;

import java.awt.*;

public class ChangeColor implements Command{

    private Drawing drawing;
    private Shape shape;
    private char oldColor;
    private char newColor;

    public ChangeColor(Drawing drawing, Shape shape, char newColor) {
        this.drawing = drawing;
        this.shape = shape;
        this.oldColor = shape.getColor();
        this.newColor = newColor;
    }

    @Override
    public void execute() {
        shape.setColor(newColor);
    }

    @Override
    public void unexecute() {
        shape.setColor(oldColor);
    }
}
