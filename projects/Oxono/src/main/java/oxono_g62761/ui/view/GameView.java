package oxono_g62761.ui.view;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import oxono_g62761.model.entities.*;
import oxono_g62761.model.observer.Observable;
import oxono_g62761.model.observer.Observer;
import oxono_g62761.ui.controller.CellClickListener;

import java.util.List;

public class GameView implements Observer {

    private final BorderPane root;
    private final GridPane boardGrid;
    private final HBox buttonPanel;
    private final VBox tokenInfoPanel;
    private final VBox messagePanel;
    private final TextArea messageBox;
    private final Button undoButton;
    private final Button redoButton;
    private final Button quitButton;
    private CellClickListener listener;
    private final HBox playerPinkTokens;
    private final HBox playerBlackTokens;
    private final Label playerTokenLabel = new Label("None");
    private final Label colorPlayerTurn;
    private final Label titleLabel;

    public GameView(int boardSize) {
        root = new BorderPane();
        boardGrid = new GridPane();
        buttonPanel = new HBox(10);
        tokenInfoPanel = new VBox(15);
        messagePanel = new VBox(5);
        messageBox = new TextArea();
        undoButton = new Button("Undo");
        redoButton = new Button("Redo");
        quitButton = new Button("Quit");
        playerPinkTokens = new HBox(5);
        playerBlackTokens = new HBox(5);
        colorPlayerTurn = new Label("Current Player: None");
        titleLabel = new Label("OXONO");

        setupLayout(boardSize);
    }

    private void setupLayout(int boardSize) {
        double cellSize = 60;
        double spacing = 5;
        double totalBoardSize = (cellSize * boardSize) + (spacing * (boardSize - 1));

        // Titre "OXONO"
        titleLabel.setFont(new Font("Arial", 30));
        titleLabel.setStyle("-fx-text-fill: cyan; -fx-font-weight: bold;");
        titleLabel.setAlignment(Pos.CENTER);

        // Plateau
        StackPane boardWrapper = new StackPane();
        boardWrapper.setStyle("-fx-background-color: #8646d9; -fx-padding: 30px;");
        boardWrapper.setMinSize(totalBoardSize + 50, totalBoardSize + 50);
        boardWrapper.setMaxSize(totalBoardSize + 50, totalBoardSize + 50);
        boardWrapper.getChildren().add(boardGrid);

        // Configuration de la grille
        boardGrid.setGridLinesVisible(true);
        boardGrid.setHgap(spacing);
        boardGrid.setVgap(spacing);
        boardGrid.setAlignment(Pos.CENTER);

        Label pinkLabel = new Label("Player Pink Tokens:");
        Label blackLabel = new Label("Player Black Tokens:");
        pinkLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #FF69B4;");
        blackLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #000000;");

        tokenInfoPanel.getChildren().clear(); // Évite les doublons lors de rechargements
        tokenInfoPanel.getChildren().addAll(
                colorPlayerTurn,
                playerTokenLabel,
                pinkLabel,
                playerPinkTokens,
                blackLabel,
                playerBlackTokens
        );

        for (int row = 0; row < boardSize; row++) {
            for (int col = 0; col < boardSize; col++) {
                Label cell = new Label();
                cell.setMinSize(cellSize, cellSize);
                cell.setPrefSize(cellSize, cellSize);
                cell.setStyle("-fx-background-color: #E6E6FA; -fx-border-color: #FFFFFF; -fx-alignment: center;");
                boardGrid.add(cell, col, row);
            }
        }

        // Configuration des informations sur les jetons
        tokenInfoPanel.setAlignment(Pos.CENTER_LEFT);
        tokenInfoPanel.setStyle("-fx-padding: 10px; -fx-background-color: #EFEFEF;");
        colorPlayerTurn.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #333333;");

        // Boutons
        buttonPanel.getChildren().clear(); // Évite les doublons lors de rechargements
        buttonPanel.setAlignment(Pos.CENTER);
        buttonPanel.getChildren().addAll(undoButton, redoButton, quitButton);
        buttonPanel.setStyle("-fx-padding: 10px;");

        // Zone de messages carrée
        messageBox.setEditable(false);
        messageBox.setWrapText(true); // Active le retour à la ligne automatique
        messageBox.setPrefWidth(350); // Largeur = 300px
        messageBox.setPrefHeight(500); // Hauteur = 300px (carrée)
        messageBox.setStyle("-fx-font-size: 14px; -fx-text-fill: #444444; -fx-border-color: #CCCCCC;");
        messagePanel.getChildren().clear(); // Évite les doublons
        messagePanel.getChildren().add(messageBox);

        // Organisation globale
        VBox centerPanel = new VBox(10);
        centerPanel.setAlignment(Pos.CENTER);
        centerPanel.getChildren().addAll(titleLabel, boardWrapper, buttonPanel);

        root.setCenter(centerPanel);
        root.setRight(tokenInfoPanel);
        root.setLeft(messagePanel);
    }


