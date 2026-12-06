package com.exotimo.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.exotimo.app.R;
import com.exotimo.app.modeles.Commande;

import java.util.List;
import java.util.Locale;

public class CommandeAdapter extends RecyclerView.Adapter<CommandeAdapter.CommandeViewHolder> {

    private final List<Commande> commandes;

    public CommandeAdapter(List<Commande> commandes) {
        this.commandes = commandes;
    }

    @NonNull
    @Override
    public CommandeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_commande, parent, false);
        return new CommandeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CommandeViewHolder holder, int position) {
        Commande commande = commandes.get(position);

        holder.numeroCommande.setText(holder.itemView.getContext().getString(R.string.numero_commande_format, commande.getId()));
        holder.statutCommande.setText(commande.getStatut());
        holder.dateCommande.setText(commande.getDate());

        int nbArticles = commande.getArticles().size();
        int resIdArticles = nbArticles > 1 ? R.string.nb_articles_pluriel : R.string.nb_articles_singulier;
        holder.resumeArticles.setText(holder.itemView.getContext().getString(resIdArticles, nbArticles));
        holder.totalCommande.setText(String.format(Locale.CANADA, "%.2f $", commande.getMontantPaye()));
    }

    @Override
    public int getItemCount() {
        return commandes.size();
    }

    public static class CommandeViewHolder extends RecyclerView.ViewHolder {

        TextView numeroCommande;
        TextView statutCommande;
        TextView dateCommande;
        TextView resumeArticles;
        TextView totalCommande;

        public CommandeViewHolder(@NonNull View itemView) {
            super(itemView);
            numeroCommande = itemView.findViewById(R.id.numero_commande);
            statutCommande = itemView.findViewById(R.id.statut_commande);
            dateCommande = itemView.findViewById(R.id.date_commande);
            resumeArticles = itemView.findViewById(R.id.resume_articles);
            totalCommande = itemView.findViewById(R.id.total_commande);
        }
    }
}