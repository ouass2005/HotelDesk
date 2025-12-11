package fr.ece.hoteldesk.model;
import java.util.ArrayList;
public class Client {
    private int idClient;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;

    private ArrayList<Reservation> reservations = new ArrayList<>();

    public Client() {}

    public Client(int idClient, String nom, String prenom, String email, String telephone) {
        this.idClient = idClient;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.telephone = telephone;
    }

    public void reserver(Reservation reservation) {
        reservations.add(reservation);
        System.out.println("Réservation ajoutée pour le client : " + nom + " " + prenom);
    }

    public void consulterReservations() {
        System.out.println("=== Réservations du client " + nom + " " + prenom + " ===");
        if (reservations.isEmpty()) {
            System.out.println("Aucune réservation.");
        } else {
            for (Reservation r : reservations) {
                System.out.println(r);
            }
        }
    }

    public void payerFacture(Facture facture) {
        facture.marquerPayee();
        System.out.println("Le client " + nom + " a payé la facture #" + facture.getIdFacture());
    }

    public int getIdClient() {
        return idClient;
    }

    public void setIdClient(int idClient) {
        this.idClient = idClient;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public ArrayList<Reservation> getReservations() {
        return reservations;
    }

    @Override
    public String toString() {
        return nom + " " + prenom + " (" + email + ")";
    }







}
