package fr.ece.hoteldesk.model;

public class ChambreModel {

    private int id;        // idChambre
    private int numero;
    private String type;
    private double prix;
    private String etat;

    public ChambreModel(int id, int numero, String type, double prix, String etat) {
        this.id = id;
        this.numero = numero;
        this.type = type;
        this.prix = prix;
        this.etat = etat;
    }

    public ChambreModel(int numero, String type, double prix, String etat) {
        this(0, numero, type, prix, etat);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public double getPrix() { return prix; }
    public void setPrix(double prix) { this.prix = prix; }

    public String getEtat() { return etat; }
    public void setEtat(String etat) { this.etat = etat; }
}