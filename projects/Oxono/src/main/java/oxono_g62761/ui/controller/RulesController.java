package oxono_g62761.ui.controller;

import javafx.event.ActionEvent;
import oxono_g62761.ui.view.RulesView;

import java.util.function.Consumer;

public class RulesController {

    private final RulesView rulesView;
    private final Consumer<Integer> onStartGame; // Callback to notify MainApp

    public RulesController(RulesView rulesView, Consumer<Integer> onStartGame) {
        this.rulesView = rulesView;
        this.onStartGame = onStartGame;
        attachEventHandlers();
    }

    private void attachEventHandlers() {
        rulesView.getStartGameButton().setOnAction(this::handleStartGame);
    }

    private void handleStartGame(ActionEvent event) {
        int boardSize = rulesView.getSelectedBoardSize();
        onStartGame.accept(boardSize); // Notify MainApp to transition
    }
}
