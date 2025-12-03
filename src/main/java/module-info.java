module com.example.travelplanner {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens com.project.travelplanner to javafx.fxml;
    exports com.project.travelplanner;
}