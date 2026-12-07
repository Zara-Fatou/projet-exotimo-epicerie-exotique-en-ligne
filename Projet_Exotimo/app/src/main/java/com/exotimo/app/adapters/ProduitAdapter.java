package com.exotimo.app.adapters;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.exotimo.app.R;
import com.exotimo.app.gestes.GestionnaireGestes;
import com.exotimo.app.modeles.Produit;
import com.exotimo.app.modeles.Repas;
import com.exotimo.app.utilitaires.GestionnairePanier;

import java.util.List;
import java.util.Locale;

/**
 * Adapter pour afficher la liste des produits dans le catalogue.
 */
public class ProduitAdapter extends RecyclerView.Adapter<ProduitAdapter.ProduitViewHolder> {

    private static final String TAILLE_PAR_DEFAUT = "Moyen";

    private final List<Produit> produits;
    private final String[] taillesSelectionnees;
    private final boolean[] zoomActif;

    public ProduitAdapter(List<Produit> produits) {
        this.produits = produits;
        this.taillesSelectionnees = new String[produits.size()];
        this.zoomActif = new boolean[produits.size()];
        for (int i = 0; i < taillesSelectionnees.length; i++) {
            taillesSelectionnees[i] = TAILLE_PAR_DEFAUT;
        }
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
        holder.imageProduit.setImageResource(produit.getImageResId());

        holder.imageProduit.clearAnimation();
        float echelle = zoomActif[position] ? 1.3f : 1.0f;
        holder.imageProduit.setScaleX(echelle);
        holder.imageProduit.setScaleY(echelle);

        if (produit.estRepas()) {
            String description = produit.getDescription();
            if (description != null && !description.isEmpty()) {
                holder.descriptionProduit.setVisibility(View.VISIBLE);
                holder.descriptionProduit.setText(description);
                View.OnClickListener afficherDetailRepas = v -> {
                    int posActuelle = holder.getBindingAdapterPosition();
                    if (posActuelle == RecyclerView.NO_POSITION || posActuelle >= produits.size()) return;
                    Produit plat = produits.get(posActuelle);
                    StringBuilder details = new StringBuilder(plat.getDescription());
                    if (plat instanceof Repas) {
                        int temps = ((Repas) plat).getTempsPreparationMinutes();
                        details.append("\n\n")
                                .append(v.getContext().getString(R.string.temps_preparation_format, temps));
                    }
                    new AlertDialog.Builder(v.getContext())
                            .setTitle(plat.getNom())
                            .setMessage(details.toString())
                            .setPositiveButton(R.string.fermer, null)
                            .show();
                };
                holder.descriptionProduit.setOnClickListener(afficherDetailRepas);
                holder.nomProduit.setOnClickListener(afficherDetailRepas);
            } else {
                holder.descriptionProduit.setVisibility(View.GONE);
                holder.descriptionProduit.setOnClickListener(null);
                holder.nomProduit.setOnClickListener(null);
            }

            holder.ligneTaille.setVisibility(View.VISIBLE);
            afficherPrixEtSelection(holder, produit, taillesSelectionnees[position]);

            View.OnClickListener choisirTaille = v -> {
                int posActuelle = holder.getBindingAdapterPosition();
                if (posActuelle == RecyclerView.NO_POSITION || posActuelle >= produits.size()) return;
                String taille;
                if (v.getId() == R.id.btn_taille_petit) {
                    taille = "Petit";
                } else if (v.getId() == R.id.btn_taille_grand) {
                    taille = "Grand";
                } else {
                    taille = "Moyen";
                }
                taillesSelectionnees[posActuelle] = taille;
                afficherPrixEtSelection(holder, produits.get(posActuelle), taille);
            };
            holder.btnTaillePetit.setOnClickListener(choisirTaille);
            holder.btnTailleMoyen.setOnClickListener(choisirTaille);
            holder.btnTailleGrand.setOnClickListener(choisirTaille);
        } else {
            holder.descriptionProduit.setVisibility(View.GONE);
            holder.descriptionProduit.setOnClickListener(null);
            holder.nomProduit.setOnClickListener(null);
            holder.ligneTaille.setVisibility(View.GONE);
            holder.prixProduit.setText(String.format(Locale.CANADA, "%.2f $", produit.getPrixBase()));
        }

        holder.btnAjouterPanier.setOnClickListener(v -> {
            int posActuelle = holder.getBindingAdapterPosition();
            if (posActuelle == RecyclerView.NO_POSITION || posActuelle >= produits.size()) return;
            Produit prodActuel = produits.get(posActuelle);
            String taille = prodActuel.estRepas() ? taillesSelectionnees[posActuelle] : null;
            GestionnairePanier.ajouterProduit(prodActuel, 1, taille);

            String message = prodActuel.estRepas()
                    ? prodActuel.getNom() + " (" + taille + ") ajouté au panier"
                    : prodActuel.getNom() + " ajouté au panier";
            Toast.makeText(v.getContext(), message, Toast.LENGTH_SHORT).show();
        });

        // Double-tap sur l'image pour zoomer ou dézoomer
        GestionnaireGestes gestionnaireGestes = new GestionnaireGestes(
                holder.imageProduit.getContext(),
                new GestionnaireGestes.Callback() {
                    @Override
                    public void onDoubleTap() {
                        int posActuelle = holder.getBindingAdapterPosition();
                        if (posActuelle == RecyclerView.NO_POSITION || posActuelle >= zoomActif.length) return;
                        boolean zoomer = !zoomActif[posActuelle];
                        zoomActif[posActuelle] = zoomer;
                        int animation = zoomer ? R.anim.zoom_in : R.anim.zoom_out;
                        holder.imageProduit.startAnimation(
                                AnimationUtils.loadAnimation(holder.imageProduit.getContext(), animation));
                    }
                });
        holder.imageProduit.setOnTouchListener((v, event) -> gestionnaireGestes.onTouchEvent(event));
    }

