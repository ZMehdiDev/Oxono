package g62761.dev.ascii.view;

import g62761.dev.ascii.model.AsciiPaint;

public class View {

    public void display(AsciiPaint paint){
        int width = paint.getWidth();
        int height = paint.getHeight();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                System.out.print(paint.getColorAt(x, y));
            }
            System.out.println();
        }
    }
}
