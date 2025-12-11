package fr.ece.hoteldesk.controller;

import fr.ece.hoteldesk.database.DatabaseConnexion;
import fr.ece.hoteldesk.util.Session;                 // ← IMPORTANT
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginController {

    @FXML private TextField usernameField;   // ← champ où on saisis l’email
    @FXML private PasswordField passwordField;
    @FXML private Label messageLabel;


    @FXML
    private void login(ActionEvent event) {
        String email = (usernameField.getText() == null) ? "" : usernameField.getText().trim();
        String password = (passwordField.getText() == null) ? "" : passwordField.getText().trim();

        if (email.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Veuillez remplir tous les champs");
            return;
        }

        final String sql =
                "SELECT idUtilisateur, role,nom,prenom " +
                        "FROM utilisateur " +
                        "WHERE email = ? AND motDePasse = ?";

        try (Connection conn = DatabaseConnexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            stmt.setString(2, password);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int idUser = rs.getInt("idUtilisateur");
                    String role = rs.getString("role");

                    // 1) On enregistre l'utilisateur connecté
                    Session.setCurrentUser(idUser, role);

                    // 2) On ouvre le dashboard
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/fr/ece/hoteldesk/dashboard.fxml"));
                    Parent root = loader.load();

                    Stage stage = (Stage) usernameField.getScene().getWindow();
                    stage.setScene(new Scene(root));
                    stage.show();

                } else {
                    messageLabel.setText("Identifiants incorrects");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Erreur de connexion");
        }
    }
}