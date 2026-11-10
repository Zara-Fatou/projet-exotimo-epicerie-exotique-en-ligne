package com.exotimo.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.exotimo.app.R;
import com.exotimo.app.modeles.Categorie;

import java.util.ArrayList;
import java.util.List;

public class CategorieAdapter extends RecyclerView.Adapter<CategorieAdapter.CategorieViewHolder> {

    public interface OnCategorieClickListener {
        void onCategorieClick(Categorie categorie);
    }

    private final List<Categorie> categories;
    private final OnCategorieClickListener listener;
    private int positionSelectionnee = RecyclerView.NO_POSITION;

    public CategorieAdapter() {
        this(new ArrayList<>(), null);
    }

    public CategorieAdapter(List<Categorie> categories) {
        this(categories, null);
    }

    public CategorieAdapter(List<Categorie> categories, OnCategorieClickListener listener) {
        this.categories = categories != null ? categories : new ArrayList<>();
        this.listener = listener;
    }

    @NonNull
    @Override
    public CategorieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_categorie, parent, false);
        return new CategorieViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategorieViewHolder holder, int position) {
        Categorie categorie = categories.get(position);
        holder.texteCategorie.setText(categorie.getNom());
        holder.texteCategorie.setSelected(position == positionSelectionnee);

        holder.itemView.setOnClickListener(v -> {
            int posActuelle = holder.getBindingAdapterPosition();
            if (posActuelle == RecyclerView.NO_POSITION || posActuelle >= categories.size()) {
                return;
            }
            int anciennePos = positionSelectionnee;
            positionSelectionnee = posActuelle;
            if (anciennePos != RecyclerView.NO_POSITION) {
                notifyItemChanged(anciennePos);
            }
            notifyItemChanged(positionSelectionnee);

            if (listener != null) {
                listener.onCategorieClick(categories.get(posActuelle));
            }
        });
    }

    @Override
    public int getItemCount() {
        return categories != null ? categories.size() : 0;
    }

    public static class CategorieViewHolder extends RecyclerView.ViewHolder {
        TextView texteCategorie;

        public CategorieViewHolder(@NonNull View itemView) {
            super(itemView);
            texteCategorie = itemView.findViewById(R.id.texte_categorie);
        }
    }
}
