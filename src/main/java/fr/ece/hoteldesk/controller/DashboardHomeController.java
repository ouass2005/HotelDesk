package fr.ece.hoteldesk.controller;

import fr.ece.hoteldesk.database.DatabaseConnexion;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;

import java.net.URL;
import java.sql.Connection;
import java.sql.ResultSet;
import java.util.ResourceBundle;

public class DashboardHomeController implements Initializable {

    @FXML private Label nbClients;
    @FXML private Label nbChambres;
    @FXML private Label nbReservations;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        loadStats();
    }

    private void loadStats() {
        try (Connection conn = DatabaseConnexion.getConnection()) {

            ResultSet r1 = conn.prepareStatement("SELECT COUNT(*) FROM client").executeQuery();
            if (r1.next()) nbClients.setText(String.valueOf(r1.getInt(1)));

            ResultSet r2 = conn.prepareStatement("SELECT COUNT(*) FROM chambre").executeQuery();
            if (r2.next()) nbChambres.setText(String.valueOf(r2.getInt(1)));

            ResultSet r3 = conn.prepareStatement("SELECT COUNT(*) FROM reservation").executeQuery();
            if (r3.next()) nbReservations.setText(String.valueOf(r3.getInt(1)));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}