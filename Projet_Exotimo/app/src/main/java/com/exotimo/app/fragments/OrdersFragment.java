package com.exotimo.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import android.widget.TextView;

import com.exotimo.app.R;
import com.exotimo.app.adapters.CommandeAdapter;
import com.exotimo.app.databinding.FragmentOrdersBinding;
import com.exotimo.app.modeles.Commande;
import com.exotimo.app.reseau.Callback;
import com.exotimo.app.services.ServiceCommandes;
import com.exotimo.app.utilitaires.GestionnaireSession;

import java.util.ArrayList;
import java.util.List;

public class OrdersFragment extends Fragment {

    private FragmentOrdersBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentOrdersBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView toolbarTitle = getActivity() != null ? getActivity().findViewById(R.id.textView6) : null;
        if (toolbarTitle != null) {
            toolbarTitle.setText(R.string.mes_commandes);
        }

        binding.listeCommandes.setLayoutManager(new LinearLayoutManager(getContext()));

        Integer idUtilisateur = GestionnaireSession.getIdUtilisateurConnecte(requireContext());
        if (idUtilisateur != null) {
            ServiceCommandes serviceCommandes = new ServiceCommandes(requireContext());
            // Affichage immédiat des commandes en cache local
            List<Commande> commandesLocales = serviceCommandes.getCommandesUtilisateur(idUtilisateur);
            binding.listeCommandes.setAdapter(new CommandeAdapter(commandesLocales));

            // Actualisation asynchrone depuis l'API distante
            serviceCommandes.getCommandesUtilisateurAsync(idUtilisateur, new Callback<List<Commande>>() {
                @Override
                public void onSucces(List<Commande> resultat) {
                    if (!isAdded()) return;
                    if (resultat != null && !resultat.isEmpty()) {
                        binding.listeCommandes.setAdapter(new CommandeAdapter(resultat));
                    }
                }

                @Override
                public void onErreur(String message) {
                    // Maintien des données locales
                }
            });
        } else {
            binding.listeCommandes.setAdapter(new CommandeAdapter(new ArrayList<>()));
        }
    }
}