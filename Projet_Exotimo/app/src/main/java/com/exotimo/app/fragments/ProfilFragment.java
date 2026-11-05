package com.exotimo.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;

import com.exotimo.app.R;
import com.exotimo.app.modeles.Utilisateur;
import com.exotimo.app.reseau.Callback;
import com.exotimo.app.services.ServiceUtilisateur;
import com.exotimo.app.ui.MainActivity;

import android.widget.EditText;
import androidx.appcompat.app.AlertDialog;
import com.exotimo.app.utilitaires.Validation;

public class ProfilFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profil, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TextView toolbarTitle = getActivity().findViewById(R.id.textView6);
        if (toolbarTitle != null) {
            toolbarTitle.setText(R.string.profil);
        }

        TextView tvNom = view.findViewById(R.id.nom_profil);
        TextView tvEmail = view.findViewById(R.id.courriel_profil);
        Button btnDeconnexion = view.findViewById(R.id.btn_deconnexion_profil);
        Button btnModifier = view.findViewById(R.id.btn_modifier_profil);

        ServiceUtilisateur service = new ServiceUtilisateur(requireContext());
        final Utilisateur[] userHolder = new Utilisateur[]{ service.getUtilisateurConnecte() };

        if (userHolder[0] != null) {
            tvNom.setText(userHolder[0].getNom());
            tvEmail.setText(userHolder[0].getEmail());
        }

        // Rafraîchir depuis le serveur
        service.getUtilisateurConnecteAsync(new Callback<Utilisateur>() {
            @Override
            public void onSucces(Utilisateur distant) {
                if (!isAdded()) return;
                if (distant != null) {
                    userHolder[0] = distant;
                    tvNom.setText(distant.getNom());
                    tvEmail.setText(distant.getEmail());
                }
            }

            @Override
            public void onErreur(String message) {
                // Maintenir l'affichage local
            }
        });

        btnDeconnexion.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).logout();
            }
        });

        btnModifier.setOnClickListener(v -> {
            startActivity(new android.content.Intent(requireContext(), com.exotimo.app.ui.ParametresActivity.class));
        });
    }
}
