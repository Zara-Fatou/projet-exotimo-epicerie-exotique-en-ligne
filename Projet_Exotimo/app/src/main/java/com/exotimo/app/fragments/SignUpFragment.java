package com.exotimo.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.widget.TextView;
import androidx.annotation.NonNull;

import androidx.fragment.app.Fragment;
import com.exotimo.app.R;
import com.exotimo.app.reseau.Callback;
import com.exotimo.app.services.ServiceAuthentification;
import com.exotimo.app.utilitaires.Constantes;
import com.exotimo.app.utilitaires.Validation;
import com.exotimo.app.utilitaires.GestionnaireSession;

public class SignUpFragment extends Fragment {
    private EditText editTextNom;

    private EditText editTextEmail;
    private EditText editTextPassword;
    private EditText editTextConfirmPassword;
    private ServiceAuthentification serviceAuthentification;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        serviceAuthentification = new ServiceAuthentification(getContext());
    }

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_signup, container, false);

        editTextNom = root.findViewById(R.id.champ_nom);
        editTextEmail = root.findViewById(R.id.champ_courriel);
        editTextPassword = root.findViewById(R.id.champ_mot_de_passe);
        editTextConfirmPassword = root.findViewById(R.id.champ_confirmer_mot_de_passe);

        Button buttonSignUp = root.findViewById(R.id.btn_s_inscrire);

        buttonSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editTextNom.setError(null);
                editTextEmail.setError(null);
                editTextPassword.setError(null);
                editTextConfirmPassword.setError(null);

                String nom = editTextNom.getText().toString().trim();
                String email = editTextEmail.getText().toString().trim();
                String password = editTextPassword.getText().toString().trim();
                String confirmPassword = editTextConfirmPassword.getText().toString().trim();

                String typeUtilisateur = "particulier";

                if (nom.isEmpty()) {
                    editTextNom.setError("Veuillez entrer votre nom");
                    editTextNom.requestFocus();
                    return;
                }
                if (email.isEmpty()) {
                    editTextEmail.setError("Veuillez entrer votre adresse courriel");
                    editTextEmail.requestFocus();
                    return;
                }
                if (password.isEmpty()) {
                    editTextPassword.setError("Veuillez entrer votre mot de passe");
                    editTextPassword.requestFocus();
                    return;
                }
                if (confirmPassword.isEmpty()) {
                    editTextConfirmPassword.setError("Veuillez confirmer votre mot de passe");
                    editTextConfirmPassword.requestFocus();
                    return;
                }

                boolean nomValide = typeUtilisateur.equals("entreprise") ? Validation.estNomEntrepriseValide(nom) : Validation.estNomValide(nom);
                if (!nomValide) {
                    editTextNom.setError("Le nom doit contenir uniquement des lettres et tirets");
                    editTextNom.requestFocus();
                    Toast.makeText(getContext(), "Le nom est invalide", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!Validation.estEmailValide(email)) {
                    editTextEmail.setError("L'adresse courriel est invalide");
                    editTextEmail.requestFocus();
                    Toast.makeText(getContext(), "L'email est invalide", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!Validation.estMotDePasseValide(password)) {
                    String msg = "Le mot de passe doit faire entre " +
                            Constantes.LONGUEUR_MIN_MOT_DE_PASSE +
                            " et " + Constantes.LONGUEUR_MAX_MOT_DE_PASSE +
                            " caractères";
                    editTextPassword.setError(msg);
                    editTextPassword.requestFocus();
                    Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!password.equals(confirmPassword)) {
                    editTextConfirmPassword.setError("Les mots de passe ne correspondent pas");
                    editTextConfirmPassword.requestFocus();
                    Toast.makeText(getContext(), "Les mots de passe ne correspondent pas", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (serviceAuthentification.emailDejaUtilise(email)) {
                    editTextEmail.setError("Cet email est déjà utilisé");
                    editTextEmail.requestFocus();
                    Toast.makeText(getContext(), "Cet email est déjà utilisé", Toast.LENGTH_SHORT).show();
                    return;
                }

                buttonSignUp.setEnabled(false);
                serviceAuthentification.inscrireAsync(nom, email, password, new Callback<Long>() {
                    @Override
                    public void onSucces(Long id) {
                        if (!isAdded()) return;
                        buttonSignUp.setEnabled(true);
                        if (id != null && id != -1) {
                            GestionnaireSession.connecter(requireContext(), id.intValue());
                            Toast.makeText(getContext(), "Inscription réussie", Toast.LENGTH_SHORT).show();

                            if (getActivity() instanceof com.exotimo.app.ui.MainActivity) {
                                ((com.exotimo.app.ui.MainActivity) getActivity()).updateMenuVisibility();
                            }

                            getParentFragmentManager()
                                    .beginTransaction()
                                    .replace(R.id.fragment_container, new HomeFragment())
                                    .commit();
                        } else {
                            Toast.makeText(getContext(), "Erreur d'inscription", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onErreur(String message) {
                        if (!isAdded()) return;
                        buttonSignUp.setEnabled(true);
                        Toast.makeText(getContext(), message != null ? message : "Erreur d'inscription", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        TextView lienConnexion = root.findViewById(R.id.lien_connexion);
        lienConnexion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getParentFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, new LoginFragment())
                        .addToBackStack(null)
                        .commit();
            }
        });

        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @androidx.annotation.Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TextView toolbarTitle = getActivity() != null ? getActivity().findViewById(R.id.textView6) : null;
        if (toolbarTitle != null) {
            toolbarTitle.setText(R.string.titre_inscription);
        }
    }
}