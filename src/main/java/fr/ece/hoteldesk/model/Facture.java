package fr.ece.hoteldesk.model;
import java.time.LocalDate;
public class Facture {
    private int idFacture;
    private double montant;
    private LocalDate dateFacture;
    private String statut;

    private Reservation reservation;

    public Facture() {}

    public Facture(int idFacture, Reservation reservation) {
        this.idFacture = idFacture;
        this.reservation = reservation;
        this.montant = reservation.getMontant();
        this.dateFacture = LocalDate.now();
        this.statut = "Non payée";
    }

    public void marquerPayee() {
        statut = "Payée";
        System.out.println("Facture #" + idFacture + " payée.");
    }

    public void afficherFacture() {
        System.out.println("=== Facture #" + idFacture + " ===");
        System.out.println("Date : " + dateFacture);
        System.out.println("Montant : " + montant + "€");
        System.out.println("Statut : " + statut);
        System.out.println("Client : " + reservation.getClient().getNom());
    }

    public int getIdFacture() {
        return idFacture;
    }

    public void setIdFacture(int idFacture) {
        this.idFacture = idFacture;
    }

    public double getMontant() {
        return montant;
    }

    public void setMontant(double montant) {
        this.montant = montant;
    }

    public LocalDate getDateFacture() {
        return dateFacture;
    }

    public void setDateFacture(LocalDate dateFacture) {
        this.dateFacture = dateFacture;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public Reservation getReservation() {
        return reservation;
    }

    public void setReservation(Reservation reservation) {
        this.reservation = reservation;
    }

    @Override
    public String toString() {
        return "Facture #" + idFacture + " (" + statut + ")";
    }
}
