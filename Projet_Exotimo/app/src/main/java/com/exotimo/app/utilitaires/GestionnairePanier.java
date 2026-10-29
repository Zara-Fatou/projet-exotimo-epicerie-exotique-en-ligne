package com.exotimo.app.utilitaires;

import com.exotimo.app.modeles.ArticleCommande;
import com.exotimo.app.modeles.Produit;
import java.util.ArrayList;
import java.util.List;

import java.util.Objects;

public class GestionnairePanier {
    private static final List<ArticleCommande> articles = new ArrayList<>();

    public static void ajouterProduit(Produit produit, int quantite, String taille) {
        if (produit == null || quantite <= 0) return;

        for (ArticleCommande article : articles) {
            boolean memeProduit = article.getProduit() != null && article.getProduit().getId() == produit.getId();
            boolean memeTaille = Objects.equals(article.getTaille(), taille);
            if (memeProduit && memeTaille) {
                article.setQuantite(article.getQuantite() + quantite);
                return;
            }
        }
        articles.add(new ArticleCommande(produit, quantite, taille));
    }

    public static List<ArticleCommande> getArticles() {
        return articles;
    }
    
    public static void viderPanier() {
        articles.clear();
    }
    
    public static double getTotal() {
        double total = 0;
        for(ArticleCommande article : articles) {
            total += article.getSousTotal();
        }
        return total;
    }
}
