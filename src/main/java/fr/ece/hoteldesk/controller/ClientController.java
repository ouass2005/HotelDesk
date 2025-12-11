package fr.ece.hoteldesk.controller;
import javafx.scene.layout.GridPane;
import fr.ece.hoteldesk.database.DatabaseConnexion;
import fr.ece.hoteldesk.model.ClientModel;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.Scene;

import java.net.URL;
import java.sql.*;
import java.util.ResourceBundle;

public class ClientController implements Initializable {

    // ------- UI
    @FXML private TableView<ClientModel> clientTable;
    @FXML private TableColumn<ClientModel, String> colNom;
    @FXML private TableColumn<ClientModel, String> colPrenom;
    @FXML private TableColumn<ClientModel, String> colEmail;
    @FXML private TableColumn<ClientModel, String> colTelephone;
    @FXML private TextField searchField;

    // ------- Données
    private final ObservableList<ClientModel> clients = FXCollections.observableArrayList();

    // ====== Cycle d'initialisation
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // mapping colonnes -> getters du modèle
        clientTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colTelephone.setCellValueFactory(new PropertyValueFactory<>("telephone"));

        loadClientsFromDatabase();
        setupSearch();
    }

    // ====== Lecture DB
    private void loadClientsFromDatabase() {
        clients.clear();
        String sql = "SELECT idClient, nom, prenom, email, telephone FROM client";

        try (Connection conn = DatabaseConnexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                clients.add(new ClientModel(
                        rs.getInt("idClient"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("email"),
                        rs.getString("telephone")
                ));
            }
            clientTable.setItems(clients);

        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur de chargement", "Impossible de charger les clients.");
        }
    }

    // ====== Recherche dynamique
    private void setupSearch() {
        FilteredList<ClientModel> filtered = new FilteredList<>(clients, p -> true);

        searchField.textProperty().addListener((obs, oldV, newV) -> {
            String q = (newV == null) ? "" : newV.trim().toLowerCase();
            filtered.setPredicate(c -> {
                if (q.isEmpty()) return true;
                return (c.getNom() != null && c.getNom().toLowerCase().contains(q)) ||
                        (c.getPrenom() != null && c.getPrenom().toLowerCase().contains(q)) ||
                        (c.getEmail() != null && c.getEmail().toLowerCase().contains(q)) ||
                        (c.getTelephone() != null && c.getTelephone().toLowerCase().contains(q));
            });
        });

        SortedList<ClientModel> sorted = new SortedList<>(filtered);
        sorted.comparatorProperty().bind(clientTable.comparatorProperty());
        clientTable.setItems(sorted);
    }

    // ====== CRUD

    @FXML
    private void addClient() {
        ClientModel newClient = openClientForm(null);
        if (newClient == null) return;

        String sql = "INSERT INTO client(nom, prenom, email, telephone) VALUES(?,?,?,?)";

        try (Connection conn = DatabaseConnexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, newClient.getNom());
            ps.setString(2, newClient.getPrenom());
            ps.setString(3, newClient.getEmail());
            ps.setString(4, newClient.getTelephone());
            ps.executeUpdate();

            try (ResultSet gk = ps.getGeneratedKeys()) {
                if (gk.next()) newClient.setId(gk.getInt(1));
            }

            // ⬇⬇⬇ FIX DOUBLON
            loadClientsFromDatabase();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Ajout impossible", "Une erreur est survenue.");
        }
    }
    @FXML
    private void editClient() {
        ClientModel selected = clientTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Sélection requise", "Choisis un client à modifier.");
            return;
        }

        ClientModel updated = openClientForm(selected);
        if (updated == null) return;

        String sql = "UPDATE client SET nom=?, prenom=?, email=?, telephone=? WHERE idClient=?";

        try (Connection conn = DatabaseConnexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, updated.getNom());
            ps.setString(2, updated.getPrenom());
            ps.setString(3, updated.getEmail());
            ps.setString(4, updated.getTelephone());
            ps.setInt(5, selected.getId());
            ps.executeUpdate();

            // ⬇⬇⬇ FIX : recharge propre
            loadClientsFromDatabase();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Modification impossible", "Une erreur est survenue.");
        }
    }
    @FXML
    private void deleteClient() {
        ClientModel selected = clientTable.getSelectionModel().getSelectedItem();
        if (selected == null) { showInfo("Sélection requise", "Choisis un client à supprimer."); return; }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer le client « " + selected.getNom() + " " + selected.getPrenom() + " » ?",
                ButtonType.OK, ButtonType.CANCEL);
        confirm.setHeaderText("Confirmation");
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                String sql = "DELETE FROM client WHERE idClient=?";
                try (Connection conn = DatabaseConnexion.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {

                    ps.setInt(1, selected.getId());
                    ps.executeUpdate();

                    // ⬇⬇⬇ recharge propre
                    loadClientsFromDatabase();

                } catch (Exception e) {
                    e.printStackTrace();
                    showError("Suppression impossible", "Une erreur est survenue.");
                }
            }
        });
    }
    private void showError(String h, String c){ Alert a=new Alert(Alert.AlertType.ERROR,c,ButtonType.OK); a.setHeaderText(h); a.showAndWait();}
    private void showInfo(String h, String c){ Alert a=new Alert(Alert.AlertType.INFORMATION,c,ButtonType.OK); a.setHeaderText(h); a.showAndWait();}
    private ClientModel openClientForm(ClientModel toEdit) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fr/ece/hoteldesk/client_form.fxml"));
            Parent root = loader.load();

            ClientFormController controller = loader.getController();
            if (toEdit != null) controller.setInitialData(toEdit);

            Stage dialog = new Stage();
            dialog.setTitle(toEdit == null ? "Ajouter un client" : "Modifier le client");
            dialog.initOwner(clientTable.getScene().getWindow());   // parent
            dialog.initModality(Modality.WINDOW_MODAL);             // bloque le parent
            dialog.setResizable(false);
            dialog.setScene(new Scene(root));
            dialog.showAndWait();

            return controller.getResult(); // null si Annuler
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }}