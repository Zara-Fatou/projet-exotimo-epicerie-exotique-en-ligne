package com.exotimo.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.exotimo.app.R;

public class ProduitAdapter extends RecyclerView.Adapter<ProduitAdapter.ProduitViewHolder> {

    @NonNull
    @Override
    public ProduitViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_produit, parent, false);
        return new ProduitViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProduitViewHolder holder, int position) {
        // TODO: Lier les données du produit

    }

    @Override
    public int getItemCount() {
        return 0;
        // TODO: Remplacer par la taille de la liste de produits
    }

    public static class ProduitViewHolder extends RecyclerView.ViewHolder {
        public ProduitViewHolder(@NonNull View itemView) {
            super(itemView);
            // TODO: Initialiser les vues (findViewById)
        }
    }
}
