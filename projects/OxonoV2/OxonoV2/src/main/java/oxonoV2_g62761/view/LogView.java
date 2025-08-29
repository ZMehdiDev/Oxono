package oxonoV2_g62761.view;

import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;

public class LogView extends TextArea {

    public LogView() {
        setEditable(false);
        setWrapText(true);

        /* hauteur plus grande + style carte */
        getStyleClass().addAll("card", "log-area");
        VBox.setVgrow(this, javafx.scene.layout.Priority.ALWAYS); // prend l’espace libre
    }

    /* ajoute une ligne au journal */
    public void addLine(String text) {
        appendText("• " + text + "\n");
    }

    public void clearLog() { clear(); }
}
