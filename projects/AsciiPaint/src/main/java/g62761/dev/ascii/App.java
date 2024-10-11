package g62761.dev.ascii;

import g62761.dev.ascii.controller.AsciiController;
import g62761.dev.ascii.model.*;
import g62761.dev.ascii.view.View;

public class App {
    public static void main(String[] args) throws InterruptedException {
        AsciiController asciiController = new AsciiController();

        asciiController.start();
    }
}
