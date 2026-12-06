package com.exotimo.app.fragments;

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

import com.exotimo.app.R;
import com.exotimo.app.reseau.Callback;
import com.exotimo.app.services.ServiceAuthentification;
import com.exotimo.app.utilitaires.GestionnaireSession;
import com.exotimo.app.utilitaires.Validation;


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

        TextView toolbarTitle = getActivity() != null ? getActivity().findViewById(R.id.textView6) : null;
        if (toolbarTitle != null) {
            toolbarTitle.setText(R.string.titre_connexion);
        }

        EditText champCourriel = view.findViewById(R.id.champ_courriel);
        EditText champMotDePasse = view.findViewById(R.id.champ_mot_de_passe);
        Button boutonSeConnecter = view.findViewById(R.id.btn_se_connecter);
        TextView lienInscription = view.findViewById(R.id.lien_inscription);

        ServiceAuthentification serviceAuth = new ServiceAuthentification(requireContext());

        boutonSeConnecter.setOnClickListener(v -> {
            champCourriel.setError(null);
            champMotDePasse.setError(null);

            String courriel = champCourriel.getText().toString().trim();
            String motDePasse = champMotDePasse.getText().toString().trim();

            if (TextUtils.isEmpty(courriel)) {
                champCourriel.setError(getString(R.string.erreur_champs_vides));
                champCourriel.requestFocus();
                return;
            }

            if (TextUtils.isEmpty(motDePasse)) {
                champMotDePasse.setError(getString(R.string.erreur_champs_vides));
                champMotDePasse.requestFocus();
                return;
            }

            if (!Validation.estEmailValide(courriel)) {
                champCourriel.setError("Adresse courriel invalide");
                champCourriel.requestFocus();
                return;
            }

            boutonSeConnecter.setEnabled(false);
            serviceAuth.connecterAsync(courriel, motDePasse, new Callback<Long>() {
                @Override
                public void onSucces(Long userId) {
                    if (!isAdded()) return;
                    boutonSeConnecter.setEnabled(true);
                    if (userId != null && userId != -1) {
                        GestionnaireSession.connecter(requireContext(), userId.intValue());
                        Toast.makeText(requireContext(), "Connexion réussie", Toast.LENGTH_SHORT).show();

                        if (getActivity() instanceof com.exotimo.app.ui.MainActivity) {
                            ((com.exotimo.app.ui.MainActivity) getActivity()).updateMenuVisibility();
                        }

                        getParentFragmentManager()
                                .beginTransaction()
                                .replace(R.id.fragment_container, new ChoixServiceFragment())
                                .commit();
                    } else {
                        Toast.makeText(requireContext(), "Email ou mot de passe incorrect", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onErreur(String message) {
                    if (!isAdded()) return;
                    boutonSeConnecter.setEnabled(true);
                    Toast.makeText(requireContext(), message != null ? message : "Email ou mot de passe incorrect", Toast.LENGTH_SHORT).show();
                }
            });
        });

        lienInscription.setOnClickListener(v ->
                getParentFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, new SignUpFragment())
                        .addToBackStack(null)
                        .commit());
    }
}