package com.exotimo.app.modeles;

import java.util.ArrayList;
import java.util.List;

public class Commande {

    private int id;
    private final int idClient;
    private final double montantPaye;
    private String date;
    private String statut;
    private final List<ArticleCommande> articles = new ArrayList<>();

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

    public void setId(int id) {
        this.id = id;
    }

    public int getIdClient() {
        return idClient;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public String getDate() {
        return date;
    }

    public double getMontantPaye() {
        return montantPaye;
    }

    public void ajouterArticle(ArticleCommande article) {
        articles.add(article);
    }

    public List<ArticleCommande> getArticles() {
        return articles;
    }


    public double calculerTotal() {
        double total = 0;
        for (ArticleCommande article : articles) {
            total += article.getSousTotal();
        }
        return total;
    }
}