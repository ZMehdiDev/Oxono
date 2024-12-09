package oxono_g62761.ui.controller;

import oxono_g62761.ui.view.RulesView;

public class RulesController {

    private final RulesView rulesView;
    private Runnable onGameStart;

    public RulesController(RulesView rulesView) {
        this.rulesView = rulesView;
        attachEventHandlers();
    }

    private void attachEventHandlers() {
        rulesView.getStartGameButton().setOnAction(event -> {
            if (onGameStart != null) {
                onGameStart.run();
            }
        });
    }

    public void setOnGameStart(Runnable onGameStart) {
        this.onGameStart = onGameStart;
    }

    public int getSelectedBoardSize() {
        return rulesView.getSelectedBoardSize();
    }
}
