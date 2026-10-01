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
import com.exotimo.app.modeles.Produit;
import com.exotimo.app.utilitaires.GestionnairePanier;
import android.widget.Toast;

import java.util.List;
import java.util.Locale;

public class ProduitAdapter extends RecyclerView.Adapter<ProduitAdapter.ProduitViewHolder> {

    private final List<Produit> produits;

    public ProduitAdapter(List<Produit> produits) {
        this.produits = produits;
    }

    @NonNull
    @Override
    public ProduitViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_produit, parent, false);
        return new ProduitViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProduitViewHolder holder, int position) {
        Produit produit = produits.get(position);
        holder.nomProduit.setText(produit.getNom());
        holder.prixProduit.setText(String.format(Locale.CANADA, "%.2f $", produit.getPrixBase()));
        holder.imageProduit.setImageResource(produit.getImageResId());
        
        holder.btnAjouterPanier.setOnClickListener(v -> {
            GestionnairePanier.ajouterProduit(produit, 1, "Moyen");
            Toast.makeText(v.getContext(), produit.getNom() + " ajouté au panier", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public int getItemCount() {
        return produits.size();
    }

    public static class ProduitViewHolder extends RecyclerView.ViewHolder {

        ImageView imageProduit;
        TextView nomProduit;
        TextView prixProduit;
        Button btnAjouterPanier;

        public ProduitViewHolder(@NonNull View itemView) {
            super(itemView);
            imageProduit = itemView.findViewById(R.id.image_produit);
            nomProduit = itemView.findViewById(R.id.nom_produit);
            prixProduit = itemView.findViewById(R.id.prix_produit);
            btnAjouterPanier = itemView.findViewById(R.id.btn_ajouter_panier);
        }
    }
}