    /** Met à jour le prix affiché et l'apparence des 3 boutons de taille selon la sélection. */
    private void afficherPrixEtSelection(ProduitViewHolder holder, Produit produit, String tailleSelectionnee) {
        double prix = produit.getPrixParTaille(tailleSelectionnee);
        holder.prixProduit.setText(String.format(Locale.CANADA, "%.2f $", prix));

        mettreAJourApparenceBouton(holder.btnTaillePetit, "Petit".equals(tailleSelectionnee));
        mettreAJourApparenceBouton(holder.btnTailleMoyen, "Moyen".equals(tailleSelectionnee));
        mettreAJourApparenceBouton(holder.btnTailleGrand, "Grand".equals(tailleSelectionnee));
    }

    private void mettreAJourApparenceBouton(Button bouton, boolean selectionne) {
        if (selectionne) {
            bouton.setBackgroundResource(R.drawable.bg_bouton_vert);
            bouton.setTextColor(ContextCompat.getColor(bouton.getContext(), R.color.creme_ivoire));
        } else {
            bouton.setBackgroundResource(R.drawable.bg_bouton_contour);
            bouton.setTextColor(ContextCompat.getColor(bouton.getContext(), R.color.vert_foret));
        }
    }

    @Override
    public int getItemCount() {
        return produits.size();
    }

    public static class ProduitViewHolder extends RecyclerView.ViewHolder {

        ImageView imageProduit;
        TextView nomProduit;
        TextView descriptionProduit;
        TextView prixProduit;
        Button btnAjouterPanier;
        View ligneTaille;
        Button btnTaillePetit;
        Button btnTailleMoyen;
        Button btnTailleGrand;

        public ProduitViewHolder(@NonNull View itemView) {
            super(itemView);
            imageProduit = itemView.findViewById(R.id.image_produit);
            nomProduit = itemView.findViewById(R.id.nom_produit);
            descriptionProduit = itemView.findViewById(R.id.description_produit);
            prixProduit = itemView.findViewById(R.id.prix_produit);
            btnAjouterPanier = itemView.findViewById(R.id.btn_ajouter_panier);
            ligneTaille = itemView.findViewById(R.id.ligne_taille);
            btnTaillePetit = itemView.findViewById(R.id.btn_taille_petit);
            btnTailleMoyen = itemView.findViewById(R.id.btn_taille_moyen);
            btnTailleGrand = itemView.findViewById(R.id.btn_taille_grand);
        }
    }
}
