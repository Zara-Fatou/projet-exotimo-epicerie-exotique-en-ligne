package com.exotimo.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.exotimo.app.R;

public class CategorieAdapter extends RecyclerView.Adapter<CategorieAdapter.CategorieViewHolder> {



    @NonNull
    @Override
    public CategorieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_categorie, parent, false);
        return new CategorieViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategorieViewHolder holder, int position) {
        // TODO: Lier les données de la catégorie
    }

    @Override
    public int getItemCount() {
        return 0; 
        // TODO: Remplacer par la taille de la liste de catégories
    }

    public static class CategorieViewHolder extends RecyclerView.ViewHolder {
        public CategorieViewHolder(@NonNull View itemView) {
            super(itemView);
            // TODO: Initialiser les vues (findViewById)
        }
    }
}
