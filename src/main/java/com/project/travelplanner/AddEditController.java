package com.project.travelplanner;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;

public class AddEditController {

    @FXML private TextField titleField;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private Button btnDelete;
    @FXML private ImageView previewImage;

    private Stage dialogStage;
    private Itinerary itinerary;
    private boolean isSaved = false;
    private boolean isDeleted = false;
    private String selectedImagePath = null; // Memorizza il percorso scelto

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setItinerary(Itinerary itinerary) {
        this.itinerary = itinerary;

        if (itinerary != null) {
            // Modalità Modifica
            titleField.setText(itinerary.getTitle());
            startDatePicker.setValue(itinerary.getStartDate());
            endDatePicker.setValue(itinerary.getEndDate());

            // Carica l'immagine esistente se c'è
            if (itinerary.getImagePath() != null && !itinerary.getImagePath().isEmpty()) {
                selectedImagePath = itinerary.getImagePath();
                try {
                    previewImage.setImage(new Image(selectedImagePath));
                } catch (Exception e) {
                    System.out.println("Impossibile caricare l'immagine: " + selectedImagePath);
                }
            }

            btnDelete.setVisible(true);
            btnDelete.setManaged(true);
        }
    }

    public boolean isSaved() { return isSaved; }
    public boolean isDeleted() { return isDeleted; }
    public Itinerary getItinerary() { return itinerary; }

    @FXML
    private void handleChooseImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Scegli Immagine Città");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Immagini", "*.png", "*.jpg", "*.jpeg")
        );

        File file = fileChooser.showOpenDialog(dialogStage);
        if (file != null) {
            // Convertiamo il file in URL stringa
            selectedImagePath = file.toURI().toString();
            previewImage.setImage(new Image(selectedImagePath));
        }
    }

    @FXML
    private void handleSave() {
        if (isInputValid()) {
            if (itinerary == null) {
                // Nuovo: passo anche selectedImagePath
                itinerary = new Itinerary(0, titleField.getText(), startDatePicker.getValue(), endDatePicker.getValue(), selectedImagePath);
            } else {
                // Modifica
                itinerary.setTitle(titleField.getText());
                itinerary.setStartDate(startDatePicker.getValue());
                itinerary.setEndDate(endDatePicker.getValue());
                itinerary.setImagePath(selectedImagePath);
            }
            isSaved = true;
            dialogStage.close();
        }
    }

    @FXML private void handleDelete() {
        isDeleted = true;
        dialogStage.close();
    }

    @FXML private void handleCancel() {
        dialogStage.close();
    }

    private boolean isInputValid() {
        String errorMessage = "";
        if (titleField.getText() == null || titleField.getText().trim().isEmpty()) errorMessage += "Titolo mancante!\n";
        if (startDatePicker.getValue() == null) errorMessage += "Data inizio mancante!\n";
        if (endDatePicker.getValue() == null) errorMessage += "Data fine mancante!\n";

        if (errorMessage.isEmpty()) return true;

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(dialogStage);
        alert.setTitle("Campi non validi");
        alert.setContentText(errorMessage);
        alert.showAndWait();
        return false;
    }
}