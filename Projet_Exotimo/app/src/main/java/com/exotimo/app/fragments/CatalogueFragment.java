package com.exotimo.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.view.animation.AnimationUtils;

import com.exotimo.app.gestes.GestionnaireGestes;

import com.exotimo.app.R;
import com.exotimo.app.ui.MainActivity;
import com.exotimo.app.adapters.ProduitAdapter;
import com.exotimo.app.modeles.Produit;
import com.exotimo.app.reseau.Callback;
import com.exotimo.app.services.ServiceProduits;

import java.util.List;
import com.exotimo.app.utilitaires.GestionnairePanier;
import com.exotimo.app.utilitaires.GestionnaireSession;
import com.exotimo.app.utilitaires.TypeService;

public class CatalogueFragment extends Fragment implements GestionnairePanier.OnPanierChangeListener {

    private TextView badgePanier;
    private Button btnVoirPanier;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_catalogue, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Animation d'entrée de l'écran (fondu + léger glissement vers le haut).
        view.startAnimation(AnimationUtils.loadAnimation(requireContext(), R.anim.apparition));

        RecyclerView listeProduits = view.findViewById(R.id.liste_produits);
        listeProduits.setLayoutManager(new GridLayoutManager(getContext(), 2));

        badgePanier = view.findViewById(R.id.badge_panier);
        btnVoirPanier = view.findViewById(R.id.btn_voir_panier);

        TextView toolbarTitle = getActivity() != null ? getActivity().findViewById(R.id.textView6) : null;
        if (toolbarTitle != null) {
            toolbarTitle.setText(R.string.catalogue);
        }

        ImageButton btnRetour = view.findViewById(R.id.btn_retour_choix);
        if (btnRetour != null) {
            btnRetour.setOnClickListener(v -> {
                if (getActivity() != null) {
                    getActivity().onBackPressed();
                }
            });
        }

        View.OnClickListener allerAuPanier = v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToCart();
            }
        };

        ImageButton btnAllerPanier = view.findViewById(R.id.btn_aller_panier);
        if (btnAllerPanier != null) {
            btnAllerPanier.setOnClickListener(allerAuPanier);
        }
        if (btnVoirPanier != null) {
            btnVoirPanier.setOnClickListener(allerAuPanier);
        }

        TextView tvTitre = view.findViewById(R.id.tv_titre_catalogue);

        ServiceProduits serviceProduits = new ServiceProduits(requireContext());
        TypeService serviceChoisi = GestionnaireSession.getServiceChoisi();
        if (tvTitre != null) {
            tvTitre.setText(serviceChoisi == TypeService.RESTAURANT ? "Catalogue Restaurant" : "Catalogue Épicerie");
        }

        // Chargement immédiat du cache local pour une interface réactive
        List<Produit> produitsInitiaux = (serviceChoisi == TypeService.RESTAURANT)
                ? serviceProduits.obtenirCatalogueRestaurant()
                : serviceProduits.obtenirCatalogueEpicerie();
        listeProduits.setAdapter(new ProduitAdapter(produitsInitiaux));

        // Actualisation asynchrone depuis l'API distante
        serviceProduits.obtenirCatalogueAsync(serviceChoisi, new Callback<List<Produit>>() {
            @Override
            public void onSucces(List<Produit> resultat) {
                if (!isAdded()) return;
                if (resultat != null && !resultat.isEmpty()) {
                    listeProduits.setAdapter(new ProduitAdapter(resultat));
                }
            }

            @Override
            public void onErreur(String message) {
                // Les données locales restent affichées en cas d'erreur réseau
            }
        });

        GestionnaireGestes gestionnaireGestes = new GestionnaireGestes(requireContext(), new GestionnaireGestes.Callback() {
            @Override
            public void onSwipeDroite() {
                if (getActivity() != null) {
                    getActivity().onBackPressed();
                }
            }

            @Override
            public void onSwipeGauche() {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).navigateToCart();
                }
            }
        });

        view.setOnTouchListener((v, event) -> {
            gestionnaireGestes.onTouchEvent(event);
            return true;
        });

        listeProduits.setOnTouchListener((v, event) -> {
            gestionnaireGestes.onTouchEvent(event);
            return false;
        });

        GestionnairePanier.ajouterListener(this);
        mettreAJourCompteurPanier(GestionnairePanier.getNombreArticles());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        GestionnairePanier.retirerListener(this);
    }

    @Override
    public void onPanierChanged(int nombreArticles, double total) {
        if (!isAdded()) return;
        mettreAJourCompteurPanier(nombreArticles);
    }

    private void mettreAJourCompteurPanier(int nombreArticles) {
        if (badgePanier != null) {
            if (nombreArticles > 0) {
                badgePanier.setVisibility(View.VISIBLE);
                badgePanier.setText(String.valueOf(nombreArticles));
            } else {
                badgePanier.setVisibility(View.GONE);
            }
        }
        if (btnVoirPanier != null) {
            if (nombreArticles > 0) {
                btnVoirPanier.setVisibility(View.VISIBLE);
                btnVoirPanier.setText(getString(R.string.voir_le_panier_count, nombreArticles));
            } else {
                btnVoirPanier.setVisibility(View.GONE);
            }
        }
    }
}
