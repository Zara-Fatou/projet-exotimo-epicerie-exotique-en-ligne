package com.exotimo.app.modeles;

public class Commande {

    private final int id;
    private  final  int idClient;
    private final double montantPaye;
    private  String date;
    private final String statut;


    public Commande(int id, int idClient, double montantPaye, String statut, String date) {
        this.id = id;
        this.idClient = idClient;
        this.montantPaye = montantPaye;
        this.statut = statut;
        this.date = date;
    }

    public int getId() {
        return id;
    }

    public int getIdClient() {
        return idClient;
    }

    public String getStatut() {
        return statut;
    }

    public String getDate() {
        return date;
    }

    public double getMontantPaye() {
        return montantPaye;
    }
}
