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

    private final Context context;
    private final DataBaseManager dataBaseManager;

    public ServiceCommandes(Context context) {
        this.context = context;
        this.dataBaseManager = DataBaseManager.getInstance(context);
    }

    public long passerCommande(int idClient, List<ArticleCommande> articles) {
        return passerCommande(idClient, articles, 5.00);
    }

    public long passerCommande(int idClient, List<ArticleCommande> articles, double fraisLivraison) {
        if (articles == null || articles.isEmpty()) {
            return -1;
        }

        double sousTotal = 0;
        for (ArticleCommande article : articles) {
            sousTotal += article.getSousTotal();
        }

        double total = sousTotal + (sousTotal > 0 ? fraisLivraison : 0.0);

        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.CANADA).format(new Date());
        long idCommande = dataBaseManager.insererCommande(idClient, total, "En attente", date);

        if (idCommande != -1) {
            for (ArticleCommande article : articles) {
                dataBaseManager.insererArticleCommande((int) idCommande,
                        article.getProduit().getId(), article.getQuantite(), article.getTaille());
            }

            // Programme de fidélité : 10 $ = 100 points (10 points par dollar)
            int pointsGagnes = (int) Math.round(sousTotal * 10);
            if (pointsGagnes > 0 && context != null) {
                ServiceUtilisateur serviceUtilisateur = new ServiceUtilisateur(context);
                serviceUtilisateur.crediterPoints(idClient, pointsGagnes);
            }
        }
        return idCommande;
    }

    public List<Commande> getCommandesUtilisateur(int idClient) {
        return dataBaseManager.obtenirCommandesParClient(idClient);
    }
}