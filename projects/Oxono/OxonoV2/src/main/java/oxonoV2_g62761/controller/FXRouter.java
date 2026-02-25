package oxonoV2_g62761.controller;

import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import oxonoV2_g62761.view.GameView;
import oxonoV2_g62761.view.MenuView;

import java.util.Objects;

public final class FXRouter {

    /* ---------- RÉFÉRENCE UNIQUE AU STAGE ---------- */
    private static Stage primaryStage;

    /** Appelé une seule fois au démarrage (FXMain) */
    public static void setStage(Stage stage) { primaryStage = stage; }

    /* ---------- CHEMIN CSS CENTRALISÉ ---------- */
    private static final String MAIN_CSS =
            Objects.requireNonNull(FXRouter.class.getResource("/css/oxono.css")).toExternalForm();

    /* ---------- NAVIGATION GÉNÉRIQUE ---------- */
    private static void show(Pane root, double w, double h, String title) {
        Scene scene = new Scene(root, w, h);
        scene.getStylesheets().add(MAIN_CSS);  // CSS injecté partout
        primaryStage.setTitle(title);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /* ---------- VUE PARTIE ---------- */
    public static void goToGameView(int boardSize, String mode, String iaLevel) {
        GameView gameView = new GameView(boardSize, mode, iaLevel);
        show(gameView, 1000, 700, "Oxono - Partie en cours");
    }

    /* ---------- VUE MENU ---------- */
    public static void goToMenuView() {
        MenuView menu = new MenuView();
        show(menu, 600, 400, "Oxono"); // réutilise la méthode show(...)
    }

}
