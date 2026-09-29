package com.exotimo.app.fragments;

import androidx.fragment.app.Fragment;
import com.exotimo.app.utilitaires.Constantes;
import com.exotimo.app.utilitaires.Validation;

public class SignUpFragment extends Fragment {
    private EditText editTextNom; 

    private EditText editTextEmail;
    private EditText editTextPassword;
    private EditText editTextConfirmPassword;
    private RadioGroup radioGroupTypeUtilisateur;
    private RadioButton radioButtonParticulier;
    private RadioButton radioButtonEntreprise;

    private DatabaseHelper databaseHelper;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        databaseHelper = new DatabaseHelper(getContext());
    }

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_sign_up, container, false);

        editTextNom = root.findViewById(R.id.editTextNom);
        editTextEmail = root.findViewById(R.id.editTextEmail);
        editTextPassword = root.findViewById(R.id.editTextPassword);
        editTextConfirmPassword = root.findViewById(R.id.editTextConfirmPassword);
        radioGroupTypeUtilisateur = root.findViewById(R.id.radioGroupTypeUtilisateur);
        radioButtonParticulier = root.findViewById(R.id.radioButtonParticulier);
        radioButtonEntreprise = root.findViewById(R.id.radioButtonEntreprise);

        Button buttonSignUp = root.findViewById(R.id.buttonSignUp);

        buttonSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nom = editTextNom.getText().toString().trim();
                String email = editTextEmail.getText().toString().trim();
                String password = editTextPassword.getText().toString().trim();
                String confirmPassword = editTextConfirmPassword.getText().toString().trim();

                // Détermination du type d'utilisateur
                String typeUtilisateur = "particulier"; // valeur par défaut
                if (radioGroupTypeUtilisateur.getCheckedRadioButtonId() == R.id.radioButtonEntreprise) {
                    typeUtilisateur = "entreprise";
                }

                // Validation des champs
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

                // Vérification si les mots de passe correspondent
                if (!password.equals(confirmPassword)) {
                    Toast.makeText(getContext(), "Les mots de passe ne correspondent pas", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Vérification si l'email existe déjà
                if (databaseHelper.checkUserEmail(email)) {
                    Toast.makeText(getContext(), "Cet email est déjà utilisé", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Enregistrement de l'utilisateur
                long id = databaseHelper.insertUser(nom, email, password, typeUtilisateur);

                if (id != -1) {
                    // Enregistrement réussi, connexion automatique
                    GestionnaireSession.connecter((int) id);
                    Toast.makeText(getContext(), "Inscription réussie", Toast.LENGTH_SHORT).show();

                    // Redirection vers l'activité principale
                    Intent intent = new Intent(getContext(), MainActivity.class);
                    startActivity(intent);
                    if (getActivity() != null) {
                        getActivity().finish();
                    }
                } else {
                    Toast.makeText(getContext(), "Erreur d'inscription", Toast.LENGTH_SHORT).show();
                }
            }
        });

        return root;
    }
}
