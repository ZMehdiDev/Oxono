package oxono_g62761.ui.controller;

import oxono_g62761.model.entities.Position;
import oxono_g62761.model.entities.Totem;
import oxono_g62761.model.facade.ModelFacade;
import oxono_g62761.ui.view.GameView;

public class GameController {

    private final ModelFacade modelFacade;
    private final GameView gameView;
    private Totem selectedTotem; // Totem sélectionné

    public GameController(ModelFacade modelFacade, GameView gameView) {
        this.modelFacade = modelFacade;
        this.gameView = gameView;

        updateView(); // Initialise la vue
        attachEventHandlers(); // Attache les gestionnaires d'événements
        startTurn(); // Démarre le premier tour
    }

    private void attachEventHandlers() {
        gameView.setOnCellClicked((row, col, event) -> handleCellClick(new Position(row, col)));

        gameView.getUndoButton().setOnAction(event -> {
            modelFacade.undoAction();
            updateView();
        });

        gameView.getRedoButton().setOnAction(event -> {
            modelFacade.redoAction();
            updateView();
        });

        gameView.getQuitButton().setOnAction(event -> System.exit(0));
    }

    private void startTurn() {
        gameView.showMessage("Clique sur le totem que tu veux bouger.");
        selectedTotem = null;
    }

    private void handleCellClick(Position position) {
        if (selectedTotem == null) {
            handleTotemSelection(position);
        } else if (modelFacade.getValidTotemPos(selectedTotem).contains(position)) {
            handleTotemMove(position);
        } else if (modelFacade.getValidInsertPos().contains(position)) {
            handleTokenPlacement(position);
        } else {
            gameView.showError("Clic invalide. Essayez encore.");
        }
    }

    private void handleTotemSelection(Position position) {
        Totem totem = (Totem) modelFacade.getPawnAt(position);

        if (totem != null) {
            selectedTotem = totem;
            gameView.showMessage("Clique maintenant sur la case où tu veux déplacer le totem.");
        } else {
            gameView.showError("Ce n'est pas un totem valide. Sélectionnez un totem.");
        }
    }

    private void handleTotemMove(Position position) {
        modelFacade.moveTotem(selectedTotem, position);
        selectedTotem = null;
        gameView.showMessage("Totem déplacé. Place maintenant un de tes pions.");
        updateView();
    }

    private void handleTokenPlacement(Position position) {
        modelFacade.insertToken(position);
        updateView();

        if (modelFacade.checkWin(position)) {
            gameView.showMessage("Félicitations ! " + modelFacade.getCurrentPlayer().getColor() + " a gagné !");
            return;
        }

        modelFacade.switchPlayer();
        startTurn();
    }

    private void updateView() {
        gameView.updateBoard(modelFacade.getBoardState());
        gameView.updatePlayerInfo(
                modelFacade.getCurrentPlayer().getColor(),
                modelFacade.getCurrentPlayer().getIntTokens()
        );
    }
}
