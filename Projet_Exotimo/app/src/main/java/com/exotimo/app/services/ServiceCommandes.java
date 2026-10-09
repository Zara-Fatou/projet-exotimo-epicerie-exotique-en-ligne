package com.exotimo.app.services;

import android.content.Context;

import com.exotimo.app.base_donnees.DataBaseManager;
import com.exotimo.app.modeles.ArticleCommande;
import com.exotimo.app.modeles.Commande;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ServiceCommandes {

    private final DataBaseManager dataBaseManager;

    public ServiceCommandes(Context context) {
        this.dataBaseManager = DataBaseManager.getInstance(context);
    }

    public long passerCommande(int idClient, List<ArticleCommande> articles) {
        if (articles == null || articles.isEmpty()) {
            return -1;
        }

        double total = 0;
        for (ArticleCommande article : articles) {
            total += article.getSousTotal();
        }

        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.CANADA).format(new Date());
        long idCommande = dataBaseManager.insererCommande(idClient, total, "En attente", date);

        if (idCommande != -1) {
            for (ArticleCommande article : articles) {
                dataBaseManager.insererArticleCommande((int) idCommande,
                        article.getProduit().getId(), article.getQuantite(), article.getTaille());
            }
        }
        return idCommande;
    }

    public List<Commande> getCommandesUtilisateur(int idClient) {
        return dataBaseManager.obtenirCommandesParClient(idClient);
    }
}