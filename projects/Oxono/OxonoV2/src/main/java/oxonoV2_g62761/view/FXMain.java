package oxonoV2_g62761.view;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import oxonoV2_g62761.controller.FXRouter;

public class FXMain extends Application {

    @Override
    public void start(Stage primaryStage) {
        /* Initialise le router */
        FXRouter.setStage(primaryStage);

        /* Vue menu initiale */
        MenuView menuView = new MenuView();

        Scene scene = new Scene(menuView, 600, 400);
        /*  oxono.css est déjà ajouté par FXRouter pour les vues suivantes,
            mais on le met aussi ici pour le menu.  */
        scene.getStylesheets().add(
                getClass().getResource("/css/oxono.css").toExternalForm());

        primaryStage.setTitle("Oxono");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) { launch(args); }
}
