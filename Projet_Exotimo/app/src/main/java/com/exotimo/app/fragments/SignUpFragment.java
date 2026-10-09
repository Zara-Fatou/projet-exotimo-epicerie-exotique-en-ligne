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
                String nom = editTextNom.getText().toString().trim();
                String email = editTextEmail.getText().toString().trim();
                String password = editTextPassword.getText().toString().trim();
                String confirmPassword = editTextConfirmPassword.getText().toString().trim();

                String typeUtilisateur = "particulier";

                if (nom.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                    Toast.makeText(getContext(), "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
                    return;
                }

                boolean nomValide = typeUtilisateur.equals("entreprise") ? Validation.estNomEntrepriseValide(nom) : Validation.estNomValide(nom);
                if (!nomValide) {
                    Toast.makeText(getContext(), "Le nom est invalide", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!Validation.estEmailValide(email)) {
                    Toast.makeText(getContext(), "L'email est invalide", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!Validation.estMotDePasseValide(password)) {
                    Toast.makeText(getContext(), "Le mot de passe doit faire entre " +
                            Constantes.LONGUEUR_MIN_MOT_DE_PASSE +
                            " et " + Constantes.LONGUEUR_MAX_MOT_DE_PASSE +
                            " caractères", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!password.equals(confirmPassword)) {
                    Toast.makeText(getContext(), "Les mots de passe ne correspondent pas", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (serviceAuthentification.emailDejaUtilise(email)) {
                    Toast.makeText(getContext(), "Cet email est déjà utilisé", Toast.LENGTH_SHORT).show();
                    return;
                }

                long id = serviceAuthentification.inscrire(nom, email, password);

                if (id != -1) {
                    GestionnaireSession.connecter((int) id);
                    Toast.makeText(getContext(), "Inscription réussie", Toast.LENGTH_SHORT).show();

                    if (getActivity() instanceof com.exotimo.app.ui.MainActivity) {
                        ((com.exotimo.app.ui.MainActivity) getActivity()).updateMenuVisibility();
                    }

                    getParentFragmentManager()
                            .beginTransaction()
                            .replace(R.id.fragment_container, new ChoixServiceFragment())
                            .commit();
                } else {
                    Toast.makeText(getContext(), "Erreur d'inscription", Toast.LENGTH_SHORT).show();
                }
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
        TextView toolbarTitle = getActivity().findViewById(R.id.textView6);
        if (toolbarTitle != null) {
            toolbarTitle.setText(R.string.titre_inscription);
        }
    }
}