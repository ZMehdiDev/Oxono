package g62761.MeteoApp.view;

import g62761.MeteoApp.controller.Controller;
import g62761.MeteoApp.model.WeatherObject;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainView {
    private InputView inputView;
    private WeatherView weatherView;
    private Controller controller;
    private Label nameLabel;
    private Label tempMinLabel;
    private Label tempMaxLabel;
    private ImageView weatherImageView;

    // Constructor
    public MainView(Stage stage) {

        // Initialisation des composants de l'interface utilisateur
        this.weatherView = new WeatherView("Lieu par défaut", 0.0, 0.0, 0);
        nameLabel = new Label("Nom : " + weatherView.getName());
        System.out.println(nameLabel);
        tempMinLabel = new Label("Temp Min : " + weatherView.getTempMin());
        tempMaxLabel = new Label("Temp Max : " + weatherView.getTempMax());
        weatherImageView = new ImageView();

        VBox root = new VBox(10);
        root.getChildren().addAll(nameLabel, tempMinLabel, tempMaxLabel, weatherImageView);

        stage.setScene(new Scene(root, 400, 300));
        stage.show();
    }

    public void setController(Controller controller) {
        this.controller = controller;
    }

    public void update(WeatherObject values) {
        weatherView.setName(values.locality());
        weatherView.setTempMin(values.tempMin());
        weatherView.setTempMax(values.tempMax());
        weatherView.setImage(values.weatherCode());

        // Mise à jour des labels et de l'image
        nameLabel.setText("Nom : " + values.locality());
        tempMinLabel.setText("Temp Min : " + values.tempMin());
        tempMaxLabel.setText("Temp Max : " + values.tempMax());
        // Mise à jour de l'image en fonction du code météo
        switch (values.weatherCode()) {
            case 0:
                weatherImageView.setImage(new javafx.scene.image.Image(getClass().getResourceAsStream("/soleil.png")));
                break;
            case 1:
            case 2:
            case 3:
            case 45:
                weatherImageView.setImage(new javafx.scene.image.Image(getClass().getResourceAsStream("/nuage.png")));
                break;
            case 48:
            case 51:
            case 53:
            case 55:
            case 61:
            case 63:
            case 65:
                weatherImageView.setImage(new javafx.scene.image.Image(getClass().getResourceAsStream("/pluie.png")));
                break;
            case 80:
            case 81:
            case 82:
                weatherImageView.setImage(new javafx.scene.image.Image(getClass().getResourceAsStream("/neige.png")));
                break;
            default:
                System.out.println("Indisponible");
                break;
        }
    }
}
