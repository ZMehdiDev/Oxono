package oxono_g62761.ui.controller;

import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import oxono_g62761.model.entities.*;
import oxono_g62761.model.facade.ModelFacade;
import oxono_g62761.model.strategy.Strategy;
import oxono_g62761.ui.view.GameView;

import java.util.List;
import java.util.function.Consumer;

public class GameController {

    private final ModelFacade modelFacade;
    private final GameView gameView;
    private Totem selectedTotem;
    private boolean isPlacementPhase = false;
    private final Strategy botStrategy;
    private final Consumer<Void> onReturnToRulesView; // Callback for returning to RulesView

    public GameController(ModelFacade modelFacade, GameView gameView, Strategy botStrategy, Consumer<Void> onReturnToRulesView) {
        this.modelFacade = modelFacade;
        this.gameView = gameView;
        this.botStrategy = botStrategy;
        this.onReturnToRulesView = onReturnToRulesView;

        updateView(); // Initialize the view with the current game state
        attachEventHandlers(); // Attach event listeners
        startTurn(); // Begin the first turn
    }

    private void attachEventHandlers() {
        gameView.setOnCellClicked((row, col, event) -> {
            if (modelFacade.getCurrentPlayer().isHuman()) {
                handleCellClick(new Position(row, col));
            }
        });

        gameView.getUndoButton().setOnAction(event -> {
            modelFacade.switchPlayer();
            try {
                modelFacade.undoAction();
                modelFacade.undoAction();
                modelFacade.switchPlayer();
                modelFacade.undoAction();
                modelFacade.undoAction();
                gameView.addMessage("Action undone.");
                updateView();
            }catch (IllegalArgumentException e){
                gameView.addMessage(e.getMessage());
            }
        });

        gameView.getRedoButton().setOnAction(event -> {
            try {
                updateView();
                modelFacade.redoAction();
                modelFacade.redoAction();
                modelFacade.switchPlayer();
                modelFacade.redoAction();
                modelFacade.redoAction();
                modelFacade.switchPlayer();
                gameView.addMessage("Action redone.");
            }catch (IllegalArgumentException e){
                gameView.addMessage(e.getMessage());
            }
        });

        gameView.getQuitButton().setOnAction(event -> {
            showForfeitAlert();
            gameView.addMessage("Game quit by user.");
        });
    }

    private void startTurn() {
        if (!modelFacade.getCurrentPlayer().isHuman()) {
            executeBotTurn();
        } else {
            gameView.addMessage("Player " + modelFacade.getCurrentPlayer().getColor() + ", select a totem to move.");
            selectedTotem = null;
            isPlacementPhase = false;
        }
    }

    private void executeBotTurn() {
        new Thread(() -> {
            try {
                Thread.sleep(500);

                Totem totem = botStrategy.chooseTotem();
                Position movePos = botStrategy.chooseTotemPosition(totem);
                modelFacade.moveTotem(totem, movePos);

                Platform.runLater(() -> {
                    gameView.addMessage("Bot moved totem to position: " + movePos);
                    updateView();
                });

                Thread.sleep(500);

                Position tokenPos = botStrategy.chooseTokenPosition();
                modelFacade.insertToken(tokenPos);

                Platform.runLater(() -> {
                    gameView.addMessage("Bot placed token at position: " + tokenPos);
                    updateView();

                    if (modelFacade.checkWin(tokenPos)) {
                        showWinnerAlert("Bot");
                    } else {
                        modelFacade.switchPlayer();
                        startTurn();
                    }
                });

            } catch (Exception e) {
                Platform.runLater(() -> gameView.showError("Bot encountered an error: " + e.getMessage()));
            }
        }).start();
    }

    private void handleCellClick(Position position) {
        if (isPlacementPhase) {
            if (modelFacade.getValidInsertPos().contains(position)) {
                handleTokenPlacement(position);
            } else {
                gameView.showError("Invalid token placement. Please select a valid position.");
            }
        } else {
            if (selectedTotem == null) {
                handleTotemSelection(position);
            } else if (modelFacade.getValidTotemPos(selectedTotem).contains(position)) {
                handleTotemMove(position);
                isPlacementPhase = true;
            } else {
                gameView.showError("Invalid click. Please try again.");
            }
        }
    }

    private List<Position> getGoodTotemPos(Totem totem){
        return modelFacade.getValidTotemPos(totem);
    }

    private void handleTotemSelection(Position position) {
        Totem totem = (Totem) modelFacade.getPawnAt(position);

        if (totem != null) {
            selectedTotem = totem;
            List<Position> goodPos = getGoodTotemPos(selectedTotem);
            for (Position pos : goodPos){
                gameView.highlightCell(pos);
            }
            gameView.addMessage("Totem selected. Click on a valid position to move.");
        } else {
            gameView.showError("Invalid totem selection. Please select one of your own totems.");
        }
    }

    private void handleTotemMove(Position position) {
        List<Position> goodPos = getGoodTotemPos(selectedTotem);
        if (goodPos.contains(position)) {
            modelFacade.moveTotem(selectedTotem, position);
            selectedTotem = null;
            gameView.addMessage("Totem moved successfully. Now place one of your tokens.");
            updateView();
            isPlacementPhase = true;
            List<Position> goodInsertPos = modelFacade.getValidInsertPos();
            for (Position pos : goodInsertPos){
                gameView.highlightCell(pos);
            }
        } else {
            gameView.showError("Invalid move. Please select a valid position.");
        }
    }

    private void handleTokenPlacement(Position position) {
        if (modelFacade.getValidInsertPos().contains(position)) {
            modelFacade.insertToken(position);
            gameView.addMessage("Token placed at position: " + position);

            updateView();

            if (modelFacade.checkWin(position)) {
                showWinnerAlert("Player " + modelFacade.getCurrentPlayer().getColor());
            } else {
                modelFacade.switchPlayer();
                startTurn();
                updateView();
            }
        } else {
            gameView.showError("Invalid token placement. Please select a valid position.");
        }
    }

    private void updateView() {
        List<Integer> currentPlayerTokens = getPlayerTokens(modelFacade.getCurrentPlayer());
        gameView.updateBoard(modelFacade.getBoardState());
        gameView.updatePlayerInfo(
                modelFacade.getCurrentPlayer().getColor(),
                currentPlayerTokens.get(0),
                currentPlayerTokens.get(1)
        );
    }

    private List<Integer> getPlayerTokens(Player player) {
        int xTokens = 0;
        int oTokens = 0;

        for (Token token : player.getNbTokens()) {
            if (token.getSymbol() == Symbol.X) {
                xTokens++;
            } else if (token.getSymbol() == Symbol.O) {
                oTokens++;
            }
        }

        return List.of(xTokens, oTokens);
    }

    private void showWinnerAlert(String winner) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Game Over");
            alert.setHeaderText(null);
            alert.setContentText(winner + " wins! Do you want to return to the rules screen?");

            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    returnToRulesView();
                } else {
                    System.exit(0);
                }
            });
        });
    }

    private void showForfeitAlert() {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Forfeit");
            alert.setHeaderText(null);
            alert.setContentText("The player "+ modelFacade.getCurrentPlayer().getColor() + " forfeit so "+ modelFacade.getOtherPlayer().getColor() + " wins!" +
                    "Do you want to return to the rules screen?");

            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    returnToRulesView();
                } else {
                    System.exit(0);
                }
            });
        });
    }

    private void returnToRulesView() {
        Platform.runLater(() -> onReturnToRulesView.accept(null));
    }


}
