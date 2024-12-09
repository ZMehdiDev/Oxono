package oxono_g62761.ui.view;

import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import oxono_g62761.model.entities.Color;
import oxono_g62761.model.entities.Pawn;
import oxono_g62761.model.entities.Totem;

public class GameView {

    private final BorderPane root;
    private final GridPane boardGrid;
    private final Label currentPlayerLabel;
    private final Label remainingTokensLabel;
    private final Button undoButton;
    private final Button redoButton;
    private final Button quitButton;

    public GameView(int boardSize) {
        this.root = new BorderPane();
        this.boardGrid = new GridPane();
        this.currentPlayerLabel = new Label();
        this.remainingTokensLabel = new Label();
        this.undoButton = new Button("Undo");
        this.redoButton = new Button("Redo");
        this.quitButton = new Button("Quit");

        initializeUI(boardSize);
    }

    private void initializeUI(int boardSize) {
        HBox topSection = new HBox(20, currentPlayerLabel, remainingTokensLabel);
        topSection.setAlignment(Pos.CENTER);

        boardGrid.setAlignment(Pos.CENTER);
        boardGrid.setGridLinesVisible(true);
        for (int row = 0; row < boardSize; row++) {
            for (int col = 0; col < boardSize; col++) {
                Label cell = new Label();
                cell.setPrefSize(50, 50);
                cell.setStyle("-fx-border-color: black; -fx-alignment: center;");
                boardGrid.add(cell, col, row);
            }
        }

        HBox bottomSection = new HBox(15, undoButton, redoButton, quitButton);
        bottomSection.setAlignment(Pos.CENTER);

        root.setTop(topSection);
        root.setCenter(boardGrid);
        root.setBottom(bottomSection);
    }

    public void updatePlayerInfo(Color playerColor, int remainingTokens) {
        currentPlayerLabel.setText("Current Player: " + playerColor);
        remainingTokensLabel.setText("Remaining Tokens: " + remainingTokens);
    }

    public void updateBoard(Pawn[][] boardState) {
        boardGrid.getChildren().clear();

        for (int row = 0; row < boardState.length; row++) {
            for (int col = 0; col < boardState[row].length; col++) {
                Label cell = new Label();
                cell.setPrefSize(50, 50);
                cell.setStyle("-fx-border-color: black; -fx-alignment: center;");

                Pawn pawn = boardState[row][col];
                if (pawn instanceof Totem totem) {
                    cell.setText(totem.getSymbol().toString());
                    cell.setStyle("-fx-background-color: #4399b6;");
                } else if (pawn != null) {
                    cell.setText(pawn.getSymbol().toString());
                }

                boardGrid.add(cell, col, row);
            }
        }
    }

    public void setOnCellClicked(CellClickListener listener) {
        for (int row = 0; row < boardGrid.getRowCount(); row++) {
            for (int col = 0; col < boardGrid.getColumnCount(); col++) {
                Label cell = (Label) boardGrid.getChildren().get(row * boardGrid.getColumnCount() + col);
                int finalRow = row;
                int finalCol = col;
                cell.setOnMouseClicked(event -> listener.onCellClicked(finalRow, finalCol, event));
            }
        }
    }

    public BorderPane getView() {
        return root;
    }

    public Button getUndoButton() {
        return undoButton;
    }

    public Button getRedoButton() {
        return redoButton;
    }

    public Button getQuitButton() {
        return quitButton;
    }

    public interface CellClickListener {
        void onCellClicked(int row, int col, MouseEvent event);
    }

    public void showMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
        alert.showAndWait();
    }

    public void showError(String errorMessage) {
        Alert alert = new Alert(Alert.AlertType.ERROR, errorMessage);
        alert.showAndWait();
    }
}
