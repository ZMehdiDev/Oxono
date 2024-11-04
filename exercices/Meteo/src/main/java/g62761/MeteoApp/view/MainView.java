package g62761.MeteoApp.view;

import g62761.MeteoApp.controller.Controller;
import g62761.MeteoApp.model.Observer;
import g62761.MeteoApp.model.WeatherObject;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.time.LocalDate;

public class MainView implements Observer {
    private InputView inputView;
    private WeatherView weatherView;
    private Controller controller;

    public MainView(Stage stage) {
        inputView = new InputView();
        weatherView = new WeatherView();

        // Création de la disposition principale
        BorderPane root = new BorderPane();
        root.setTop(weatherView.getLayout());
        root.setCenter(inputView.getLayout());

        Scene scene = new Scene(root, 600, 400);
        stage.setScene(scene);
        stage.show();

        // Détection de la touche "Entrée" dans le champ de texte
        inputView.getLocality().setOnKeyPressed((KeyEvent event) -> {
            if (event.getCode() == KeyCode.ENTER) {
                enterSearch();
            }
        });

        // Détection de la touche "Entrée" dans le `DatePicker`
        inputView.getDatePicker().setOnKeyPressed((KeyEvent event) -> {
            if (event.getCode() == KeyCode.ENTER) {
                enterSearch();
            }
        });
    }

    private void enterSearch() {
        String locality = inputView.getLocality().getText();
        LocalDate date = inputView.getDate();

        if (controller != null && locality != null && !locality.isEmpty() && date != null) {
            controller.actionFetch(locality, date);
        }
    }

    public void setController(Controller controller) {
        this.controller = controller;
    }

    public void update(WeatherObject weatherObject) {
        weatherView.setName(weatherObject.locality());
        weatherView.setTempMin(weatherObject.tempMin());
        weatherView.setTempMax(weatherObject.tempMax());
        weatherView.setImage(weatherObject.weatherCode());
    }
}
