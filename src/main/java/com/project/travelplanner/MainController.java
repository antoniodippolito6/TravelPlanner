package com.project.travelplanner;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.Cursor;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TabPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Duration; // Necessario per le animazioni

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit; // Necessario per il calcolo giorni
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class MainController {

    @FXML private StackPane rootPane;
    @FXML private TabPane mainTabPane;
    @FXML private VBox upcomingTripsContainer;
    @FXML private VBox pastTripsContainer;

    private final ItineraryService service = new ItineraryService();
    private final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    public void initialize() {
        loadTripCards();
    }

    public void loadTripCards() {
        upcomingTripsContainer.getChildren().clear();
        pastTripsContainer.getChildren().clear();

        List<Itinerary> allTrips = service.getAll();
        LocalDate today = LocalDate.now();

        // Filtra e ordina Upcoming (dal più vicino)
        List<Itinerary> upcomingTrips = allTrips.stream()
                .filter(trip -> !trip.getEndDate().isBefore(today))
                .sorted(Comparator.comparing(Itinerary::getStartDate))
                .collect(Collectors.toList());

        // Filtra e ordina Past (dal più recente)
        List<Itinerary> pastTrips = allTrips.stream()
                .filter(trip -> trip.getEndDate().isBefore(today))
                .sorted(Comparator.comparing(Itinerary::getStartDate).reversed())
                .collect(Collectors.toList());

        for (Itinerary trip : upcomingTrips) upcomingTripsContainer.getChildren().add(createTripCard(trip));
        for (Itinerary trip : pastTrips) pastTripsContainer.getChildren().add(createTripCard(trip));
    }

    /**
     * Crea la Card con:
     * 1. Immagine/Avatar
     * 2. Badge Conto alla Rovescia
     * 3. Animazioni (FadeIn e Hover)
     */
    private HBox createTripCard(Itinerary itinerary) {
        HBox card = new HBox(15);
        card.getStyleClass().add("travel-card-horizontal");
        card.setAlignment(Pos.CENTER_LEFT);

        // --- 1. SETUP ICONA/IMMAGINE (70x70) ---
        StackPane iconContainer = new StackPane();
        iconContainer.setPrefSize(70, 70);
        iconContainer.setMinSize(70, 70);
        iconContainer.setMaxSize(70, 70);

        Rectangle clip = new Rectangle(70, 70);
        clip.setArcWidth(20); clip.setArcHeight(20);
        iconContainer.setClip(clip);

        boolean imageLoaded = false;
        // Tenta di caricare l'immagine personalizzata
        if (itinerary.getImagePath() != null && !itinerary.getImagePath().isEmpty()) {
            try {
                Image img = new Image(itinerary.getImagePath());
                if (!img.isError()) {
                    ImageView imageView = new ImageView(img);
                    imageView.setFitWidth(70); imageView.setFitHeight(70);
                    imageView.setPreserveRatio(false);
                    iconContainer.getChildren().add(imageView);
                    imageLoaded = true;
                }
            } catch (Exception e) {}
        }
        // Fallback: Avatar con iniziale
        if (!imageLoaded) {
            int hash = itinerary.getTitle().hashCode();
            javafx.scene.paint.Color color = javafx.scene.paint.Color.hsb(Math.abs(hash) % 360, 0.6, 0.8);
            Rectangle background = new Rectangle(70, 70, color);
            String initial = itinerary.getTitle().length() > 0 ? itinerary.getTitle().substring(0, 1).toUpperCase() : "?";
            Label initialLabel = new Label(initial);
            initialLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 32px;");
            iconContainer.getChildren().addAll(background, initialLabel);
        }

        // --- 2. CONTENUTO TESTUALE (Centro) ---
        VBox centerContent = new VBox(5);
        HBox.setHgrow(centerContent, Priority.ALWAYS);
        centerContent.setAlignment(Pos.CENTER_LEFT);

        Label destinationLabel = new Label(itinerary.getTitle());
        destinationLabel.getStyleClass().add("card-destination");

        String dateStr = String.format("%s - %s",
                itinerary.getStartDate().format(DATE_FORMAT),
                itinerary.getEndDate().format(DATE_FORMAT));
        Label datesLabel = new Label(dateStr);
        datesLabel.getStyleClass().add("card-details");

        centerContent.getChildren().addAll(destinationLabel, datesLabel);

        // --- 3. BADGE CONTO ALLA ROVESCIA (Destra) ---
        long daysUntil = ChronoUnit.DAYS.between(LocalDate.now(), itinerary.getStartDate());
        Label countdownLabel = new Label();
        countdownLabel.getStyleClass().add("countdown-badge");

        // Logica colori badge
        if (itinerary.getEndDate().isBefore(LocalDate.now())) {
            countdownLabel.setText("Concluso");
            countdownLabel.getStyleClass().add("badge-past");
        } else if (daysUntil < 0) {
            // Viaggio iniziato ma non finito
            countdownLabel.setText("In corso!");
            countdownLabel.getStyleClass().add("badge-urgent");
        } else if (daysUntil == 0) {
            countdownLabel.setText("Oggi!");
            countdownLabel.getStyleClass().add("badge-urgent");
        } else if (daysUntil <= 7) {
            countdownLabel.setText("-" + daysUntil + " giorni");
            countdownLabel.getStyleClass().add("badge-urgent"); // Rosso
        } else if (daysUntil <= 30) {
            countdownLabel.setText("-" + daysUntil + " giorni");
            countdownLabel.getStyleClass().add("badge-soon"); // Arancio
        } else {
            countdownLabel.setText("-" + daysUntil + " giorni");
            countdownLabel.getStyleClass().add("badge-far"); // Verde
        }

        VBox rightContent = new VBox(countdownLabel);
        rightContent.setAlignment(Pos.TOP_RIGHT);

        // --- 4. ANIMAZIONI ---

        // A. Animazione entrata (Fade In)
        FadeTransition ft = new FadeTransition(Duration.millis(500), card);
        ft.setFromValue(0.0);
        ft.setToValue(1.0);
        ft.play();

        // B. Animazione Hover (Ingrandimento)
        ScaleTransition st = new ScaleTransition(Duration.millis(200), card);
        card.setOnMouseEntered(e -> {
            st.stop();
            st.setToX(1.03); // Zoom In
            st.setToY(1.03);
            st.play();
            // Effetto ombra più marcato
            card.setStyle("-fx-background-color: #81d4fa; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.4), 15, 0, 0, 5);");
        });
        card.setOnMouseExited(e -> {
            st.stop();
            st.setToX(1.0); // Zoom Out (normale)
            st.setToY(1.0);
            st.play();
            // Ripristina stile base (il CSS farà il resto)
            card.setStyle("");
        });

        // Interazione
        card.setOnMouseClicked(e -> openAddEditDialog(itinerary));
        card.setCursor(Cursor.HAND);

        card.getChildren().addAll(iconContainer, centerContent, rightContent);
        return card;
    }

    @FXML
    private void handleAddTrip() {
        openAddEditDialog(null);
    }

    private void openAddEditDialog(Itinerary itinerary) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("AddEditDialog.fxml"));
            VBox page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle((itinerary == null) ? "Aggiungi Viaggio" : "Modifica Viaggio");
            dialogStage.initModality(Modality.WINDOW_MODAL);

            // Gestione sicura della finestra padre
            Window owner = null;
            if (rootPane != null && rootPane.getScene() != null) owner = rootPane.getScene().getWindow();
            else if (mainTabPane.getScene() != null) owner = mainTabPane.getScene().getWindow();

            if (owner != null) dialogStage.initOwner(owner);

            Scene scene = new Scene(page);
            if (getClass().getResource("style.css") != null) {
                scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
            }
            dialogStage.setScene(scene);

            AddEditController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setItinerary(itinerary);

            dialogStage.showAndWait();

            if (controller.isSaved()) {
                Itinerary result = controller.getItinerary();
                if (itinerary == null) service.addItinerary(result);
                else service.update(result);
                loadTripCards();
            } else if (controller.isDeleted()) {
                if (itinerary != null && service.delete(itinerary.getId())) loadTripCards();
            }

        } catch (IOException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR, "Errore caricamento finestra: " + e.getMessage());
            alert.showAndWait();
        }
    }
}
