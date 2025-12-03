package com.project.travelplanner;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    private Connection conn = DatabaseConnection.getConnection();

    /**
     * Verifica le credenziali per il Login.
     * Confronta l'hash della password inserita con quello nel database.
     *
     * @param username L'username inserito
     * @param password La password in chiaro inserita
     * @return true se le credenziali sono corrette
     */
    public boolean authenticate(String username, String password) {
        String sql = "SELECT password FROM users WHERE username = ?";

        try (PreparedStatement st = conn.prepareStatement(sql)) {
            st.setString(1, username);

            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password");

                    // Calcola l'hash della password appena digitata
                    String inputHash = SecurityUtils.hashPassword(password);

                    // Confronta gli hash
                    return storedHash != null && storedHash.equals(inputHash);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Registra un nuovo utente nel database.
     * La password viene salvata criptata (hashata).
     *
     * @param username L'username scelto
     * @param password La password in chiaro
     * @return true se la registrazione ha successo
     */
    public boolean register(String username, String password) {
        String sql = "INSERT INTO users (username, password) VALUES (?, ?)";

        try (PreparedStatement st = conn.prepareStatement(sql)) {
            st.setString(1, username);

            // IMPORTANTE: Salviamo solo l'hash della password, mai in chiaro!
            String hashedPassword = SecurityUtils.hashPassword(password);
            st.setString(2, hashedPassword);

            return st.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Controlla se un username è già presente nel database.
     * Utile in fase di registrazione per evitare duplicati.
     *
     * @param username L'username da controllare
     * @return true se l'username è già preso
     */
    public boolean isUsernameTaken(String username) {
        String sql = "SELECT 1 FROM users WHERE username = ?";

        try (PreparedStatement st = conn.prepareStatement(sql)) {
            st.setString(1, username);

            try (ResultSet rs = st.executeQuery()) {
                // Se rs.next() è vero, significa che ha trovato una riga -> username esiste
                return rs.next();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            // In caso di errore DB, restituiamo true per prudenza (impediamo la registrazione)
            return true;
        }
    }
}