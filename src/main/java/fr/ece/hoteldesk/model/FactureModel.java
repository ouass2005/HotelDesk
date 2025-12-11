package fr.ece.hoteldesk.model;

import javafx.beans.property.*;

public class FactureModel {

    private int idFacture;
    private StringProperty date;
    private DoubleProperty montant;
    private StringProperty statut;
    private StringProperty reservationInfo;
    private StringProperty utilisateur;

    public FactureModel(int idFacture, String date, double montant, String statut,
                        String reservationInfo, String utilisateur) {

        this.idFacture = idFacture;
        this.date = new SimpleStringProperty(date);
        this.montant = new SimpleDoubleProperty(montant);
        this.statut = new SimpleStringProperty(statut);
        this.reservationInfo = new SimpleStringProperty(reservationInfo);
        this.utilisateur = new SimpleStringProperty(utilisateur);
    }

    public int getIdFacture() { return idFacture; }
    public StringProperty dateProperty() { return date; }
    public DoubleProperty montantProperty() { return montant; }
    public StringProperty statutProperty() { return statut; }
    public StringProperty reservationInfoProperty() { return reservationInfo; }
    public StringProperty utilisateurProperty() { return utilisateur; }
}