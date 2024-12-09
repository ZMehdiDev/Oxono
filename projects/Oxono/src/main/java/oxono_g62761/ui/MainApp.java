package oxono_g62761.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import oxono_g62761.model.facade.ModelFacade;
import oxono_g62761.ui.controller.GameController;
import oxono_g62761.ui.view.GameView;
import oxono_g62761.ui.view.RulesView;

public class MainApp extends Application {

    private Stage primaryStage; // Fenêtre principale de l'application

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.primaryStage.setTitle("Oxono");

        // Lancer la vue des règles comme première étape
        showRulesView();
    }

    private void showRulesView() {
        RulesView rulesView = new RulesView();

        // Gestion du bouton "Start Game"
        rulesView.getStartGameButton().setOnAction(event -> {
            int selectedBoardSize = rulesView.getSelectedBoardSize();
            showGameView(selectedBoardSize); // Passe la taille du plateau
        });

        Scene scene = new Scene(rulesView.getView(), 400, 500);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void showGameView(int boardSize) {
        ModelFacade modelFacade = new ModelFacade(boardSize);
        GameView gameView = new GameView(boardSize);
        new GameController(modelFacade, gameView);

        // Transition vers la vue du jeu
        Scene scene = new Scene(gameView.getView(), 600, 700);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
