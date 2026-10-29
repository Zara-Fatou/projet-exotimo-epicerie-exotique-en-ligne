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
        Utilisateur user = service.getUtilisateurConnecte();

        if (user != null) {
            tvNom.setText(user.getNom());
            tvEmail.setText(user.getEmail());
        }

        btnDeconnexion.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).logout();
            }
        });

        btnModifier.setOnClickListener(v -> {
            if (user == null) {
                Toast.makeText(requireContext(), "Aucun utilisateur connecté", Toast.LENGTH_SHORT).show();
                return;
            }

            EditText inputNom = new EditText(requireContext());
            inputNom.setText(user.getNom());
            inputNom.setHint("Nom complet");
            if (user.getNom() != null) {
                inputNom.setSelection(user.getNom().length());
            }

            new AlertDialog.Builder(requireContext())
                    .setTitle(R.string.modifier_profil)
                    .setMessage("Modifier votre nom :")
                    .setView(inputNom)
                    .setPositiveButton("Enregistrer", (dialog, which) -> {
                        String nouveauNom = inputNom.getText().toString().trim();
                        if (Validation.estNomValide(nouveauNom)) {
                            user.setNom(nouveauNom);
                            boolean succes = service.modifierUtilisateur(user);
                            if (succes) {
                                tvNom.setText(nouveauNom);
                                Toast.makeText(requireContext(), "Profil mis à jour !", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(requireContext(), "Erreur lors de la mise à jour", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(requireContext(), "Nom invalide : lettres et traits d'union uniquement", Toast.LENGTH_LONG).show();
                        }
                    })
                    .setNegativeButton("Annuler", null)
                    .show();
        });
    }
}
