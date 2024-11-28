package oxono_g62761;

import oxono_g62761.Controller.GameControllerConsole;
import oxono_g62761.Model.Game;
import oxono_g62761.View.GameViewConsole;

public class MainConsole {

    public static void main(String[] args) {

        System.out.println("Test");

        GameControllerConsole controllerConsole = new GameControllerConsole();

        controllerConsole.play();
    }
}
