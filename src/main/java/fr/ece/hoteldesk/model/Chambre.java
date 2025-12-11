package fr.ece.hoteldesk.model;

public class Chambre {
    private int idChambre;
    private int numero;
    private String type;
    private double prix;
    private String etat;

    public Chambre() {}

    public Chambre(int idChambre, int numero, String type, double prix, String etat) {
        this.idChambre = idChambre;
        this.numero = numero;
        this.type = type;
        this.prix = prix;
        this.etat = etat;
    }

    public boolean estDisponible() {
        return etat.equalsIgnoreCase("Libre");
    }

    public void changerEtat(String nouvelEtat) {
        this.etat = nouvelEtat;
        System.out.println("État de la chambre " + numero + " changé à : " + nouvelEtat);
    }

    public int getIdChambre() {
        return idChambre;
    }

    public void setIdChambre(int idChambre) {
        this.idChambre = idChambre;
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public double getPrix() {
        return prix;
    }

    public void setPrix(double prix) {
        this.prix = prix;
    }

    public String getEtat() {
        return etat;
    }

    public void setEtat(String etat) {
        this.etat = etat;
    }

    @Override
    public String toString() {
        return "Chambre " + numero + " (" + type + ", " + etat + ")";
    }
}
