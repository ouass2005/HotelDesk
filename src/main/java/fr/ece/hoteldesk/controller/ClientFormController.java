package fr.ece.hoteldesk.controller;

import fr.ece.hoteldesk.model.ClientModel;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ClientFormController {

    @FXML private TextField nomField;
    @FXML private TextField prenomField;
    @FXML private TextField emailField;
    @FXML private TextField telephoneField;
    @FXML private Button okButton;
    @FXML private Button cancelButton;

    private ClientModel result = null;
    private Integer editingId = null; // si non-null → mode édition

    /** Appelé par le parent pour préremplir en mode édition */
    public void setInitialData(ClientModel existing) {
        if (existing != null) {
            editingId = existing.getId();
            nomField.setText(existing.getNom());
            prenomField.setText(existing.getPrenom());
            emailField.setText(existing.getEmail());
            telephoneField.setText(existing.getTelephone());
        }
    }

    /** Récupération résultat (null si annulé) */
    public ClientModel getResult() {
        return result;
    }

    @FXML
    private void onOk() {
        String nom = text(nomField);
        String prenom = text(prenomField);
        String email = text(emailField);
        String tel = text(telephoneField);

        if (nom.isEmpty() || prenom.isEmpty() || email.isEmpty() || tel.isEmpty()) {
            //  désactiver le bouton tant que vide
            okButton.setDisable(true);
            return;
        }

        // id conservé si édition, sinon 0
        result = new ClientModel(
                editingId == null ? 0 : editingId,
                nom, prenom, email, tel
        );
        close();
    }

    @FXML
    private void onCancel() {
        result = null;
        close();
    }

    private String text(TextField tf) {
        return tf.getText() == null ? "" : tf.getText().trim();
    }

    private void close() {
        Stage st = (Stage) okButton.getScene().getWindow();
        st.close();
    }
}