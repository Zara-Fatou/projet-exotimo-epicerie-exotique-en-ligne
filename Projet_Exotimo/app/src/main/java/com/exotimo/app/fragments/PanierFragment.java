package com.exotimo.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;

import com.exotimo.app.R;
import com.exotimo.app.adapters.PanierAdapter;
import com.exotimo.app.modeles.ArticleCommande;
import com.exotimo.app.modeles.Utilisateur;
import com.exotimo.app.reseau.Callback;
import com.exotimo.app.services.ServiceCommandes;
import com.exotimo.app.services.ServiceUtilisateur;
import com.exotimo.app.utilitaires.Constantes;
import com.exotimo.app.utilitaires.GestionnairePanier;
import com.exotimo.app.utilitaires.GestionnaireSession;

import java.util.List;
import java.util.Locale;

public class PanierFragment extends Fragment implements PanierAdapter.OnArticleChangeListener {

    private TextView valeurSousTotal;
    private TextView valeurFraisLivraison;
    private TextView valeurEquivalentPoints;
    private TextView valeurTotal;
    private CheckBox checkboxUtiliserPoints;
    private PanierAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_panier, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView toolbarTitle = getActivity().findViewById(R.id.textView6);
        if (toolbarTitle != null) {
            toolbarTitle.setText(R.string.mon_panier);
        }

        RecyclerView listePanier = view.findViewById(R.id.liste_panier);
        valeurSousTotal = view.findViewById(R.id.valeur_sous_total);
        valeurFraisLivraison = view.findViewById(R.id.valeur_frais_livraison);
        valeurEquivalentPoints = view.findViewById(R.id.valeur_equivalent_points);
        valeurTotal = view.findViewById(R.id.valeur_total);
        checkboxUtiliserPoints = view.findViewById(R.id.checkbox_utiliser_points);

        List<ArticleCommande> articles = GestionnairePanier.getArticles();

        listePanier.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new PanierAdapter(articles, this);
        listePanier.setAdapter(adapter);

        if (checkboxUtiliserPoints != null) {
            checkboxUtiliserPoints.setOnCheckedChangeListener((buttonView, isChecked) -> mettreAJourTotaux());
        }

        view.findViewById(R.id.btn_commander).setOnClickListener(v -> {
            if (articles.isEmpty()) {
                Toast.makeText(getContext(), "Votre panier est vide", Toast.LENGTH_SHORT).show();
                return;
            }

            Integer idUtilisateur = GestionnaireSession.getIdUtilisateurConnecte(requireContext());
            if (idUtilisateur == null) {
                Toast.makeText(getContext(), "Vous devez être connecté pour commander", Toast.LENGTH_SHORT).show();
                return;
            }

            final boolean utiliserPoints = checkboxUtiliserPoints != null && checkboxUtiliserPoints.isChecked();

            new AlertDialog.Builder(requireContext())
                    .setTitle("Passez à la caisse")
                    .setMessage("Passez à la caisse.")
                    .setPositiveButton("Oui", (dialog, which) -> {
                        ServiceCommandes serviceCommandes = new ServiceCommandes(requireContext());
                        double sousTotal = GestionnairePanier.getTotal();
                        double frais = (sousTotal > 0) ? 5.00 : 0.00;

                        serviceCommandes.passerCommandeAsync(idUtilisateur, articles, frais, utiliserPoints, new Callback<Long>() {
                            @Override
                            public void onSucces(Long idCommande) {
                                if (!isAdded()) return;
                                if (idCommande != null && idCommande != -1) {
                                    Toast.makeText(getContext(), R.string.commande_validee, Toast.LENGTH_SHORT).show();
                                    GestionnairePanier.viderPanier();
                                    if (checkboxUtiliserPoints != null) {
                                        checkboxUtiliserPoints.setChecked(false);
                                    }
                                    adapter.notifyDataSetChanged();
                                    mettreAJourTotaux();

                                    // Navigation vers le nouvel écran de suivi de commande
                                    if (getParentFragmentManager() != null) {
                                        getParentFragmentManager().beginTransaction()
                                                .replace(R.id.fragment_container, SuiviCommandeFragment.newInstance(idCommande.intValue()))
                                                .addToBackStack(null)
                                                .commit();
                                    }
                                } else {
                                    Toast.makeText(getContext(), R.string.erreur_commande, Toast.LENGTH_SHORT).show();
                                }
                            }

                            @Override
                            public void onErreur(String message) {
                                if (!isAdded()) return;
                                Toast.makeText(getContext(), message != null ? message : getString(R.string.erreur_commande), Toast.LENGTH_SHORT).show();
                            }
                        });
                    })
                    .setNegativeButton("Non", null)
                    .show();
        });

        mettreAJourTotaux();
    }

    @Override
    public void onArticleChanged() {
        mettreAJourTotaux();
    }

    private void mettreAJourTotaux() {
        double sousTotal = GestionnairePanier.getTotal();
        double fraisLivraison = (sousTotal > 0) ? 5.00 : 0.00;
        double montantAvantRabais = sousTotal + fraisLivraison;

        int pointsDisponibles = 0;
        if (getContext() != null) {
            ServiceUtilisateur serviceUtilisateur = new ServiceUtilisateur(getContext());
            Utilisateur user = serviceUtilisateur.getUtilisateurConnecte();
            if (user != null) {
                pointsDisponibles = Math.max(0, user.getPoints());
            }
        }

        double equivalentDollars = pointsDisponibles * Constantes.VALEUR_DOLLAR_PAR_POINT;

        if (checkboxUtiliserPoints != null) {
            boolean peutUtiliser = pointsDisponibles > 0 && montantAvantRabais > 0;
            checkboxUtiliserPoints.setEnabled(peutUtiliser);
            if (!peutUtiliser && checkboxUtiliserPoints.isChecked()) {
                checkboxUtiliserPoints.setChecked(false);
            }
        }

        boolean utiliserPoints = checkboxUtiliserPoints != null && checkboxUtiliserPoints.isChecked();
        double rabais = utiliserPoints ? Math.min(equivalentDollars, montantAvantRabais) : 0.0;
        double total = Math.max(0.0, montantAvantRabais - rabais);

        if (valeurEquivalentPoints != null) {
            if (utiliserPoints && rabais > 0) {
                valeurEquivalentPoints.setText(String.format(Locale.CANADA, "-%.2f $ (%d pts)", rabais, pointsDisponibles));
            } else {
                valeurEquivalentPoints.setText(String.format(Locale.CANADA, "%d pts (%.2f $)", pointsDisponibles, equivalentDollars));
            }
        }

        valeurSousTotal.setText(String.format(Locale.CANADA, "%.2f $", sousTotal));
        valeurFraisLivraison.setText(String.format(Locale.CANADA, "%.2f $", fraisLivraison));
        valeurTotal.setText(String.format(Locale.CANADA, "%.2f $", total));
    }
}
