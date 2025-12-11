package fr.ece.hoteldesk.controller;

import fr.ece.hoteldesk.model.ReservationModel;
import fr.ece.hoteldesk.database.DatabaseConnexion;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ResourceBundle;

public class ReservationFormController implements Initializable {

    @FXML private ComboBox<String> clientBox;
    @FXML private ComboBox<String> chambreBox;

    @FXML private DatePicker dateDebutPicker;
    @FXML private DatePicker dateFinPicker;

    @FXML private TextField statutField;

    @FXML private Button okButton;
    @FXML private Button cancelButton;

    private ReservationModel result = null;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        loadClients();
        loadChambres();

        okButton.setOnAction(e -> onSave());
        cancelButton.setOnAction(e -> close());
    }
    //               CHARGER CLIENTS
    private void loadClients() {
        ObservableList<String> clients = FXCollections.observableArrayList();
        String sql = "SELECT idClient, nom, prenom FROM client";

        try (Connection conn = DatabaseConnexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                clients.add(
                        rs.getInt("idClient") + " — " +
                                rs.getString("nom") + " " + rs.getString("prenom")
                );
            }

            clientBox.setItems(clients);

        } catch (Exception e) { e.printStackTrace(); }
    }
    //               CHARGER CHAMBRES
    private void loadChambres() {
        ObservableList<String> chambres = FXCollections.observableArrayList();
        String sql = "SELECT idChambre, numero, type FROM chambre";

        try (Connection conn = DatabaseConnexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                chambres.add(
                        rs.getInt("idChambre") + " — Chambre " +
                                rs.getString("numero") + " (" + rs.getString("type") + ")"
                );
            }

            chambreBox.setItems(chambres);

        } catch (Exception e) { e.printStackTrace(); }
    }
    //           ENREGISTRER LES DONNÉES POUR CONTROLLER
    private void onSave() {

        if (clientBox.getValue() == null ||
                chambreBox.getValue() == null ||
                dateDebutPicker.getValue() == null ||
                dateFinPicker.getValue() == null ||
                statutField.getText().isBlank()) {

            showError("Champs incomplets", "Veuillez remplir tous les champs.");
            return;
        }

        int idClient = Integer.parseInt(clientBox.getValue().split(" — ")[0]);
        int idChambre = Integer.parseInt(chambreBox.getValue().split(" — ")[0]);

        LocalDate dd = dateDebutPicker.getValue();
        LocalDate df = dateFinPicker.getValue();

        if (df.isBefore(dd)) {
            showError("Erreur de dates", "La date de fin doit être après la date de début.");
            return;
        }

        String statut = statutField.getText().trim();

        // IMPORTANT : on renvoie simplement un OBJET → pas d'insertion SQL ici !
        result = new ReservationModel(dd, df, statut, idClient, idChambre);

        close();
    }
    //               RÉSULTAT POUR CONTROLLER
    public ReservationModel getResult() {
        return result;
    }
    //                 FERMETURE
    private void close() {
        ((Stage) okButton.getScene().getWindow()).close();
    }

    private void showError(String h, String c) {
        Alert a = new Alert(Alert.AlertType.ERROR, c, ButtonType.OK);
        a.setHeaderText(h);
        a.showAndWait();
    }
    public void setInitialData(ReservationModel rm) {
        if (rm == null) return;

        // Remplir le formulaire avec les données existantes
        dateDebutPicker.setValue(rm.getDateDebut());
        dateFinPicker.setValue(rm.getDateFin());
        statutField.setText(rm.getStatut());

        // Sélection du client dans la ComboBox
        for (String item : clientBox.getItems()) {
            if (item.contains(String.valueOf(rm.getIdClient()))) {
                clientBox.getSelectionModel().select(item);
                break;
            }
        }

        // Sélection de la chambre
        for (String item : chambreBox.getItems()) {
            if (item.contains(String.valueOf(rm.getIdChambre()))) {
                chambreBox.getSelectionModel().select(item);
                break;
            }
        }

        // Stocker l'ancien ID pour la mise à jour
        this.result = rm;
    }
}