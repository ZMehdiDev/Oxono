package g62761.MeteoApp.view;

import javafx.scene.control.TextField;

import java.time.LocalDate;

public class InputView {

    private TextField text;
    private LocalDate date;

    public InputView(TextField text, LocalDate date) {
        this.text = text;
        this.date = date;
    }

    public String getText() {
        return text.toString();
    }

    public LocalDate getDate() {
        return date;
    }
}
