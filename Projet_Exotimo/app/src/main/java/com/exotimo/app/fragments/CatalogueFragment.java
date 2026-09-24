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

import com.exotimo.app.R;
import com.exotimo.app.adapters.ProduitAdapter;
import com.exotimo.app.utilitaires.DonneesDemo;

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

        RecyclerView listeProduits = view.findViewById(R.id.liste_produits);
        listeProduits.setLayoutManager(new GridLayoutManager(getContext(), 2));

        // TODO: remplacer par le vrai choix epicerie/restaurant une fois
        // GestionnaireSession en place (pour l'instant on affiche l'épicerie par défaut)
        ProduitAdapter adapter = new ProduitAdapter(DonneesDemo.creerCatalogueEpicerie());
        listeProduits.setAdapter(adapter);
    }
}