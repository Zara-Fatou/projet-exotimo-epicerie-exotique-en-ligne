package com.exotimo.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.exotimo.app.R;
import com.exotimo.app.modeles.ArticleCommande;
import com.exotimo.app.modeles.Produit;
import com.exotimo.app.utilitaires.GestionnairePanier;

import java.util.List;
import java.util.Locale;

/**
 * Adapter pour afficher les articles du panier.
 */
public class PanierAdapter extends RecyclerView.Adapter<PanierAdapter.PanierViewHolder> {

    private final List<ArticleCommande> articles;
    private final OnArticleChangeListener listener;

    public interface OnArticleChangeListener {
        void onArticleChanged();
    }

    public PanierAdapter(List<ArticleCommande> articles, OnArticleChangeListener listener) {
        this.articles = articles;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PanierViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_panier, parent, false);
        return new PanierViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PanierViewHolder holder, int position) {
        ArticleCommande article = articles.get(position);
        Produit produit = article.getProduit();

        holder.nomArticle.setText(produit.getNom());
        holder.prixArticle.setText(String.format(Locale.CANADA, "%.2f $", article.getSousTotal()));
        holder.imageArticle.setImageResource(produit.getImageResId());
        holder.quantiteArticle.setText(String.valueOf(article.getQuantite()));

        // Afficher la taille seulement pour les repas
        if (produit.estRepas() && article.getTaille() != null) {
            holder.tailleArticle.setVisibility(View.VISIBLE);
            holder.tailleArticle.setText(holder.itemView.getContext().getString(R.string.taille_format, article.getTaille()));
        } else {
            holder.tailleArticle.setVisibility(View.GONE);
        }

        holder.btnDiminuer.setOnClickListener(v -> {
            int currentPos = holder.getBindingAdapterPosition();
            if (currentPos == RecyclerView.NO_POSITION || currentPos >= articles.size()) return;
            ArticleCommande item = articles.get(currentPos);
            int qte = item.getQuantite();
            if (qte > 1) {
                item.setQuantite(qte - 1);
                notifyItemChanged(currentPos);
                GestionnairePanier.notifierChangement();
                listener.onArticleChanged();
            } else {
                articles.remove(currentPos);
                notifyItemRemoved(currentPos);
                notifyItemRangeChanged(currentPos, articles.size() - currentPos);
                GestionnairePanier.notifierChangement();
                listener.onArticleChanged();
            }
        });

        holder.btnAugmenter.setOnClickListener(v -> {
            int currentPos = holder.getBindingAdapterPosition();
            if (currentPos == RecyclerView.NO_POSITION || currentPos >= articles.size()) return;
            ArticleCommande item = articles.get(currentPos);
            item.setQuantite(item.getQuantite() + 1);
            notifyItemChanged(currentPos);
            GestionnairePanier.notifierChangement();
            listener.onArticleChanged();
        });
    }

    @Override
    public int getItemCount() {
        return articles.size();
    }

    public static class PanierViewHolder extends RecyclerView.ViewHolder {

        ImageView imageArticle;
        TextView nomArticle;
        TextView tailleArticle;
        TextView prixArticle;
        TextView quantiteArticle;
        Button btnDiminuer;
        Button btnAugmenter;

        public PanierViewHolder(@NonNull View itemView) {
            super(itemView);
            imageArticle = itemView.findViewById(R.id.image_article);
            nomArticle = itemView.findViewById(R.id.nom_article);
            tailleArticle = itemView.findViewById(R.id.taille_article);
            prixArticle = itemView.findViewById(R.id.prix_article);
            quantiteArticle = itemView.findViewById(R.id.quantite_article);
            btnDiminuer = itemView.findViewById(R.id.btn_diminuer);
            btnAugmenter = itemView.findViewById(R.id.btn_augmenter);
        }
    }
}
