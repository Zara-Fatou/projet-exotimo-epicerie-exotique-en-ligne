package com.exotimo.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.exotimo.app.R;
import com.exotimo.app.databinding.FragmentOrdersBinding;
import com.exotimo.app.modeles.Commande;
import com.exotimo.app.adapters.CommandeAdapter;
import com.exotimo.app.utilitaires.GestionnaireSession;
import com.exotimo.app.utilitaires.TypeService;

import java.util.List;

public class OrdersFragment extends Fragment {

    private FragmentOrdersBinding binding;
    private List<Commande> commandes;
    private CommandeAdapter adapter;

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
        binding.listeCommandes.setLayoutManager(new LinearLayoutManager(getContext()));
    }
}
