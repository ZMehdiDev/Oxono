package oxonoV2_g62761.view;

import javafx.geometry.Insets;
import javafx.scene.layout.*;
import oxonoV2_g62761.controller.GameController;

public class GameView extends BorderPane {

    public final BoardView boardView;
    public final InfoView infoView;
    public final LogView logView;
    public final ControlView controlView;

    public GameView(int boardSize, String mode, String iaLevel) {
        // Création des composants de la vue
        boardView = new BoardView(boardSize);
        infoView = new InfoView();
        logView = new LogView();
        controlView = new ControlView();

        // Placement dans le BorderPane
        setCenter(boardView);

        VBox rightBox = new VBox(10, infoView, logView);
        rightBox.setPadding(new Insets(10));
        setRight(rightBox);

        setBottom(controlView);
        BorderPane.setMargin(controlView, new Insets(10, 10, 10, 10));

        // Lancer le contrôleur (gère logique et interactions)
        new GameController(this, boardSize, mode, iaLevel);
    }
}
