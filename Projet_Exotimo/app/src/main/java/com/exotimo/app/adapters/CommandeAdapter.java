package com.exotimo.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.exotimo.app.R;

public class CommandeAdapter extends RecyclerView.Adapter<CommandeAdapter.CommandeViewHolder> {

    @NonNull
    @Override
    public CommandeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_commande, parent, false);
        return new CommandeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CommandeViewHolder holder, int position) {
        // TODO: Lier les données de la commande
    }

    @Override
    public int getItemCount() {
        return 0; // TODO: Remplacer par la taille de la liste de commandes
    }

    public static class CommandeViewHolder extends RecyclerView.ViewHolder {
        public CommandeViewHolder(@NonNull View itemView) {
            super(itemView);
            // TODO: Initialiser les vues (findViewById)
        }
    }
}
