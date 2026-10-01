package com.exotimo.app.utilitaires;

import com.exotimo.app.modeles.ArticleCommande;
import com.exotimo.app.modeles.Produit;
import java.util.ArrayList;
import java.util.List;

public class GestionnairePanier {
    private static final List<ArticleCommande> articles = new ArrayList<>();

    public static void ajouterProduit(Produit produit, int quantite, String taille) {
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
