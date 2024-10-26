package g62761.MeteoApp;

import g62761.MeteoApp.controller.Controller;
import g62761.MeteoApp.model.Model;
import g62761.MeteoApp.view.MainView;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        // Initialisation du modèle
        Model model = new Model();

        // Initialisation de la vue principale
        MainView mainView = new MainView(stage);

        // Initialisation du contrôleur
        Controller controller = new Controller(model, mainView);

        // Association du contrôleur à la vue principale
        mainView.setController(controller);

        // Affichage de la scène
        stage.setTitle("MétéoApp");
        stage.show();
    }
}
