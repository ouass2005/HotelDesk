package fr.ece.hoteldesk.controller;

import fr.ece.hoteldesk.database.DatabaseConnexion;
import fr.ece.hoteldesk.model.ChambreModel;
import javafx.collections.*;
import javafx.collections.transformation.*;
import javafx.fxml.*;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.*;

import java.net.URL;
import java.sql.*;
import java.util.ResourceBundle;

public class ChambreController implements Initializable {

    @FXML private TableView<ChambreModel> chambreTable;
    @FXML private TableColumn<ChambreModel, Integer> colNumero;
    @FXML private TableColumn<ChambreModel, String> colType;
    @FXML private TableColumn<ChambreModel, Double> colPrix;
    @FXML private TableColumn<ChambreModel, String> colEtat;

    @FXML private TextField searchField;

    private final ObservableList<ChambreModel> chambres = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        chambreTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        colNumero.setCellValueFactory(new PropertyValueFactory<>("numero"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prix"));
        colEtat.setCellValueFactory(new PropertyValueFactory<>("etat"));

        loadChambres();
        setupSearch();
    }

    private void loadChambres() {
        chambres.clear();
        String sql = "SELECT idChambre, numero, type, prix, etat FROM chambre";

        try (Connection conn = DatabaseConnexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                chambres.add(new ChambreModel(
                        rs.getInt("idChambre"),
                        rs.getInt("numero"),
                        rs.getString("type"),
                        rs.getDouble("prix"),
                        rs.getString("etat")
                ));
            }

            chambreTable.setItems(chambres);

        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur de chargement", "Impossible de charger les chambres.");
        }
    }

    private void setupSearch() {
        FilteredList<ChambreModel> filtered = new FilteredList<>(chambres, p -> true);

        searchField.textProperty().addListener((obs, oldV, newV) -> {
            String q = newV == null ? "" : newV.toLowerCase().trim();

            filtered.setPredicate(c ->
                    String.valueOf(c.getNumero()).contains(q) ||
                            c.getType().toLowerCase().contains(q) ||
                            String.valueOf(c.getPrix()).contains(q) ||
                            c.getEtat().toLowerCase().contains(q)
            );
        });

        SortedList<ChambreModel> sorted = new SortedList<>(filtered);
        sorted.comparatorProperty().bind(chambreTable.comparatorProperty());
        chambreTable.setItems(sorted);
    }

    // ---------- CRUD ----------

    @FXML
    private void addChambre() {
        ChambreModel newChambre = openForm(null);
        if (newChambre == null) return;

        String sql = "INSERT INTO chambre(numero, type, prix, etat) VALUES (?,?,?,?)";

        try (Connection conn = DatabaseConnexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, newChambre.getNumero());
            ps.setString(2, newChambre.getType());
            ps.setDouble(3, newChambre.getPrix());
            ps.setString(4, newChambre.getEtat());
            ps.executeUpdate();

            try (ResultSet gk = ps.getGeneratedKeys()) {
                if (gk.next()) newChambre.setId(gk.getInt(1));
            }

            loadChambres();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur", "Impossible d'ajouter la chambre.");
        }
    }

    @FXML
    private void editChambre() {
        ChambreModel selected = chambreTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Sélection", "Sélectionne une chambre.");
            return;
        }

        ChambreModel updated = openForm(selected);
        if (updated == null) return;

        String sql = "UPDATE chambre SET numero=?, type=?, prix=?, etat=? WHERE idChambre=?";

        try (Connection conn = DatabaseConnexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, updated.getNumero());
            ps.setString(2, updated.getType());
            ps.setDouble(3, updated.getPrix());
            ps.setString(4, updated.getEtat());
            ps.setInt(5, selected.getId());
            ps.executeUpdate();

            loadChambres();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur", "Modification impossible.");
        }
    }

    @FXML
    private void deleteChambre() {
        ChambreModel selected = chambreTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Sélection", "Sélectionne une chambre.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer la chambre n°" + selected.getNumero() + " ?", ButtonType.OK, ButtonType.CANCEL);

        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                try (Connection conn = DatabaseConnexion.getConnection();
                     PreparedStatement ps = conn.prepareStatement("DELETE FROM chambre WHERE idChambre=?")) {

                    ps.setInt(1, selected.getId());
                    ps.executeUpdate();
                    loadChambres();

                } catch (Exception e) {
                    showError("Erreur", "Suppression impossible.");
                }
            }
        });
    }

    // ---------- Formulaire popup ----------

    private ChambreModel openForm(ChambreModel base) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fr/ece/hoteldesk/chambre_form.fxml"));
            Parent root = loader.load();

            ChambreFormController controller = loader.getController();
            if (base != null) controller.setInitialData(base);

            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setTitle(base == null ? "Ajouter une chambre" : "Modifier la chambre");
            dialog.setScene(new Scene(root));
            dialog.setResizable(false);
            dialog.showAndWait();

            return controller.getResult();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur", "Impossible d'ouvrir le formulaire.");
            return null;
        }
    }

    // ---------- Utils ----------

    private void showError(String h, String m) {
        Alert a = new Alert(Alert.AlertType.ERROR, m, ButtonType.OK);
        a.setHeaderText(h);
        a.showAndWait();
    }

    private void showInfo(String h, String m) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, m, ButtonType.OK);
        a.setHeaderText(h);
        a.showAndWait();
    }
}