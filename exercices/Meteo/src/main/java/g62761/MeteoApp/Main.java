package g62761.MeteoApp;

import g62761.MeteoApp.controller.Controller;
import g62761.MeteoApp.model.Model;
import g62761.MeteoApp.view.MainView;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class Main extends Application {
    private Model model;
    private Controller controller;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        MainView mainView = new MainView(stage);
        model = new Model();
        controller = new Controller(model, mainView);
        mainView.setController(controller);

        stage.setTitle("MétéoApp");
        BorderPane root = new BorderPane();

        // Titre
        Text title = new Text("Votre application météo");
        title.setFont(new Font("Arial", 18));
        title.setUnderline(true);
        root.setTop(title);
        BorderPane.setAlignment(title, Pos.CENTER);

        // Recherche de la localité et de la date
        Label localityEnter = new Label("Entrez votre localité");
        TextField locality = new TextField();
        Label dateEnter = new Label("Entrez une date");
        DatePicker date = new DatePicker();
        Button button = new Button("Recherche");
        button.setOnAction(e -> controller.actionFetch(locality.getText(), date.getValue()));

        HBox searchBox = new HBox(10, localityEnter, locality, dateEnter, date, button);
        searchBox.setAlignment(Pos.BOTTOM_LEFT);
        searchBox.setPadding(new Insets(10));
        HBox.setHgrow(locality, Priority.ALWAYS);
        root.setBottom(searchBox);

        Scene scene = new Scene(root, 500, 500);
        stage.setScene(scene);
        stage.show();
    }
}
