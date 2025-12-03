package com.project.travelplanner;

import java.time.LocalDate;

public class Itinerary {
    private int id;
    private String title;
    private LocalDate startDate;
    private LocalDate endDate;
    private String imagePath; // 📸 Nuovo campo per l'immagine

    // Costruttore aggiornato
    public Itinerary(int id, String title, LocalDate startDate, LocalDate endDate, String imagePath) {
        this.id = id;
        this.title = title;
        this.startDate = startDate;
        this.endDate = endDate;
        this.imagePath = imagePath;
    }

    // Getter e Setter
    public int getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
}