package fr.ece.hoteldesk.model;

import java.time.LocalDate;

public class EntretienModel {

    private int idEntretien;
    private LocalDate date;
    private String etatChambre;
    private String commentaire;

    private String chambreDetails;         // DOIT être 5e paramètre
    private String utilisateurNomComplet;  // DOIT être 6e paramètre

    public EntretienModel(int idEntretien,
                          LocalDate date,
                          String etatChambre,
                          String commentaire,
                          String chambreDetails,
                          String utilisateurNomComplet) {
        this.idEntretien = idEntretien;
        this.date = date;
        this.etatChambre = etatChambre;
        this.commentaire = commentaire;
        this.chambreDetails = chambreDetails;
        this.utilisateurNomComplet = utilisateurNomComplet;
    }

    public int getIdEntretien() { return idEntretien; }
    public LocalDate getDate() { return date; }
    public String getEtatChambre() { return etatChambre; }
    public String getCommentaire() { return commentaire; }

    public String getChambreDetails() { return chambreDetails; }
    public String getUtilisateurNomComplet() { return utilisateurNomComplet; }

    public void setDate(LocalDate date) { this.date = date; }
    public void setEtatChambre(String etatChambre) { this.etatChambre = etatChambre; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
    public void setChambreDetails(String chambreDetails) { this.chambreDetails = chambreDetails; }
    public void setUtilisateurNomComplet(String utilisateurNomComplet) { this.utilisateurNomComplet = utilisateurNomComplet; }
}