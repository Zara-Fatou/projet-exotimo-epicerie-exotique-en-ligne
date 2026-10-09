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

import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;

import com.exotimo.app.R;
import com.exotimo.app.adapters.PanierAdapter;
import com.exotimo.app.modeles.ArticleCommande;
import com.exotimo.app.services.ServiceCommandes;
import com.exotimo.app.utilitaires.GestionnairePanier;
import com.exotimo.app.utilitaires.GestionnaireSession;

import java.util.List;
import java.util.Locale;

public class PanierFragment extends Fragment implements PanierAdapter.OnArticleChangeListener {

    private TextView valeurSousTotal;
    private TextView valeurFraisLivraison;
    private TextView valeurTotal;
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
        valeurTotal = view.findViewById(R.id.valeur_total);

        List<ArticleCommande> articles = GestionnairePanier.getArticles();

        listePanier.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new PanierAdapter(articles, this);
        listePanier.setAdapter(adapter);

        view.findViewById(R.id.btn_commander).setOnClickListener(v -> {
            if (articles.isEmpty()) {
                Toast.makeText(getContext(), "Votre panier est vide", Toast.LENGTH_SHORT).show();
                return;
            }

            Integer idUtilisateur = GestionnaireSession.getIdUtilisateurConnecte();
            if (idUtilisateur == null) {
                Toast.makeText(getContext(), "Vous devez être connecté pour commander", Toast.LENGTH_SHORT).show();
                return;
            }

            new AlertDialog.Builder(requireContext())
                    .setTitle("Passez à la caisse")
                    .setMessage("Voulez-vous vraiment valider cette commande ?")
                    .setPositiveButton("Oui", (dialog, which) -> {
                        ServiceCommandes serviceCommandes = new ServiceCommandes(requireContext());
                        long idCommande = serviceCommandes.passerCommande(idUtilisateur, articles);

                        if (idCommande != -1) {
                            Toast.makeText(getContext(), "Commande validée !", Toast.LENGTH_SHORT).show();
                            GestionnairePanier.viderPanier();
                            adapter.notifyDataSetChanged();
                            mettreAJourTotaux();
                        } else {
                            Toast.makeText(getContext(), "Erreur lors de la commande", Toast.LENGTH_SHORT).show();
                        }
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
        double total = sousTotal + fraisLivraison;

        valeurSousTotal.setText(String.format(Locale.CANADA, "%.2f $", sousTotal));
        valeurFraisLivraison.setText(String.format(Locale.CANADA, "%.2f $", fraisLivraison));
        valeurTotal.setText(String.format(Locale.CANADA, "%.2f $", total));
    }
}