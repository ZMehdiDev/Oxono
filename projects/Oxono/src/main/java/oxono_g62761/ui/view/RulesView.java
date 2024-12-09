package oxono_g62761.ui.view;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

public class RulesView {

    private final BorderPane root;
    private final Label titleLabel;
    private final Label rulesLabel;
    private final Slider boardSizeSlider;
    private final Button startGameButton;

    private Runnable onStartGame; // Callback pour signaler le démarrage du jeu

    public RulesView() {
        this.root = new BorderPane();
        this.titleLabel = new Label("Welcome to Oxono!");
        this.rulesLabel = new Label("Rules:\n1. Move your totem.\n2. Place your tokens strategically.\n3. Win by forming a line.");
        this.boardSizeSlider = new Slider(3, 10, 5);
        this.startGameButton = new Button("Start Game");

        initializeUI();
        attachEvents();
    }

    private void initializeUI() {
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        rulesLabel.setStyle("-fx-font-size: 14px;");
        boardSizeSlider.setShowTickMarks(true);
        boardSizeSlider.setShowTickLabels(true);
        boardSizeSlider.setMajorTickUnit(1);
        boardSizeSlider.setSnapToTicks(true);

        VBox centerBox = new VBox(20, rulesLabel, boardSizeSlider, startGameButton);
        centerBox.setAlignment(Pos.CENTER);

        root.setTop(titleLabel);
        BorderPane.setAlignment(titleLabel, Pos.CENTER);
        root.setCenter(centerBox);
    }

    private void attachEvents() {
        startGameButton.setOnAction(event -> {
            if (onStartGame != null) {
                onStartGame.run();
            }
        });
    }

    public BorderPane getView() {
        return root;
    }

    public BorderPane getRoot() {
        return root;
    }

    public Label getTitleLabel() {
        return titleLabel;
    }

    public Label getRulesLabel() {
        return rulesLabel;
    }

    public Slider getBoardSizeSlider() {
        return boardSizeSlider;
    }

    public Button getStartGameButton() {
        return startGameButton;
    }

    public Runnable getOnStartGame() {
        return onStartGame;
    }

    public int getSelectedBoardSize() {
        return (int) boardSizeSlider.getValue();
    }

    public void setOnStartGame(Runnable onStartGame) {
        this.onStartGame = onStartGame;
    }

    public void showError(String message) {
        System.out.println("Error: " + message);
    }
}
