package oxonoV2_g62761.view;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import oxonoV2_g62761.controller.MenuController;

public class MenuView extends VBox {

    public final ComboBox<Integer> sizeBox     = new ComboBox<>();
    public final ComboBox<String>  modeBox     = new ComboBox<>();
    public final ComboBox<String>  iaLevelBox  = new ComboBox<>();
    public final Button            startButton = new Button("Commencer la partie");

    public MenuView() {

        /* -------- style global -------- */
        getStyleClass().addAll("card", "menu-root");   // fond blanc + centrage / spacing
        setPadding(new Insets(25));

        /* -------- Choix taille -------- */
        sizeBox.getItems().addAll(4,5,6,7,8);
        sizeBox.setValue(6);

        /* -------- Mode -------- */
        modeBox.getItems().addAll("1v1","1vIA");
        modeBox.setValue("1v1");

        /* -------- IA level -------- */
        iaLevelBox.getItems().addAll("Random","Level 1");
        iaLevelBox.setValue("Random");
        iaLevelBox.setDisable(true);

        modeBox.setOnAction(e ->
                iaLevelBox.setDisable(!"1vIA".equals(modeBox.getValue()))
        );

        /* -------- Bouton start -------- */
        startButton.getStyleClass().add("start-btn");

        /* -------- Ajout éléments -------- */
        getChildren().addAll(
                label("Taille du plateau :"), sizeBox,
                label("Mode de jeu :"),       modeBox,
                label("Niveau de l'IA :"),    iaLevelBox,
                startButton
        );

        /* -------- Branche le contrôleur -------- */
        new MenuController(this);
    }

    /* utilitaire pour des labels cohérents */
    private Label label(String txt){
        Label l = new Label(txt);
        l.getStyleClass().add("menu-label");
        return l;
    }
}
