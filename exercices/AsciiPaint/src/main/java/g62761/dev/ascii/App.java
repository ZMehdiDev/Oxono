package g62761.dev.ascii;

import g62761.dev.ascii.model.*;
import g62761.dev.ascii.view.View;

public class App {
    public static void main(String[] args) {
        View view = new View();
        Drawing drawing = new Drawing(50, 50);

        drawing.getShapes().add(new Square(new Point(22,25),3,3,'W'));
        drawing.getShapes().add(new Square(new Point(25,22),3,3,'c'));
        //drawing.getShapes().getFirst().move(20,10);
        //drawing.getShapes().remove(1);
        //drawing.getShapes().getFirst().setColor('O');
        for (Shape shape: drawing.getShapes()){
            System.out.println(shape);
        }

        view.display(new AsciiPaint(drawing));
    }
}
