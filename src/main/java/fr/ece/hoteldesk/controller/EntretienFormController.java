package fr.ece.hoteldesk.controller;

import fr.ece.hoteldesk.database.DatabaseConnexion;
import fr.ece.hoteldesk.model.EntretienModel;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.sql.*;
import java.time.LocalDate;
import java.util.ResourceBundle;

public class EntretienFormController implements Initializable {

    // UI
    @FXML private ComboBox<IdLabel> chambreBox;
    @FXML private DatePicker dateField;
    @FXML private TextField etatField;
    @FXML private TextArea commentaireField;
    @FXML private ComboBox<IdLabel> utilisateurBox;
    @FXML private Button okButton;

    // Etat
    private EntretienModel base;      // null = ajout
    private EntretienModel result;    // renvoyé au controller parent

    public EntretienModel getResult(){ return result; }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // charger combos
        loadChambres();
        loadUtilisateurs();

        //  règles d’activation du bouton
        okButton.disableProperty().bind(
                chambreBox.getSelectionModel().selectedItemProperty().isNull()
                        .or(dateField.valueProperty().isNull())
                        .or(etatField.textProperty().isEmpty())
                        .or(utilisateurBox.getSelectionModel().selectedItemProperty().isNull())
        );
    }

    /* -------------------- Chargement des listes -------------------- */

    private void loadChambres() {
        final String sql = "SELECT idChambre, CONCAT(numero, ' — ', type) AS lbl FROM chambre ORDER BY numero";
        try (Connection cn = DatabaseConnexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                chambreBox.getItems().add(new IdLabel(rs.getInt("idChambre"), rs.getString("lbl")));
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void loadUtilisateurs() {
        final String sql = "SELECT idUtilisateur, CONCAT(nom, ' ', prenom) AS lbl FROM utilisateur ORDER BY nom, prenom";
        try (Connection cn = DatabaseConnexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                utilisateurBox.getItems().add(new IdLabel(rs.getInt("idUtilisateur"), rs.getString("lbl")));
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    /* -------------------- Remplissage si édition -------------------- */

    public void setInitialData(EntretienModel toEdit) {
        this.base = toEdit;
        if (toEdit != null) {
            // sélectionner chambre + utilisateur par libellé (ou par id si dispo dans ton modèle)
            selectComboByLabel(chambreBox, toEdit.getChambreDetails());
            selectComboByLabel(utilisateurBox, toEdit.getUtilisateurNomComplet());
            dateField.setValue(toEdit.getDate());
            etatField.setText(toEdit.getEtatChambre());
            commentaireField.setText(toEdit.getCommentaire());
        }
    }

    private void selectComboByLabel(ComboBox<IdLabel> cb, String label) {
        if (label == null) return;
        for (IdLabel it : cb.getItems()) {
            if (label.equalsIgnoreCase(it.label())) {
                cb.getSelectionModel().select(it);
                break;
            }
        }
    }

    /* -------------------- Actions -------------------- */

    @FXML
    private void onOk() {
        IdLabel chambre = chambreBox.getSelectionModel().getSelectedItem();
        IdLabel user    = utilisateurBox.getSelectionModel().getSelectedItem();
        LocalDate date  = dateField.getValue();
        String etat     = etatField.getText().trim();
        String comm     = commentaireField.getText() == null ? "" : commentaireField.getText().trim();

        if (base == null) {
            // INSERT
            final String sql = "INSERT INTO entretien(date, etatChambre, commentaire, idChambre, idUtilisateur) VALUES(?,?,?,?,?)";
            try (Connection cn = DatabaseConnexion.getConnection();
                 PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setDate(1, Date.valueOf(date));
                ps.setString(2, etat);
                ps.setString(3, comm);
                ps.setInt(4, chambre.id());
                ps.setInt(5, user.id());
                ps.executeUpdate();

                // maj état de la chambre
                updateChambreEtat(cn, chambre.id(), etat);

                int newId = 0;
                try (ResultSet gk = ps.getGeneratedKeys()) { if (gk.next()) newId = gk.getInt(1); }

                result = new EntretienModel(newId, date, etat, comm, chambre.label(), user.label());

            } catch (Exception e) {
                e.printStackTrace();
                result = null;
            }
        } else {
            // UPDATE
            final String sql = "UPDATE entretien SET date=?, etatChambre=?, commentaire=?, idChambre=?, idUtilisateur=? WHERE idEntretien=?";
            try (Connection cn = DatabaseConnexion.getConnection();
                 PreparedStatement ps = cn.prepareStatement(sql)) {

                ps.setDate(1, Date.valueOf(date));
                ps.setString(2, etat);
                ps.setString(3, comm);
                ps.setInt(4, chambre.id());
                ps.setInt(5, user.id());
                ps.setInt(6, base.getIdEntretien());
                ps.executeUpdate();

                updateChambreEtat(cn, chambre.id(), etat);

                result = new EntretienModel(base.getIdEntretien(), date, etat, comm, chambre.label(), user.label());

            } catch (Exception e) {
                e.printStackTrace();
                result = null;
            }
        }

        // ferme la fenêtre
        okButton.getScene().getWindow().hide();
    }

    @FXML
    private void onCancel() {
        result = null;
        okButton.getScene().getWindow().hide();
    }

    /* -------------------- util -------------------- */

    private void updateChambreEtat(Connection cn, int idChambre, String etat) {
        // synchronise l’état de la chambre (table 'chambre') avec ce qu’on saisit dans l’entretien
        final String up = "UPDATE chambre SET etat=? WHERE idChambre=?";
        try (PreparedStatement ps = cn.prepareStatement(up)) {
            ps.setString(1, etat);
            ps.setInt(2, idChambre);
            ps.executeUpdate();
        } catch (Exception ignored) {}
    }

    /** petit record pratique pour ComboBox (id + libellé affiché) */
    public record IdLabel(int id, String label) {
        @Override public String toString() { return label; }
    }
}
