package fr.ece.hoteldesk.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import fr.ece.hoteldesk.util.Session;
import fr.ece.hoteldesk.database.DatabaseConnexion;
import javafx.scene.control.Label;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DashboardController {

    @FXML private StackPane contentArea;

    @FXML private Button dashboardButton;
    @FXML private Button clientsButton;
    @FXML private Button roomsButton;
    @FXML private Button reservationsButton;
    @FXML private Button cleaningButton;

    private Button activeButton;

    private void setActiveButton(Button button) {
        if (activeButton != null)
            activeButton.getStyleClass().remove("active-menu");

        button.getStyleClass().add("active-menu");
        activeButton = button;
    }

    private void LoadPage(String fxml) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxml));
            contentArea.getChildren().setAll(root);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // --------------------- DASHBOARD ---------------------
    @FXML
    private void openDashboard() {
        setActiveButton(dashboardButton);
        LoadPage("/fr/ece/hoteldesk/dashboard_home.fxml");
    }
    @FXML private Button facturesButton;

    @FXML
    private void openFactures() {
        setActiveButton(facturesButton);
        LoadPage("/fr/ece/hoteldesk/facture.fxml");
    }

    // --------------------- SQL ---------------------
    private int getTotalClients() {
        String sql = "SELECT COUNT(*) FROM client";
        try (Connection c = DatabaseConnexion.getConnection();
             ResultSet rs = c.prepareStatement(sql).executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (Exception e) { e.printStackTrace(); return 0; }
    }

    private int getChambresLibres() {
        String sql = "SELECT COUNT(*) FROM chambre WHERE UPPER(etat)='LIBRE'";
        try (Connection c = DatabaseConnexion.getConnection();
             ResultSet rs = c.prepareStatement(sql).executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (Exception e) { e.printStackTrace(); return 0; }
    }

    private int getTotalReservations() {
        String sql = "SELECT COUNT(*) FROM reservation";
        try (Connection c = DatabaseConnexion.getConnection();
             ResultSet rs = c.prepareStatement(sql).executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (Exception e) { e.printStackTrace(); return 0; }
    }
    private int getTotalEntretiens() {
        String sql = "SELECT COUNT(*) FROM entretien";
        try (Connection c = DatabaseConnexion.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (Exception e) { e.printStackTrace(); return 0; }
    }

    private int getTotalFactures() {
        String sql = "SELECT COUNT(*) FROM facture";
        try (Connection c = DatabaseConnexion.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (Exception e) { e.printStackTrace(); return 0; }
    }
    // --------------------- PERMISSIONS ---------------------
    private void applyRolePermissions() {

        String role = Session.getRole();
        if (role == null) return;

        switch (role.toLowerCase()) {
            case "agent":
            case "agent_entretien":
            case "entretien":
                dashboardButton.setVisible(false);
                clientsButton.setVisible(false);
                roomsButton.setVisible(false);
                reservationsButton.setVisible(false);
                cleaningButton.setVisible(true);
                facturesButton.setVisible(false);
                break;

            case "receptionniste":
                cleaningButton.setVisible(false);
                break;

            case "gerant":
            case "gérant":
                // voit tout
                break;
        }
    }

    // --------------------- INIT ---------------------
    @FXML
    public void initialize() {
        applyRolePermissions();
        openDashboard();
    }

    // --------------------- Autres pages ---------------------
    @FXML private void openClients() { setActiveButton(clientsButton); LoadPage("/fr/ece/hoteldesk/client.fxml"); }
    @FXML private void openRooms() { setActiveButton(roomsButton); LoadPage("/fr/ece/hoteldesk/chambre.fxml"); }
    @FXML private void openReservations() { setActiveButton(reservationsButton); LoadPage("/fr/ece/hoteldesk/reservation.fxml"); }
    @FXML private void openCleaning() { setActiveButton(cleaningButton); LoadPage("/fr/ece/hoteldesk/entretien.fxml"); }

    @FXML
    private void logout() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fr/ece/hoteldesk/login.fxml"));
            Stage stage = (Stage) contentArea.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) { e.printStackTrace(); }
    }
}