package fr.ece.hoteldesk.controller;

import fr.ece.hoteldesk.database.DatabaseConnexion;
import fr.ece.hoteldesk.model.FactureModel;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import javafx.scene.control.*;
import java.net.URL;
import java.sql.*;
import java.util.Optional;
import java.util.ResourceBundle;

public class FactureController implements Initializable {

    @FXML private TableView<FactureModel> factureTable;

    @FXML private TableColumn<FactureModel, String> colDate;
    @FXML private TableColumn<FactureModel, Double> colMontant;
    @FXML private TableColumn<FactureModel, String> colStatut;
    @FXML private TableColumn<FactureModel, String> colReservation;
    @FXML private TableColumn<FactureModel, String> colUtilisateur;

    @FXML private TextField searchField;

    private final ObservableList<FactureModel> factures = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        factureTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // mapping des colonnes
        colDate.setCellValueFactory(cell -> cell.getValue().dateProperty());
        colMontant.setCellValueFactory(cell -> cell.getValue().montantProperty().asObject());
        colStatut.setCellValueFactory(cell -> cell.getValue().statutProperty());
        colReservation.setCellValueFactory(cell -> cell.getValue().reservationInfoProperty());
        colUtilisateur.setCellValueFactory(cell -> cell.getValue().utilisateurProperty());

        loadFactures();
    }
    //       Chargement SQL
    private void loadFactures() {
        factures.clear();

        String sql =
                "SELECT f.idFacture, f.dateFacture, f.montant, f.statut, " +
                        "       r.idReservation, " +
                        "       CONCAT(u.nom, ' ', u.prenom) AS utilisateur " +
                        "FROM facture f " +
                        "JOIN reservation r ON f.idReservation = r.idReservation " +
                        "JOIN utilisateur u ON f.idUtilisateur = u.idUtilisateur";

        try (Connection conn = DatabaseConnexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                factures.add(new FactureModel(
                        rs.getInt("idFacture"),
                        rs.getDate("dateFacture").toString(),
                        rs.getDouble("montant"),
                        rs.getString("statut"),
                        "Réservation #" + rs.getInt("idReservation"),
                        rs.getString("utilisateur")
                ));
            }

            factureTable.setItems(factures);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    //      Rafraîchir
    @FXML
    private void refresh() {
        loadFactures();
    }
    //      Marquer PAYÉE
    @FXML
    private void markPaid() {
        FactureModel selected = factureTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Sélection requise", "Sélectionnez une facture.");
            return;
        }

        String sql = "UPDATE facture SET statut = 'Payée' WHERE idFacture = ?";

        try (Connection conn = DatabaseConnexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, selected.getIdFacture());
            ps.executeUpdate();
            loadFactures();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    //      Supprimer
    @FXML
    private void deleteFacture() {

        FactureModel selected = factureTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Sélection requise", "Sélectionnez une facture.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer cette facture ?", ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> userChoice = confirm.showAndWait();
        if (userChoice.isEmpty() || userChoice.get() != ButtonType.OK) return;

        String sql = "DELETE FROM facture WHERE idFacture = ?";

        try (Connection conn = DatabaseConnexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, selected.getIdFacture());
            ps.executeUpdate();
            loadFactures();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    //     Aides
    private void showInfo(String h, String c) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, c, ButtonType.OK);
        a.setHeaderText(h);
        a.showAndWait();
    }
}