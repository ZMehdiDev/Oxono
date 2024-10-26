package g62761.MeteoApp.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

import java.time.LocalDate;

public class InputView {
    private HBox searchBox;
    private TextField textTown;
    private DatePicker datePicker;

    public InputView() {

        //Barre de recherche
        Label townEnter = new Label("Entrez une ville :");
        textTown = new TextField();
        Label dateEnter = new Label("Entrez une date :");
        datePicker = new DatePicker();

        searchBox = new HBox(10, townEnter, textTown, dateEnter, datePicker);
        searchBox.setAlignment(Pos.BOTTOM_LEFT);
        searchBox.setPadding(new Insets(10));
        searchBox.setPrefWidth(400); // Largeur préférée pour la barre de recherche

    }

    public HBox getLayout() {
        return searchBox;
    }

    public TextField getLocality() {
        return textTown;
    }

    public LocalDate getDate() {
        return datePicker.getValue();
    }

    public DatePicker getDatePicker() {
        return datePicker;
    }
}
