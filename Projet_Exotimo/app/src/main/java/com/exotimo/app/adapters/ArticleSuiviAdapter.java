package com.exotimo.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.exotimo.app.R;
import com.exotimo.app.modeles.ArticleCommande;
import com.exotimo.app.modeles.Produit;

import java.util.List;
import java.util.Locale;

/**
 * Adapter pour afficher les articles d'une commande en lecture seule.
 */
public class ArticleSuiviAdapter extends RecyclerView.Adapter<ArticleSuiviAdapter.ArticleSuiviViewHolder> {

    private final List<ArticleCommande> articles;

    public ArticleSuiviAdapter(List<ArticleCommande> articles) {
        this.articles = articles;
    }

    @NonNull
    @Override
    public ArticleSuiviViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_article_suivi, parent, false);
        return new ArticleSuiviViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ArticleSuiviViewHolder holder, int position) {
        ArticleCommande article = articles.get(position);
        Produit produit = article.getProduit();

        if (produit != null) {
            holder.nomArticle.setText(produit.getNom());
            holder.imageArticle.setImageResource(produit.getImageResId());
            if (produit.estRepas() && article.getTaille() != null) {
                holder.tailleArticle.setVisibility(View.VISIBLE);
                holder.tailleArticle.setText(holder.itemView.getContext().getString(R.string.taille_format, article.getTaille()));
            } else {
                holder.tailleArticle.setVisibility(View.GONE);
            }
        } else {
            holder.nomArticle.setText("");
            holder.tailleArticle.setVisibility(View.GONE);
        }

        holder.prixArticle.setText(String.format(Locale.CANADA, "%.2f $", article.getSousTotal()));
        holder.quantiteArticle.setText(holder.itemView.getContext().getString(R.string.quantite_format, article.getQuantite()));
    }

    @Override
    public int getItemCount() {
        return articles.size();
    }

    public static class ArticleSuiviViewHolder extends RecyclerView.ViewHolder {

        ImageView imageArticle;
        TextView nomArticle;
        TextView tailleArticle;
        TextView prixArticle;
        TextView quantiteArticle;

        public ArticleSuiviViewHolder(@NonNull View itemView) {
            super(itemView);
            imageArticle = itemView.findViewById(R.id.image_article_suivi);
            nomArticle = itemView.findViewById(R.id.nom_article_suivi);
            tailleArticle = itemView.findViewById(R.id.taille_article_suivi);
            prixArticle = itemView.findViewById(R.id.prix_article_suivi);
            quantiteArticle = itemView.findViewById(R.id.quantite_article_suivi);
        }
    }
}

