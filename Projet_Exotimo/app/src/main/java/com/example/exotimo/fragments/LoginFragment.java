package com.example.exotimo.fragments;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.exotimo.R;

/**
 * Écran de connexion. Pour l'instant, valide seulement que les champs
 * ne sont pas vides — la vérification réelle (base de données) sera
 * branchée une fois ServiceAuthentification/GestionnaireBaseDonnees prêts.
 */
public class LoginFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_login, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        EditText champCourriel = view.findViewById(R.id.champ_courriel);
        EditText champMotDePasse = view.findViewById(R.id.champ_mot_de_passe);
        Button boutonSeConnecter = view.findViewById(R.id.btn_se_connecter);
        TextView lienInscription = view.findViewById(R.id.lien_inscription);

        boutonSeConnecter.setOnClickListener(v -> {
            String courriel = champCourriel.getText().toString().trim();
            String motDePasse = champMotDePasse.getText().toString().trim();

            if (TextUtils.isEmpty(courriel) || TextUtils.isEmpty(motDePasse)) {
                Toast.makeText(requireContext(), R.string.erreur_champs_vides, Toast.LENGTH_SHORT).show();
                return;
            }

            // TODO: brancher ServiceAuthentification une fois la base de données prête.
        });

        lienInscription.setOnClickListener(v ->
                getParentFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, new SignUpFragment())
                        .addToBackStack(null)
                        .commit());
    }
}
