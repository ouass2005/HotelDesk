package fr.ece.hoteldesk.database;
import java.sql.Connection;
import java.sql.DriverManager;
public class DatabaseConnexion {
    private static final String URL = "jdbc:mysql://localhost:3306/hoteldesk";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() {
        try {
            Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Connexion réussie à la base de données !");
            return connection;
        } catch (Exception e) {
            System.out.println("Erreur lors de la connexion : " + e.getMessage());
            return null;
        }
    }







}
