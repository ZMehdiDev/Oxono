package oxono_g62761.ui.view;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;

public class RulesView {

    private final VBox root;
    private final RadioButton size4x4;
    private final RadioButton size6x6;
    private final RadioButton size8x8;
    private final Button startGameButton;

    public RulesView() {
        root = new VBox();
        size4x4 = new RadioButton("4x4");
        size6x6 = new RadioButton("6x6");
        size8x8 = new RadioButton("8x8");
        startGameButton = new Button("Start Game");

        setupLayout();
    }

    private void setupLayout() {
        // Toggle group for the radio buttons
        ToggleGroup group = new ToggleGroup();
        size4x4.setToggleGroup(group);
        size6x6.setToggleGroup(group);
        size8x8.setToggleGroup(group);
        size6x6.setSelected(true); // Default selection

        // Style for the radio buttons and the start button
        size4x4.setStyle("-fx-font-size: 18px;");
        size6x6.setStyle("-fx-font-size: 18px;");
        size8x8.setStyle("-fx-font-size: 18px;");
        startGameButton.setStyle("-fx-font-size: 20px; -fx-padding: 10px 20px;");

        // Rules label
        Label rulesLabel = new Label("Welcome to Oxono!\nChoose your board size below:");
        rulesLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        rulesLabel.setWrapText(true);
        rulesLabel.setAlignment(Pos.CENTER);

        // Root layout setup
        root.setSpacing(20);
        root.setAlignment(Pos.CENTER);
        root.getChildren().addAll(
                rulesLabel,
                size4x4,
                size6x6,
                size8x8,
                startGameButton
        );

        root.setStyle("-fx-padding: 50px;");
    }

    public int getSelectedBoardSize() {
        if (size4x4.isSelected()) {
            return 4;
        } else if (size6x6.isSelected()) {
            return 6;
        } else if (size8x8.isSelected()) {
            return 8;
        }
        return 6; // Default fallback
    }

    public Button getStartGameButton() {
        return startGameButton;
    }

    public VBox getView() {
        return root;
    }
}
