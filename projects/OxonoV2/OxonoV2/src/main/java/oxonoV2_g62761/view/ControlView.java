package oxonoV2_g62761.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;

public class ControlView extends HBox {

    public final Button undoButton = new Button("↩️ Undo");
    public final Button redoButton = new Button("↪️ Redo");
    public final Button abandonButton = new Button("❌ Abandonner");
    public final Button menuButton = new Button("🏠 Menu");


    public ControlView() {
        setSpacing(20);
        setPadding(new Insets(10));
        setAlignment(Pos.CENTER);

        getChildren().addAll(undoButton, redoButton, abandonButton, menuButton);
        undoButton.getStyleClass().add("primary-btn");
        redoButton.getStyleClass().add("primary-btn");
        abandonButton.getStyleClass().add("danger-btn");
        menuButton.getStyleClass().add("primary-btn");


    }
}
