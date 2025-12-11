package fr.ece.hoteldesk.model;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
public class Reservation {
    private int idReservation;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private String statut;
    private double montant;

    private Client client;
    private Chambre chambre;

    public Reservation() {}

    public Reservation(int idReservation, LocalDate dateDebut, LocalDate dateFin, String statut,
                       Client client, Chambre chambre) {
        this.idReservation = idReservation;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.statut = statut;
        this.client = client;
        this.chambre = chambre;
        this.montant = calculerMontant();
    }

    public void confirmer() {
        statut = "Confirmée";
        System.out.println("Réservation confirmée.");
    }

    public void annuler() {
        statut = "Annulée";
        System.out.println("Réservation annulée.");
    }

    public double calculerMontant() {
        long jours = ChronoUnit.DAYS.between(dateDebut, dateFin);
        if (jours <= 0) jours = 1;
        return chambre.getPrix() * jours;
    }

    public int getIdReservation() {
        return idReservation;
    }

    public void setIdReservation(int idReservation) {
        this.idReservation = idReservation;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public double getMontant() {
        return montant;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public Chambre getChambre() {
        return chambre;
    }

    public void setChambre(Chambre chambre) {
        this.chambre = chambre;
    }

    @Override
    public String toString() {
        return "Reservation #" + idReservation + " (" + statut + ")";
    }
}
