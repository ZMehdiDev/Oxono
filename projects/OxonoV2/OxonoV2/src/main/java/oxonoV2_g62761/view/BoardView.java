package oxonoV2_g62761.view;

import javafx.geometry.Pos;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import oxonoV2_g62761.controller.GameController;
import oxonoV2_g62761.model.core.Position;

import java.util.Objects;

/**
 * JavaFX grid that draws and updates the Oxono board.
 *
 * What it handles:
 * - Builds a square grid of clickable cells (StackPane with a styled Rectangle background).
 * - Renders tokens and totems in a cell via {@code updateCell(row, col, symbol, color, isTotem)}.
 * - Highlights valid target cells (green overlay) and clears them on demand.
 * - Lets the controller retrieve any cell node with {@code getCellAt(row, col)} to attach handlers.
 * Notes:
 * - Coordinates are 0-based (row, col).
 * - {@code updateCell} keeps the base background (index 0) and replaces content above it.
 * - Highlight rectangles are stacked on top; {@code clearHighlights()} removes them safely.
 */
public class BoardView extends GridPane {

    private final int boardSize;

    private static final int CELL_SIZE = 60; // en pixels

    public BoardView(int boardSize) {
        this.boardSize = boardSize;

        setHgap(2);
        setVgap(2);
        setAlignment(Pos.CENTER);

        drawEmptyBoard(); // dessine une grille vide
    }

    private void drawEmptyBoard() {
        for (int row = 0; row < boardSize; row++) {
            for (int col = 0; col < boardSize; col++) {
                StackPane cell = createCell(row, col);
                add(cell, col, row);
            }
        }
    }

    private StackPane createCell(int row, int col) {
        Rectangle rect = new Rectangle(CELL_SIZE, CELL_SIZE);
        rect.getStyleClass().add("board-rect");            // ✅ style feuille CSS

        StackPane cell = new StackPane(rect);              // rect = fond beige
        cell.getStyleClass().add("board-cell");
        cell.setUserData(new Position(row, col));
        return cell;
    }

    public StackPane getCellAt(int row, int col) {
        for (javafx.scene.Node node : getChildren()) {
            if (GridPane.getRowIndex(node) == row && GridPane.getColumnIndex(node) == col) {
                return (StackPane) node;
            }
        }
        return null;
    }


    public void updateCell(int row, int col, String symbol, String color, boolean isTotem) {
        StackPane cell = getCellAt(row, col);
        if (cell == null) return;

        cell.getChildren().setAll(cell.getChildren().get(0));   // conserve le fond seulement

        if (symbol == null) return;                             // case vide → on s'arrête

        javafx.scene.shape.Circle circle = new javafx.scene.shape.Circle(CELL_SIZE * 0.35);
        if (isTotem) {
            circle.getStyleClass().add("totem");
        } else {
            circle.getStyleClass().add("pink".equals(color) ? "token-pink" : "token-black");
        }
        circle.setStroke(Color.WHITE);
        circle.setStrokeWidth(2);

        javafx.scene.text.Text text = new javafx.scene.text.Text(symbol);
        text.setStyle("-fx-font-weight: bold; -fx-font-size: 20px;");
        text.setFill(Color.WHITE);

        cell.getChildren().addAll(circle, text);
    }
    public void highlightCells(java.util.List<Position> positions) {
        for (Position pos : positions) {
            StackPane cell = getCellAt(pos.x(), pos.y());
            if (cell != null) {
                Rectangle highlight = new Rectangle(CELL_SIZE, CELL_SIZE);
                highlight.getStyleClass().add("highlight-rect");   // ✅ style vert translucide
                cell.getChildren().add(highlight);
            }
        }
    }

    public void clearHighlights() {
        for (javafx.scene.Node node : getChildren()) {
            if (node instanceof StackPane cell) {
                cell.getChildren().removeIf(child ->
                        child.getStyleClass().contains("highlight-rect"));
            }
        }
    }

}
