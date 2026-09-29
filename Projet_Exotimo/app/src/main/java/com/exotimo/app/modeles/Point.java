package com.exotimo.app.modeles;

public class Point {
    private int id;
    private int utilisateurId;
    private int quantite;
    private String date;

    public Point(int id, int utilisateurId, int quantite, String date) {
        this.id = id;
        this.utilisateurId = utilisateurId;
        this.quantite = quantite;
        this.date = date;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUtilisateurId() { return utilisateurId; }
    public void setUtilisateurId(int utilisateurId) { this.utilisateurId = utilisateurId; }
    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
}
