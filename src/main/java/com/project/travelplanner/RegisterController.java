package com.project.travelplanner;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class RegisterController {

    @FXML private TextField regUsernameField;
    @FXML private PasswordField regPasswordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label regErrorLabel;

    private UserDAO userDAO = new UserDAO();

    /**
     * Eseguito quando l'utente preme "REGISTRATI".
     */
    @FXML
    private void handleRegister() {
        String username = regUsernameField.getText().trim();
        String password = regPasswordField.getText();
        String confirm = confirmPasswordField.getText();

        // 1. Controlla che i campi non siano vuoti
        if (username.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            showError("Per favore, compila tutti i campi.");
            return;
        }

        // 2. Controlla che le due password coincidano
        if (!password.equals(confirm)) {
            showError("Le password non coincidono.");
            return;
        }

        // 3. Controlla nel DB se l'username è già occupato
        if (userDAO.isUsernameTaken(username)) {
            showError("Questo username è già in uso.");
            return;
        }

        // 4. Prova a registrare l'utente
        if (userDAO.register(username, password)) {
            // --- MODIFICA: ACCESSO DIRETTO ---

            // A. Impostiamo la sessione (Login automatico)
            UserSession.setInstance(username);

            // B. Entriamo direttamente nella Home (Dashboard)
            openDashboard();

        } else {
            showError("Errore tecnico durante la registrazione.");
        }
    }

    /**
     * Eseguito quando l'utente preme "Indietro".
     */
    @FXML
    private void handleBack() {
        goBackToLogin();
    }

    /**
     * Metodo per caricare la Dashboard (Home).
     */
    private void openDashboard() {
        try {
            // Carica la schermata principale
            FXMLLoader loader = new FXMLLoader(getClass().getResource("main-view.fxml"));
            Scene scene = new Scene(loader.load(), 800, 600);

            // Ricarica il CSS
            if (getClass().getResource("style.css") != null) {
                scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
            }

            // Cambia la scena
            Stage stage = (Stage) regUsernameField.getScene().getWindow();
            stage.setScene(scene);
            stage.centerOnScreen(); // Centra la finestra

        } catch (IOException e) {
            e.printStackTrace();
            showError("Impossibile caricare la Home Page.");
        }
    }

    /**
     * Metodo per tornare al Login (usato solo se preme Indietro).
     */
    private void goBackToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("LoginView.fxml"));
            Scene scene = new Scene(loader.load(), 400, 500);

            if (getClass().getResource("style.css") != null) {
                scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
            }

            Stage stage = (Stage) regUsernameField.getScene().getWindow();
            stage.setScene(scene);

        } catch (IOException e) {
            e.printStackTrace();
            showError("Impossibile tornare al menu principale.");
        }
    }

    private void showError(String msg) {
        regErrorLabel.setText(msg);
        regErrorLabel.setVisible(true);
    }
}