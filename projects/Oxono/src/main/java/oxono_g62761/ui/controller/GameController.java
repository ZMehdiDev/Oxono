package oxono_g62761.ui.controller;

import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import oxono_g62761.model.entities.*;
import oxono_g62761.model.facade.ModelFacade;
import oxono_g62761.model.strategy.Strategy;
import oxono_g62761.ui.view.GameView;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class GameController {

    private final ModelFacade modelFacade;
    private final GameView gameView;
    private Totem selectedTotem;
    private boolean isPlacementPhase = false;
    private final Strategy botStrategy;
    private int actionDo = 0;
    private boolean isBotTurn = false;

    private final Consumer<Void> onReturnToRulesView; // Callback for returning to RulesView

    public GameController(ModelFacade modelFacade, GameView gameView, Strategy botStrategy, Consumer<Void> onReturnToRulesView) {
        this.modelFacade = modelFacade;
        this.gameView = gameView;
        this.botStrategy = botStrategy;
        this.onReturnToRulesView = onReturnToRulesView;
        this.modelFacade.addObserver(gameView);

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
            if ((actionDo == 0 )|| selectedTotem != null || isPlacementPhase) {
                gameView.addMessage("Undo is not available at the start of the game or during a placement phase.");
                return;
            }
            try {
                modelFacade.switchPlayer();
                modelFacade.undoAction();
                modelFacade.undoAction();
                actionDo -= 2; // Décrémente pour deux actions
                modelFacade.switchPlayer();
                modelFacade.undoAction();
                modelFacade.undoAction();
                actionDo -= 2; // Décrémente pour deux actions du bot
                List<Token> pinkTokens = modelFacade.getPlayerTokens(modelFacade.getPlayerPink());
                List<Token> blackTokens = modelFacade.getPlayerTokens(modelFacade.getPlayerBlack());
                gameView.updateTokenStacks(pinkTokens, blackTokens);
                gameView.addMessage("Action undone.");
                updateView();
            } catch (IllegalArgumentException e) {
                gameView.addMessage("No actions to undo: " + e.getMessage());
            }
        });

        gameView.getRedoButton().setOnAction(event -> {
            if (selectedTotem != null || isPlacementPhase) {
                gameView.addMessage("Redo is not available at the start of the game or during a placement phase.");
                return;
            }
            try {
                modelFacade.redoAction();
                modelFacade.redoAction();
                actionDo += 2; // Incrémente pour deux actions du bot
                modelFacade.switchPlayer();
                modelFacade.redoAction();
                modelFacade.redoAction();
                actionDo += 2; // Incrémente pour deux actions du joueur
                modelFacade.switchPlayer();
                List<Token> pinkTokens = modelFacade.getPlayerTokens(modelFacade.getPlayerPink());
                List<Token> blackTokens = modelFacade.getPlayerTokens(modelFacade.getPlayerBlack());
                gameView.updateTokenStacks(pinkTokens, blackTokens);
                gameView.addMessage("Action redone.");
                updateView();
            } catch (IllegalArgumentException e) {
                gameView.addMessage("No actions to redo: " + e.getMessage());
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
        isBotTurn = true;
        gameView.getUndoButton().setDisable(true);
        gameView.getRedoButton().setDisable(true);

        new Thread(() -> {
            try {
                Thread.sleep(500);

                Totem totem = botStrategy.chooseTotem();
                Position movePos = botStrategy.chooseTotemPosition(totem);
                modelFacade.moveTotem(totem, movePos);
                ++actionDo;

                Platform.runLater(() -> {
                    gameView.addMessage("Bot moved totem to position: " + movePos);
                    updateView();
                });

                Thread.sleep(500);

                Position tokenPos = botStrategy.chooseTokenPosition();
                modelFacade.insertToken(tokenPos);
                ++actionDo;

                Platform.runLater(() -> {
                    gameView.addMessage("Bot placed token at position: " + tokenPos);

                    // Mets à jour les piles visuelles après l'action du bot
                    List<Token> pinkTokens = modelFacade.getPlayerTokens(modelFacade.getPlayerPink());
                    List<Token> blackTokens = modelFacade.getPlayerTokens(modelFacade.getPlayerBlack());
                    gameView.updateTokenStacks(pinkTokens, blackTokens);


                    updateView();

                    if (modelFacade.checkWin(tokenPos)) {
                        showWinnerAlert("Bot");
                    } else {
                        modelFacade.switchPlayer();
                        updateView();
                        startTurn();
                    }
                gameView.getUndoButton().setDisable(false);
                    gameView.getRedoButton().setDisable(false);
                    isBotTurn = false;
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
            ++actionDo;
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
            modelFacade.insertToken(position); // Place le jeton
            ++actionDo;

            // Mets à jour les informations des jetons restants
            List<Token> pinkTokens = modelFacade.getPlayerTokens(modelFacade.getPlayerPink());
            List<Token> blackTokens = modelFacade.getPlayerTokens(modelFacade.getPlayerBlack());
            gameView.updateTokenStacks(pinkTokens, blackTokens);

            gameView.addMessage("Token placed at position: " + position);

            // Vérifie si le joueur a gagné
            if (modelFacade.checkWin(position)) {
                showWinnerAlert("Player " + modelFacade.getCurrentPlayer().getColor());
            } else {
                // Passe au joueur suivant immédiatement après le placement
                modelFacade.switchPlayer();
                updateView(); // Met à jour l'interface avec le joueur courant

                // Démarrer un nouveau tour pour l'autre joueur
                startTurn();
            }
        } else {
            gameView.showError("Invalid token placement. Please select a valid position.");
        }
    }



    private void updateView() {
        Player currentPlayer = modelFacade.getCurrentPlayer();
        Player pinkPlayer = modelFacade.getPlayerPink();
        Player blackPlayer = modelFacade.getPlayerBlack();

        List<Token> pinkTokens = modelFacade.getPlayerTokens(pinkPlayer);
        List<Token> blackTokens = modelFacade.getPlayerTokens(blackPlayer);

        // Met à jour l'état de la grille et les informations des joueurs
        gameView.updateBoard(modelFacade.getBoardState());
        gameView.updatePlayerInfo(
                currentPlayer.getColor(),
                pinkTokens.size(),
                blackTokens.size()
        );

        // Met à jour les piles de jetons visuelles
        gameView.updateTokenStacks(pinkTokens, blackTokens);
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
