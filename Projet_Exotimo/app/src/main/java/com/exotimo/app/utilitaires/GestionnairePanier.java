package com.exotimo.app.utilitaires;

import com.exotimo.app.modeles.ArticleCommande;
import com.exotimo.app.modeles.Produit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Gère les articles ajoutés au panier et le calcul du total.
 */
public class GestionnairePanier {

    public interface OnPanierChangeListener {
        void onPanierChanged(int nombreArticles, double total);
    }

    private static final List<ArticleCommande> articles = new ArrayList<>();
    private static final List<OnPanierChangeListener> listeners = new ArrayList<>();

    public static void ajouterListener(OnPanierChangeListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public static void retirerListener(OnPanierChangeListener listener) {
        listeners.remove(listener);
    }

    public static void notifierChangement() {
        int nb = getNombreArticles();
        double tot = getTotal();
        for (OnPanierChangeListener l : new ArrayList<>(listeners)) {
            l.onPanierChanged(nb, tot);
        }
    }

    public static void ajouterProduit(Produit produit, int quantite, String taille) {
        if (produit == null || quantite <= 0) return;

        for (ArticleCommande article : articles) {
            boolean memeProduit = article.getProduit() != null && article.getProduit().getId() == produit.getId();
            boolean memeTaille = Objects.equals(article.getTaille(), taille);
            if (memeProduit && memeTaille) {
                article.setQuantite(article.getQuantite() + quantite);
                notifierChangement();
                return;
            }
        }
        articles.add(new ArticleCommande(produit, quantite, taille));
        notifierChangement();
    }

    public static List<ArticleCommande> getArticles() {
        return articles;
    }

    public static int getNombreArticles() {
        int nombre = 0;
        for (ArticleCommande article : articles) {
            nombre += article.getQuantite();
        }
        return nombre;
    }

    public static void viderPanier() {
        articles.clear();
        notifierChangement();
    }

    public static double getTotal() {
        double total = 0;
        for (ArticleCommande article : articles) {
            total += article.getSousTotal();
        }
        return total;
    }
}
