package MeteoApp;

import java.util.List;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.scene.text.Font;
import javafx.scene.control.TextField;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Objects;

public class Acceuil extends Application {

    private Label result;
    private Label resultMin;
    private Label resultMax;
    private ImageView resultImage;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        primaryStage.setTitle("Météo App");

        BorderPane root = new BorderPane();

        // Titre
        Text title = new Text("Bienvenue sur votre app Météo");
        title.setFont(new Font("Arial", 18));
        title.setUnderline(true);
        root.setTop(title);
        BorderPane.setAlignment(title, Pos.CENTER);

        // Résultat
        result = new Label();
        resultMin = new Label();
        resultMin.setFont(new Font("Arial", 14));
        resultMax = new Label();
        resultMax.setFont(new Font("Arial", 14));
        resultImage = new ImageView(new Image(getClass().getResourceAsStream("/552448.png")));
        resultImage.setFitWidth(400);
        resultImage.setFitHeight(400);
        resultImage.setPreserveRatio(true);
        VBox tempBox = new VBox(10, resultImage, resultMin, resultMax);
        tempBox.setAlignment(Pos.CENTER);
        root.setCenter(tempBox);

        // Recherche de la ville
        Label townEnter = new Label("Entrez une ville :");
        TextField textTown = new TextField();

        //Recherche de la date
        Label dateEnter = new Label("Entrez une date :");
        DatePicker datePicker = new DatePicker();

        Button button = new Button("Recherche");
        button.setOnAction(e -> actionButton(
                textTown.getText(),
                datePicker.getValue()));

        HBox searchBox = new HBox(10, townEnter, textTown, dateEnter, datePicker, button);
        searchBox.setAlignment(Pos.BOTTOM_LEFT);
        searchBox.setPadding(new Insets(10));

        HBox.setHgrow(textTown, Priority.ALWAYS);

        root.setBottom(searchBox);

        // Scène
        Scene scene = new Scene(root, 500, 200);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void actionButton(String text, LocalDate value) {
        System.out.println(text);
        System.out.println(value);

        JSONResponse jsonResponse = new JSONResponse();

        double[] coor = jsonResponse.getCoor(text);

        if (coor[0] != 0 && coor[1] != 0) {
            String apiUrl = "https://api.open-meteo.com/v1/forecast?latitude="
                    + coor[0] + "&longitude="
                    + coor[1] + "&current_weather=true&daily=weather_code" +
                    ",temperature_2m_max" +
                    ",temperature_2m_min&timezone=Europe%2FBerlin" +
                    "&start_date="
                    + value.toString() + "&end_date="
                    + value.toString();
            try {
                HttpClient client = HttpClient.newHttpClient();
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(apiUrl))
                        .GET().build();

                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() == 200){
                    ObjectMapper mapper = new ObjectMapper();
                    JsonNode rootNode = mapper.readTree(response.body());

                    JsonNode daily = rootNode.path("daily");
                    String str = daily.path("weather_code").toString();
                    str = str.replaceAll("[\\[\\]]", "");

                    int intTempCode = Integer.parseInt(str);

                    System.out.println("Le nombre est : " + intTempCode);
                    double tempMin = daily.path("temperature_2m_min").get(0).asDouble();
                    double tempMax = daily.path("temperature_2m_max").get(0).asDouble();
                    resultMin.setText("Température minimale : " + tempMin);
                    resultMax.setText("Température maximale : " + tempMax);

                    List<Integer> sunCodes = new ArrayList<>();
                    List<Integer> cloudyCodes = new ArrayList<>();
                    List<Integer> rainCodes = new ArrayList<>();
                    List<Integer> snowCodes = new ArrayList<>();

                    sunCodes.add(0); // Clair, ciel dégagé

                    cloudyCodes.add(1); // Partiellement nuageux
                    cloudyCodes.add(2); // Nuages dispersés
                    cloudyCodes.add(3); // Couvert
                    cloudyCodes.add(45); // Brouillard

                    rainCodes.add(48); // Bruine verglaçante
                    rainCodes.add(51); // Pluie légère
                    rainCodes.add(53); // Pluie modérée
                    rainCodes.add(55); // Pluie forte
                    rainCodes.add(61); // Averses de pluie légère
                    rainCodes.add(63); // Averses de pluie modérée
                    rainCodes.add(65); // Averses de pluie forte

                    snowCodes.add(80); // Averses de neige légère
                    snowCodes.add(81); // Averses de neige modérée
                    snowCodes.add(82); // Averses de neige forte

                    if (sunCodes.contains(intTempCode)){
                        System.out.println("Soleil");
                        resultImage.setImage(new Image(Objects.requireNonNull(getClass()
                                .getResourceAsStream("/sun2.png"))));
                    } else if (cloudyCodes.contains(intTempCode)) {
                        System.out.println("Nuageux");
                        resultImage.setImage(new Image(Objects.requireNonNull(getClass()
                                .getResourceAsStream("/nuage3.png"))));
                    } else if (rainCodes.contains(intTempCode)) {
                        System.out.println("Pluvieux");
                        resultImage.setImage(new Image(Objects.requireNonNull(getClass()
                                .getResourceAsStream("/169833.png"))));
                    } else if (snowCodes.contains(intTempCode)) {
                        System.out.println("Neigeux");
                        resultImage.setImage(new Image(Objects.requireNonNull(getClass()
                                .getResourceAsStream("/neige.png"))));
                    }else {
                        System.out.println("Indisponible");
                    }
                }else {
                    resultMin.setText("Erreur lors de la recherche");
                }
            }catch (Exception e){
                e.printStackTrace();
                result.setText("Erreur lors de la connexion avec l'API");
            }
        }
    }
}
