package oxono_g62761.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import oxono_g62761.model.facade.ModelFacade;
import oxono_g62761.model.strategy.RandomStrategy;
import oxono_g62761.model.strategy.Strategy;
import oxono_g62761.ui.controller.GameController;
import oxono_g62761.ui.controller.RulesController;
import oxono_g62761.ui.view.GameView;
import oxono_g62761.ui.view.RulesView;

public class MainApp extends Application {

    private Stage primaryStage;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        showRulesView(); // Start with the rules view
    }

    /**
     * Displays the rules view for the game.
     */
    public void showRulesView() {
        // Toujours créer une nouvelle instance de RulesView
        RulesView rulesView = new RulesView();

        // Crée un nouveau RulesController avec une référence au callback
        RulesController rulesController = new RulesController(rulesView, unused -> {
            int boardSize = rulesView.getSelectedBoardSize();
            showGameView(boardSize); // Lance une nouvelle partie
        });

        Scene rulesScene = new Scene(rulesView.getView());
        primaryStage.setScene(rulesScene);
        primaryStage.setTitle("Game Rules");

        primaryStage.show();
    }


    /**
     * Displays the game view with the selected board size.
     *
     * @param boardSize The size of the board selected in the rules view.
     */
    public void showGameView(int boardSize) {
        // Create new objects for the game
        ModelFacade modelFacade = new ModelFacade(boardSize);
        Strategy botStrategy = new RandomStrategy(modelFacade);
        modelFacade.assignStrategyToBot(botStrategy);

        GameView gameView = new GameView(boardSize);

        // Pass a reference of the `showRulesView` method as a callback
        GameController gameController = new GameController(modelFacade, gameView, botStrategy, unused -> showRulesView());

        Scene gameScene = new Scene(gameView.getView());
        primaryStage.setScene(gameScene);
        primaryStage.setTitle("Oxono Game - " + boardSize + "x" + boardSize);

        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
