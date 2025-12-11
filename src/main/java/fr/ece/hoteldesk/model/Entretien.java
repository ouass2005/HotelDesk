package fr.ece.hoteldesk.model;
import java.time.LocalDate;
public class Entretien {
    private int idEntretien;
    private LocalDate dateEntretien;
    private String commentaire;
    private String etat;

    private Chambre chambre;
    private Utilisateur utilisateur;

    public Entretien() {}

    public Entretien(int idEntretien, LocalDate dateEntretien, String commentaire, String etat,
                     Chambre chambre, Utilisateur utilisateur) {
        this.idEntretien = idEntretien;
        this.dateEntretien = dateEntretien;
        this.commentaire = commentaire;
        this.etat = etat;
        this.chambre = chambre;
        this.utilisateur = utilisateur;
    }

    public void marquerCommeFait() {
        this.etat = "Fait";
        System.out.println("Entretien " + idEntretien + " marqué comme fait.");
    }

    public void ajouterCommentaire(String commentaire) {
        this.commentaire = commentaire;
        System.out.println("Commentaire ajouté à l’entretien " + idEntretien);
    }

    public int getIdEntretien() {
        return idEntretien;
    }

    public void setIdEntretien(int idEntretien) {
        this.idEntretien = idEntretien;
    }

    public LocalDate getDateEntretien() {
        return dateEntretien;
    }

    public void setDateEntretien(LocalDate dateEntretien) {
        this.dateEntretien = dateEntretien;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }

    public String getEtat() {
        return etat;
    }

    public void setEtat(String etat) {
        this.etat = etat;
    }

    public Chambre getChambre() {
        return chambre;
    }

    public void setChambre(Chambre chambre) {
        this.chambre = chambre;
    }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }

    @Override
    public String toString() {
        return "Entretien #" + idEntretien + " (" + etat + ")";
    }
}