    public void setOnCellClicked(CellClickListener listener) {
        this.listener = listener;
    }

    public void updateBoard(Pawn[][] boardState) {
        boardGrid.getChildren().clear();

        for (int row = 0; row < boardState.length; row++) {
            for (int col = 0; col < boardState[row].length; col++) {

                Label cell = new Label();
                cell.setMinSize(60, 60);
                cell.setStyle("-fx-border-color: #FFFFFF; -fx-alignment: center; -fx-font-size: 20px;");

                Pawn pawn = boardState[row][col];
                if (pawn != null) {
                    if (pawn instanceof Totem) {
                        cell.setText(pawn.getSymbol().toString());
                        cell.setStyle("-fx-background-color: cyan; -fx-border-color: #FFFFFF; -fx-alignment: center; -fx-font-size: 20px;");
                    } else if (pawn instanceof Token token) {
                        if (token.getColor() == Color.PINK) {
                            cell.setText(token.getSymbol().toString());
                            cell.setStyle("-fx-background-color: #FF69B4; -fx-border-color: #FFFFFF; -fx-alignment: center; -fx-font-size: 20px;");
                        } else if (token.getColor() == Color.BLACK) {
                            cell.setText(token.getSymbol().toString());
                            cell.setStyle("-fx-background-color: #000000; -fx-text-fill: #FFFFFF; -fx-border-color: #FFFFFF; -fx-alignment: center; -fx-font-size: 20px;");
                        }
                    }
                } else {
                    cell.setText("");
                    cell.setStyle("-fx-background-color: #8646d9; -fx-border-color: #FFFFFF; -fx-alignment: center;");
                }

                int finalRow = row;
                int finalCol = col;
                cell.setOnMouseClicked(event -> {
                    if (listener != null) {
                        listener.onClick(finalRow, finalCol, event);
                    }
                });

                boardGrid.add(cell, col, row);
            }
        }
    }

    public void updatePlayerInfo(Color currentPlayerColor, int xTokens, int oTokens) {
        colorPlayerTurn.setText("Current Player: "+ "\n" + currentPlayerColor.toString());
    }

    public void addMessage(String message) {
        messageBox.appendText(message + "\n");
    }

    public void showError(String error) {
        messageBox.appendText("[Error]: " + error + "\n");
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

    public BorderPane getView() {
        return root;
    }

    /**
     * Retrieves the cell (Label) at a specific position in the grid.
     *
     * @param position The position in the grid.
     * @return The Label representing the cell, or null if not found.
     */
    public Label getCellAt(Position position) {
        for (Node node : boardGrid.getChildren()) {
            if (GridPane.getRowIndex(node) == position.x() && GridPane.getColumnIndex(node) == position.y()) {
                return (Label) node; // Cast the Node to Label
            }
        }
        return null; // Return null if the position does not exist
    }

    public void highlightCell(Position position) {
        Label cell = getCellAt(position); // Récupère le Label correspondant à la position
        if (cell != null) {
            cell.setStyle("-fx-background-color: #90EE90;"); // Exemple : vert clair
        }
    }


    @Override
    public void update(Object data) {
        if (data instanceof Pawn[][]) {
            System.out.println("GameView: The game state has been updated.");
        } else {
            addMessage("Unsupported update data type.");
        }
    }

    public void updateTokenStacks(List<Token> pinkTokens, List<Token> blackTokens) {
        playerPinkTokens.getChildren().clear();
        playerBlackTokens.getChildren().clear();

        Label pinkInfo = new Label("X: " + countTokensBySymbol(pinkTokens, Symbol.X) +
                " | O: " + countTokensBySymbol(pinkTokens, Symbol.O));
        Label blackInfo = new Label("X: " + countTokensBySymbol(blackTokens, Symbol.X) +
                " | O: " + countTokensBySymbol(blackTokens, Symbol.O));
        pinkInfo.setStyle("-fx-text-fill: #FF69B4;");
        blackInfo.setStyle("-fx-text-fill: #000000;");

        playerPinkTokens.getChildren().add(pinkInfo);
        playerBlackTokens.getChildren().add(blackInfo);
    }


    // Méthode utilitaire pour compter les jetons par symbole
    private long countTokensBySymbol(List<Token> tokens, Symbol symbol) {
        return tokens.stream().filter(t -> t.getSymbol() == symbol).count();
    }



}
