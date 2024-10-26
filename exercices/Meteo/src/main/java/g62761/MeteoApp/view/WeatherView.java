package g62761.MeteoApp.view;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;


public class WeatherView {
    private Label result;
    private Label resultMin;
    private Label resultMax;
    private ImageView resultImage;
    private VBox tempBox;



    public WeatherView() {

        BorderPane root = new BorderPane();

        result = new Label();
        result.setFont(new Font("Arial", 14));
        resultMin = new Label();
        resultMin.setFont(new Font("Arial", 14));
        resultMax = new Label();
        resultMax.setFont(new Font("Arial", 14));
        resultImage = new ImageView();
        resultImage.setFitWidth(400);
        resultImage.setFitHeight(400);
        resultImage.setPreserveRatio(true);
        tempBox = new VBox(10, resultImage, resultMin, resultMax, result);
        tempBox.setAlignment(Pos.CENTER);
        root.setCenter(tempBox);



    }

    public VBox getLayout() {
        return tempBox;
    }

    public void setName(String name) {
        result.setText(name);
    }

    public void setTempMin(double tempMin) {
        resultMin.setText("Temp Min : " + tempMin);
    }

    public void setTempMax(double tempMax) {
        resultMax.setText("Temp Max : " + tempMax);
    }

    public void setImage(int weatherCode) {
        // Update the image based on weatherCode
        // For example:
        switch (weatherCode) {
            case 0:
                resultImage.setImage(new javafx.scene.image.Image(getClass().getResourceAsStream("/soleil.png")));
                break;
            case 1:
            case 2:
            case 3:
            case 45:
                resultImage.setImage(new javafx.scene.image.Image(getClass().getResourceAsStream("/nuage.png")));
                break;
            case 48:
            case 51:
            case 53:
            case 55:
            case 61:
            case 63:
            case 65:
                resultImage.setImage(new javafx.scene.image.Image(getClass().getResourceAsStream("/pluie.png")));
                break;
            case 80:
            case 81:
            case 82:
                resultImage.setImage(new javafx.scene.image.Image(getClass().getResourceAsStream("/neige.png")));
                break;
            default:
                System.out.println("Indisponible");
                break;
        }
    }
}
