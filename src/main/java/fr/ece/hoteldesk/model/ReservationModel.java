package fr.ece.hoteldesk.model;

import java.time.LocalDate;

public class ReservationModel {
    private int idReservation;
    private int idClient;
    private int idChambre;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private String statut;
    private String clientNomComplet;
    private String chambreDetails;
    private double montant;

    public ReservationModel() {}
    public ReservationModel(int idReservation,
                            LocalDate dateDebut,
                            LocalDate dateFin,
                            String statut,
                            String clientNomComplet,
                            String chambreDetails,
                            double montant) {
        this.idReservation   = idReservation;
        this.dateDebut       = dateDebut;
        this.dateFin         = dateFin;
        this.statut          = statut;
        this.clientNomComplet= clientNomComplet;
        this.chambreDetails  = chambreDetails;
        this.montant         = montant;
    }
    public ReservationModel(LocalDate dateDebut,
                            LocalDate dateFin,
                            String statut,
                            int idClient,
                            int idChambre) {
        this.dateDebut  = dateDebut;
        this.dateFin    = dateFin;
        this.statut     = statut;
        this.idClient   = idClient;
        this.idChambre  = idChambre;
    }

    public int getIdReservation() { return idReservation; }
    public void setIdReservation(int idReservation) { this.idReservation = idReservation; }

    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }

    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public int getIdClient() { return idClient; }
    public void setIdClient(int idClient) { this.idClient = idClient; }

    public int getIdChambre() { return idChambre; }
    public void setIdChambre(int idChambre) { this.idChambre = idChambre; }

    public String getClientNomComplet() { return clientNomComplet; }
    public void setClientNomComplet(String clientNomComplet) { this.clientNomComplet = clientNomComplet; }

    public String getChambreDetails() { return chambreDetails; }
    public void setChambreDetails(String chambreDetails) { this.chambreDetails = chambreDetails; }

    public double getMontant() { return montant; }
    public void setMontant(double montant) { this.montant = montant; }

    @Override
    public String toString() {
        return "Reservation #" + idReservation + " (" + statut + ")";
    }
}