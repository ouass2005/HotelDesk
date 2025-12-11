package fr.ece.hoteldesk.controller;

import fr.ece.hoteldesk.model.ChambreModel;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ChambreFormController {

    @FXML private TextField numeroField;
    @FXML private TextField typeField;
    @FXML private TextField prixField;
    @FXML private TextField etatField;

    @FXML private Button okButton;
    @FXML private Button cancelButton;

    // Résultat renvoyé au parent
    private ChambreModel result;

    @FXML
    private void initialize() {
        // Validation simple pour activer/désactiver OK
        Runnable validate = () -> {
            boolean ok =
                    isNotEmpty(numeroField) &&
                            isNotEmpty(typeField) &&
                            isNotEmpty(etatField) &&
                            isDouble(prixField.getText());

            okButton.setDisable(!ok);
        };

        numeroField.textProperty().addListener((o,a,b) -> validate.run());
        typeField.textProperty().addListener((o,a,b) -> validate.run());
        prixField.textProperty().addListener((o,a,b) -> validate.run());
        etatField.textProperty().addListener((o,a,b) -> validate.run());
        validate.run();
    }

    // ---------- Chargement des données si on modifie ----------
    public void setInitialData(ChambreModel base) {
        if (base == null) return;

        numeroField.setText(String.valueOf(base.getNumero()));
        typeField.setText(base.getType());
        prixField.setText(String.valueOf(base.getPrix()));
        etatField.setText(base.getEtat());
    }

    // ---------- Récupéré par ChambreController ----------
    public ChambreModel getResult() {
        return result;
    }

    // ---------- Bouton OK ----------
    @FXML
    private void onOk() {
        result = new ChambreModel(
                0, // id → géré par la DB
                Integer.parseInt(numeroField.getText().trim()),
                typeField.getText().trim(),
                Double.parseDouble(prixField.getText().trim()),
                etatField.getText().trim()
        );
        close();
    }

    // ---------- Bouton Annuler ----------
    @FXML
    private void onCancel() {
        result = null;
        close();
    }

    // ---------- Utils ----------
    private void close() {
        ((Stage) okButton.getScene().getWindow()).close();
    }

    private static boolean isDouble(String s) {
        try { Double.parseDouble(s); return true; }
        catch (Exception ex) { return false; }
    }

    private static boolean isNotEmpty(TextField tf) {
        return tf.getText() != null && !tf.getText().trim().isEmpty();
    }
}