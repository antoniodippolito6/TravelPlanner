package com.project.travelplanner;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private UserDAO userDAO = new UserDAO();

    /**
     * Gestisce il click sul pulsante ACCEDI.
     */
    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        // 1. Validazione input
        if (username.isEmpty() || password.isEmpty()) {
            showError("Inserisci tutti i campi.");
            return;
        }

        // 2. Autenticazione tramite DAO
        if (userDAO.authenticate(username, password)) {
            // 3. LOGIN RIUSCITO: Impostiamo la sessione!
            UserSession.setInstance(username);

            // 4. Apre la Dashboard
            openDashboard();
        } else {
            showError("Credenziali non valide.");
        }
    }

    /**
     * Gestisce il click sul link/pulsante "Non hai un account? Registrati".
     * E' QUESTO IL METODO CHE TI MANCAVA.
     */
    @FXML
    private void goToRegister() {
        try {
            // Carica la vista di registrazione
            FXMLLoader loader = new FXMLLoader(getClass().getResource("RegisterView.fxml"));

            Scene scene = new Scene(loader.load(), 400, 500);

            // Applica il CSS per mantenere lo stile coerente
            if (getClass().getResource("style.css") != null) {
                scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
            }

            // Cambia la scena attuale
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(scene);

        } catch (IOException e) {
            e.printStackTrace();
            showError("Impossibile aprire la registrazione.");
        }
    }

    /**
     * Metodo helper per aprire la Dashboard principale dopo il login.
     */
    private void openDashboard() {
        try {
            // Carica la schermata principale
            // Assicurati che "main-view.fxml" sia il nome corretto del tuo file principale
            FXMLLoader loader = new FXMLLoader(getClass().getResource("main-view.fxml"));

            Scene scene = new Scene(loader.load(), 800, 600);

            if (getClass().getResource("style.css") != null) {
                scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
            }

            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(scene);
            stage.centerOnScreen(); // Centra la finestra nello schermo

        } catch (IOException e) {
            e.printStackTrace();
            showError("Errore caricamento Dashboard: " + e.getMessage());
        }
    }

    /**
     * Mostra un messaggio di errore rosso.
     */
    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }
}