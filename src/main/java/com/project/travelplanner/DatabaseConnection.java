package com.project.travelplanner;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static Connection connection;

    public static Connection getConnection() {
        if (connection != null) return connection;

        try {
            String url = "jdbc:mysql://localhost:3306/travel_planner";
            String user = "root";                 // cambia se necessario
            String password = "0000";  // metti la tua pass

            connection = DriverManager.getConnection(url, user, password);
            System.out.println("Connessione riuscita a MySQL!");

        } catch (SQLException e) {
            System.out.println("Errore di connessione al DB:");
            e.printStackTrace();
        }

        return connection;
    }
}
