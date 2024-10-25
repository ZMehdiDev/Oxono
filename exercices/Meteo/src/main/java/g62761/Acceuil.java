package g62761;

import g62761.MeteoApp.controller.Controller;
import g62761.MeteoApp.model.Model;
import g62761.MeteoApp.model.WeatherAPI;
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

import java.time.LocalDate;

public class Acceuil extends Application {
    private Controller controller;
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
        resultMin = new Label();
        resultMin.setFont(new Font("Arial", 14));
        resultMax = new Label();
        resultMax.setFont(new Font("Arial", 14));
        resultImage = new ImageView();
        resultImage.setPreserveRatio(true);
        VBox tempBox = new VBox(10, resultImage, resultMin, resultMax);
        tempBox.setAlignment(Pos.CENTER);
        root.setCenter(tempBox);

        // Recherche de la ville
        Label townEnter = new Label("Entrez une ville :");
        TextField locality = new TextField();

        // Recherche de la date
        Label dateEnter = new Label("Entrez une date :");
        DatePicker date = new DatePicker();
        Button button = new Button("Recherche");
        button.setOnAction(e -> controller.actionFetch(locality.getText(), date.getValue()));

        HBox searchBox = new HBox(10, townEnter, locality, dateEnter, date, button);
        searchBox.setAlignment(Pos.BOTTOM_LEFT);
        searchBox.setPadding(new Insets(10));
        HBox.setHgrow(locality, Priority.ALWAYS);
        root.setBottom(searchBox);

        // Scène
        Scene scene = new Scene(root, 500, 200);
        primaryStage.setScene(scene);
    }
}