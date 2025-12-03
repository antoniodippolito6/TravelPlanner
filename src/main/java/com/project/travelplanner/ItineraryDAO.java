package com.project.travelplanner;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ItineraryDAO {

    // Ottiene la connessione al database
    private Connection conn = DatabaseConnection.getConnection();

    /**
     * CREATE: Aggiunge un nuovo viaggio al database.
     * Salva Titolo, Date, Immagine e L'UTENTE CHE LO HA CREATO.
     */
    public boolean create(Itinerary it) {
        // Query SQL aggiornata con image_path e user_username
        String sql = "INSERT INTO itineraries (title, start_date, end_date, image_path, user_username) VALUES (?, ?, ?, ?, ?)";

        // Recupera l'username dell'utente attualmente loggato dalla Sessione
        String currentUser = UserSession.getInstance().getUsername();

        try (PreparedStatement st = conn.prepareStatement(sql)) {
            st.setString(1, it.getTitle());
            st.setDate(2, Date.valueOf(it.getStartDate()));
            st.setDate(3, Date.valueOf(it.getEndDate()));
            st.setString(4, it.getImagePath()); // Salva il percorso dell'immagine
            st.setString(5, currentUser);       // Collega il viaggio all'utente corrente

            return st.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * READ: Legge TUTTI i viaggi, ma SOLO quelli dell'utente loggato.
     */
    public List<Itinerary> findAll() {
        // Query filtrata con WHERE user_username = ?
        String sql = "SELECT * FROM itineraries WHERE user_username = ?";
        List<Itinerary> list = new ArrayList<>();

        // Recupera l'utente corrente
        String currentUser = UserSession.getInstance().getUsername();

        try (PreparedStatement st = conn.prepareStatement(sql)) {
            st.setString(1, currentUser); // Imposta il filtro per l'utente

            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    // Recupera il percorso immagine (gestendo il possibile null)
                    String imagePath = rs.getString("image_path");

                    // Crea l'oggetto Itinerary usando il costruttore aggiornato (5 parametri)
                    Itinerary it = new Itinerary(
                            rs.getInt("id"),
                            rs.getString("title"),
                            rs.getDate("start_date").toLocalDate(),
                            rs.getDate("end_date").toLocalDate(),
                            imagePath
                    );
                    list.add(it);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    /**
     * UPDATE: Modifica un viaggio esistente.
     */
    public boolean update(Itinerary it) {
        // Aggiorna anche l'image_path
        String sql = "UPDATE itineraries SET title=?, start_date=?, end_date=?, image_path=? WHERE id=?";

        try (PreparedStatement st = conn.prepareStatement(sql)) {
            st.setString(1, it.getTitle());
            st.setDate(2, Date.valueOf(it.getStartDate()));
            st.setDate(3, Date.valueOf(it.getEndDate()));
            st.setString(4, it.getImagePath()); // Aggiorna percorso immagine
            st.setInt(5, it.getId());

            return st.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * DELETE: Elimina un viaggio in base all'ID.
     */
    public boolean delete(int id) {
        String sql = "DELETE FROM itineraries WHERE id=?";

        try (PreparedStatement st = conn.prepareStatement(sql)) {
            st.setInt(1, id);
            return st.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}