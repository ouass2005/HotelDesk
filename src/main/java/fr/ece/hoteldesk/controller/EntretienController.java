package fr.ece.hoteldesk.controller;

import fr.ece.hoteldesk.database.DatabaseConnexion;
import fr.ece.hoteldesk.model.EntretienModel;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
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
import java.util.Optional;
import java.util.ResourceBundle;

public class EntretienController implements Initializable {

    // UI
    @FXML private TableView<EntretienModel> entretienTable;
    @FXML private TableColumn<EntretienModel, String> colChambre;
    @FXML private TableColumn<EntretienModel, String> colEtat;
    @FXML private TableColumn<EntretienModel, LocalDate> colDate;
    @FXML private TableColumn<EntretienModel, String> colCommentaire;
    @FXML private TableColumn<EntretienModel, String> colUtilisateur;
    @FXML private TextField searchField;

    // Données
    private final ObservableList<EntretienModel> entretiens = FXCollections.observableArrayList();

    // Init
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        entretienTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        //  adapte les getters à EntretienModel si nécessaire
        colChambre.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getChambreDetails())); // ex "101 — Single"
        colEtat.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getEtatChambre()));
        colDate.setCellValueFactory(c ->
                new SimpleObjectProperty<>(c.getValue().getDate()));
        colCommentaire.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getCommentaire()));
        colUtilisateur.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getUtilisateurNomComplet())); // "NOM Prénom"

        loadFromDB();
        setupSearch();
    }

    // Chargement DB
    private void loadFromDB() {
        entretiens.clear();

        final String sql =
                "SELECT e.idEntretien, e.date, e.etatChambre, e.commentaire, " +
                        "       CONCAT(ch.numero, ' — ', ch.type) AS chambreDetails, " +
                        "       CONCAT(u.nom, ' ', u.prenom) AS agent " +
                        "FROM entretien e " +
                        "JOIN chambre ch ON e.idChambre = ch.idChambre " +
                        "JOIN utilisateur u ON e.idUtilisateur = u.idUtilisateur " +
                        "ORDER BY e.date DESC, e.idEntretien DESC";

        try (Connection cn = DatabaseConnexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                EntretienModel m = new EntretienModel(
                        rs.getInt("idEntretien"),
                        rs.getDate("date").toLocalDate(),
                        rs.getString("etatChambre"),
                        rs.getString("commentaire"),
                        rs.getString("chambreDetails"),
                        rs.getString("agent")
                );
                entretiens.add(m);
            }
            entretienTable.setItems(entretiens);

        } catch (Exception e) {
            e.printStackTrace();
            error("Erreur de chargement", "Impossible de charger les entretiens.");
        }
    }

    // Recherche
    private void setupSearch() {
        FilteredList<EntretienModel> filtered = new FilteredList<>(entretiens, p -> true);

        searchField.textProperty().addListener((obs, o, v) -> {
            String q = (v == null ? "" : v.trim().toLowerCase());
            filtered.setPredicate(m -> q.isEmpty()
                    || m.getChambreDetails().toLowerCase().contains(q)
                    || m.getEtatChambre().toLowerCase().contains(q)
                    || (m.getCommentaire() != null && m.getCommentaire().toLowerCase().contains(q))
                    || m.getUtilisateurNomComplet().toLowerCase().contains(q)
            );
        });

        SortedList<EntretienModel> sorted = new SortedList<>(filtered);
        sorted.comparatorProperty().bind(entretienTable.comparatorProperty());
        entretienTable.setItems(sorted);
    }

    // CRUD
    @FXML
    private void addEntretien() {
        EntretienModel res = openForm(null);
        if (res != null) loadFromDB();
    }

    @FXML
    private void editEntretien() {
        EntretienModel selected = entretienTable.getSelectionModel().getSelectedItem();
        if (selected == null) { info("Sélection requise", "Choisis un entretien à modifier."); return; }

        EntretienModel res = openForm(selected);
        if (res != null) loadFromDB();
    }

    @FXML
    private void deleteEntretien() {
        EntretienModel selected = entretienTable.getSelectionModel().getSelectedItem();
        if (selected == null) { info("Sélection requise", "Choisis un entretien à supprimer."); return; }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer l’entretien du " + selected.getDate() + " ?", ButtonType.OK, ButtonType.CANCEL);
        confirm.setHeaderText("Confirmation");
        Optional<ButtonType> ans = confirm.showAndWait();
        if (ans.isPresent() && ans.get() == ButtonType.OK) {
            final String sql = "DELETE FROM entretien WHERE idEntretien=?";
            try (Connection cn = DatabaseConnexion.getConnection();
                 PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setInt(1, selected.getIdEntretien());
                ps.executeUpdate();
                loadFromDB();
            } catch (Exception e) {
                e.printStackTrace();
                error("Suppression impossible", "Une erreur est survenue.");
            }
        }
    }

    // Ouverture du popup FXML
    private EntretienModel openForm(EntretienModel toEdit) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fr/ece/hoteldesk/entretien_form.fxml"));
            Parent root = loader.load();

            EntretienFormController ctl = loader.getController();
            ctl.setInitialData(toEdit);

            Stage dlg = new Stage();
            dlg.setTitle(toEdit == null ? "Ajouter un entretien" : "Modifier l’entretien");
            dlg.initModality(Modality.WINDOW_MODAL);
            dlg.setScene(new Scene(root));
            dlg.setResizable(false);
            dlg.showAndWait();

            return ctl.getResult();

        } catch (Exception e) {
            e.printStackTrace();
            error("Erreur", "Impossible d’ouvrir le formulaire.");
            return null;
        }
    }

    // Helpers
    private void error(String h, String c){ Alert a=new Alert(Alert.AlertType.ERROR,c,ButtonType.OK); a.setHeaderText(h); a.showAndWait();}
    private void info(String h, String c){ Alert a=new Alert(Alert.AlertType.INFORMATION,c,ButtonType.OK); a.setHeaderText(h); a.showAndWait();}
}