package fr.ece.hoteldesk.controller;

import fr.ece.hoteldesk.database.DatabaseConnexion;
import fr.ece.hoteldesk.model.ReservationModel;
import fr.ece.hoteldesk.util.Session;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.ResourceBundle;

public class ReservationController implements Initializable {

    @FXML private TableView<ReservationModel> reservationTable;

    @FXML private TableColumn<ReservationModel, String> colClient;
    @FXML private TableColumn<ReservationModel, String> colChambre;
    @FXML private TableColumn<ReservationModel, LocalDate> colDateDebut;
    @FXML private TableColumn<ReservationModel, LocalDate> colDateFin;
    @FXML private TableColumn<ReservationModel, String> colStatut;
    @FXML private TableColumn<ReservationModel, Double> colMontant;

    @FXML private TextField searchField;

    private final ObservableList<ReservationModel> reservations = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        reservationTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        colClient.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getClientNomComplet()));
        colChambre.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getChambreDetails()));
        colDateDebut.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getDateDebut()));
        colDateFin.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getDateFin()));
        colStatut.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getStatut()));
        colMontant.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getMontant()));

        loadReservationsFromDatabase();
        setupSearch();
    }
    //       LOAD FROM DATABASE
    private void loadReservationsFromDatabase() {
        reservations.clear();

        String sql =
                "SELECT r.idReservation, r.dateDebut, r.dateFin, r.statut, " +
                        "       CONCAT(c.nom, ' ', c.prenom) AS clientNom, " +
                        "       CONCAT(ch.numero, ' — ', ch.type) AS chambreDetails, " +
                        "       DATEDIFF(r.dateFin, r.dateDebut) * ch.prix AS montant " +
                        "FROM reservation r " +
                        "JOIN client c ON r.idClient = c.idClient " +
                        "JOIN chambre ch ON r.idChambre = ch.idChambre";

        try (Connection conn = DatabaseConnexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                reservations.add(new ReservationModel(
                        rs.getInt("idReservation"),
                        rs.getDate("dateDebut").toLocalDate(),
                        rs.getDate("dateFin").toLocalDate(),
                        rs.getString("statut"),
                        rs.getString("clientNom"),
                        rs.getString("chambreDetails"),
                        rs.getDouble("montant")
                ));
            }

            reservationTable.setItems(reservations);

        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur", "Impossible de charger les réservations.");
        }
    }
    //             SEARCH BAR
    private void setupSearch() {
        FilteredList<ReservationModel> filtered = new FilteredList<>(reservations, p -> true);

        searchField.textProperty().addListener((obs, oldV, newV) -> {
            String q = (newV == null ? "" : newV.toLowerCase());

            filtered.setPredicate(r ->
                    r.getClientNomComplet().toLowerCase().contains(q) ||
                            r.getChambreDetails().toLowerCase().contains(q) ||
                            r.getStatut().toLowerCase().contains(q)
            );
        });

        SortedList<ReservationModel> sorted = new SortedList<>(filtered);
        sorted.comparatorProperty().bind(reservationTable.comparatorProperty());
        reservationTable.setItems(sorted);
    }
    //             ADD RESERVATION
    @FXML
    private void addReservation() {
        ReservationModel newR = openForm(null);

        if (newR != null) {

            insertReservation(newR);

            double montant = calculerMontant(
                    newR.getIdChambre(),
                    newR.getDateDebut(),
                    newR.getDateFin()
            );

            createFacture(newR.getIdReservation(), montant);

            loadReservationsFromDatabase();
        }
    }
    //             EDIT RESERVATION
    @FXML
    private void editReservation() {
        ReservationModel selected = reservationTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showInfo("Sélection requise", "Veuillez sélectionner une réservation.");
            return;
        }

        ReservationModel updated = openForm(selected);
        if (updated == null) return;

        updateReservationInDB(selected.getIdReservation(), updated);

        loadReservationsFromDatabase();
    }

    private void updateReservationInDB(int idReservation, ReservationModel updated) {

        String sql = "UPDATE reservation SET dateDebut=?, dateFin=?, statut=?, idClient=?, idChambre=? " +
                "WHERE idReservation=?";

        try (Connection conn = DatabaseConnexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(updated.getDateDebut()));
            ps.setDate(2, Date.valueOf(updated.getDateFin()));
            ps.setString(3, updated.getStatut());
            ps.setInt(4, updated.getIdClient());
            ps.setInt(5, updated.getIdChambre());
            ps.setInt(6, idReservation);

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur", "Impossible de modifier la réservation.");
        }
    }
    //             DELETE
    @FXML
    private void deleteReservation() {
        ReservationModel selected = reservationTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Sélection requise", "Sélectionne une réservation.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer cette réservation ?", ButtonType.OK, ButtonType.CANCEL);

        if (alert.showAndWait().get() == ButtonType.OK) {
            try (Connection conn = DatabaseConnexion.getConnection();
                 PreparedStatement ps = conn.prepareStatement("DELETE FROM reservation WHERE idReservation=?")) {

                ps.setInt(1, selected.getIdReservation());
                ps.executeUpdate();
                loadReservationsFromDatabase();

            } catch (Exception e) {
                e.printStackTrace();
                showError("Erreur", "Impossible de supprimer la réservation.");
            }
        }
    }
    //         OPEN FORM WINDOW
    private ReservationModel openForm(ReservationModel toEdit) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fr/ece/hoteldesk/reservation_form.fxml"));
            Parent root = loader.load();

            ReservationFormController controller = loader.getController();
            controller.setInitialData(toEdit);  // ← fonctionne maintenant

            Stage dialog = new Stage();
            dialog.setTitle(toEdit == null ? "Ajouter une réservation" : "Modifier une réservation");
            dialog.initModality(Modality.WINDOW_MODAL);
            dialog.setScene(new Scene(root));
            dialog.setResizable(false);
            dialog.showAndWait();

            return controller.getResult();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    //           INSERT SQL
    private void insertReservation(ReservationModel r) {

        String sql = "INSERT INTO reservation(dateDebut, dateFin, statut, idClient, idChambre) VALUES (?,?,?,?,?)";

        try (Connection conn = DatabaseConnexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setDate(1, Date.valueOf(r.getDateDebut()));
            ps.setDate(2, Date.valueOf(r.getDateFin()));
            ps.setString(3, r.getStatut());
            ps.setInt(4, r.getIdClient());
            ps.setInt(5, r.getIdChambre());

            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) r.setIdReservation(keys.getInt(1));

        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur", "Impossible d'ajouter la réservation.");
        }
    }
    //         CALCUL MONTANT
    private double calculerMontant(int idChambre, LocalDate dd, LocalDate df) {

        String sql = "SELECT prix FROM chambre WHERE idChambre=?";

        try (Connection conn = DatabaseConnexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idChambre);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                double prix = rs.getDouble("prix");
                long jours = ChronoUnit.DAYS.between(dd, df);
                if (jours <= 0) jours = 1;
                return prix * jours;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }
    //       CREATE FACTURE
    private void createFacture(int idReservation, double montant) {

        String sql = "INSERT INTO facture(dateFacture, montant, statut, idReservation, idUtilisateur) " +
                "VALUES (CURRENT_DATE(), ?, 'En attente', ?, ?)";

        try (Connection conn = DatabaseConnexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, montant);
            ps.setInt(2, idReservation);
            ps.setInt(3, Session.getUserId());

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    //            ALERTS
    private void showError(String h, String c){
        Alert a = new Alert(Alert.AlertType.ERROR, c, ButtonType.OK);
        a.setHeaderText(h);
        a.showAndWait();
    }

    private void showInfo(String h, String c){
        Alert a = new Alert(Alert.AlertType.INFORMATION, c, ButtonType.OK);
        a.setHeaderText(h);
        a.showAndWait();
    }
}