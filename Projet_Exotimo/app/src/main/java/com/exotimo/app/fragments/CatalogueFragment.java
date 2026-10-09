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
import android.widget.ImageButton;
import android.widget.TextView;
import android.view.MotionEvent;
import android.view.animation.AnimationUtils;

import com.exotimo.app.gestes.GestionnaireGestes;

import com.exotimo.app.R;
import com.exotimo.app.ui.MainActivity;
import com.exotimo.app.adapters.ProduitAdapter;
import com.exotimo.app.services.ServiceProduits;
import com.exotimo.app.utilitaires.GestionnaireSession;
import com.exotimo.app.utilitaires.TypeService;

public class CatalogueFragment extends Fragment {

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

        TextView toolbarTitle = getActivity().findViewById(R.id.textView6);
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

        ImageButton btnAllerPanier = view.findViewById(R.id.btn_aller_panier);
        if (btnAllerPanier != null) {
            btnAllerPanier.setOnClickListener(v -> {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).navigateToCart();
                }
            });
        }

        TextView tvTitre = view.findViewById(R.id.tv_titre_catalogue);

        ServiceProduits serviceProduits = new ServiceProduits(requireContext());
        ProduitAdapter adapter;
        if (GestionnaireSession.getServiceChoisi() == TypeService.RESTAURANT) {
            if (tvTitre != null) tvTitre.setText("Catalogue Restaurant");
            adapter = new ProduitAdapter(serviceProduits.obtenirCatalogueRestaurant());
        } else {
            if (tvTitre != null) tvTitre.setText("Catalogue Épicerie");
            adapter = new ProduitAdapter(serviceProduits.obtenirCatalogueEpicerie());
        }
        listeProduits.setAdapter(adapter);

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
    }
}