package com.project.travelplanner;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane; // O VBox, dipende dalla root del tuo FXML
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        // Assicurati che il nome del file FXML qui sotto sia corretto!
        // Se il tuo file si chiama "main-view.fxml", lascia così.
        // Se si chiama "TravelPlanner.fxml", cambialo.
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("LoginView.fxml"));

        // Carica la scena
        Scene scene = new Scene(fxmlLoader.load(), 400, 500);

        // Carica il CSS (opzionale, ma consigliato se non lo prende dal FXML)
        if (Main.class.getResource("style.css") != null) {
            scene.getStylesheets().add(Main.class.getResource("style.css").toExternalForm());
        }

        stage.setTitle("Travel Planner");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}