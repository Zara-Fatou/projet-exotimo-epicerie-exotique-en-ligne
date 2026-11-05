package com.exotimo.app.ui;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MotionEvent;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.exotimo.app.R;
import com.exotimo.app.base_donnees.DataBaseManager;
import com.exotimo.app.gestes.GestionnaireGestes;
import com.exotimo.app.modeles.Utilisateur;
import com.exotimo.app.utilitaires.Constantes;
import com.exotimo.app.utilitaires.GestionnaireSession;
import com.exotimo.app.utilitaires.Validation;

/**
 * Écran Modifier le profil et paramètres de l'application.
 *
 * Permet de mettre à jour le profil (nom, email, téléphone, mot de passe, adresse)
 * et de configurer les préférences locales (thème sombre, notifications, langue).
 */
public class ParametresActivity extends AppCompatActivity {

    // URL de l'API distante
    private static final String API_BASE_URL = "https://exotimodb.free.je/api/";

    // Préférences partagées
    private static final String PREFS_NAME         = "preferences_app";
    private static final String PREF_THEME_SOMBRE  = "theme_sombre";
    private static final String PREF_NOTIFICATIONS = "notifications_actives";
    private static final String PREF_LANGUE        = "langue";

    private final ExecutorService executeur = Executors.newSingleThreadExecutor();

    private EditText editNom, editEmail, editTelephone, editMotDePasse, editAdresse;
    private Switch switchTheme, switchNotifications;
    private Spinner spinnerLangue;
    private SharedPreferences prefs;
    private GestionnaireGestes gestionnaireGestes;

    private int utilisateurId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parametres);

        gestionnaireGestes = new GestionnaireGestes(this, new GestionnaireGestes.Callback() {
            @Override
            public void onSwipeDroite() {
                finish();
            }

            @Override
            public void onSwipeGauche() {
                finish();
            }
        });

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Lecture de la session persistée
        Integer id = GestionnaireSession.getIdUtilisateurConnecte(this);
        utilisateurId = (id != null) ? id : -1;

        if (utilisateurId <= 0) {
            Toast.makeText(this, "Veuillez vous connecter pour modifier votre profil", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        editNom             = findViewById(R.id.editNom);
        editEmail           = findViewById(R.id.editEmail);
        editTelephone       = findViewById(R.id.editTelephone);
        editMotDePasse      = findViewById(R.id.editMotDePasse);
        editAdresse         = findViewById(R.id.editAdresse);
        switchTheme         = findViewById(R.id.switchTheme);
        switchNotifications = findViewById(R.id.switchNotifications);
        spinnerLangue       = findViewById(R.id.spinnerLangue);
        Button btnEnregistrerProfil = findViewById(R.id.btnEnregistrerProfil);

        // Pré-remplissage immédiat depuis la base locale SQLite
        Utilisateur localUser = DataBaseManager.getInstance(this).obtenirUtilisateurParId(utilisateurId);
        if (localUser != null) {
            if (localUser.getNom() != null) editNom.setText(localUser.getNom());
            if (localUser.getEmail() != null) editEmail.setText(localUser.getEmail());
            if (localUser.getTelephone() != null) editTelephone.setText(localUser.getTelephone());
            if (localUser.getAdresse() != null) editAdresse.setText(localUser.getAdresse());
        }

        configurerPreferences();
        chargerProfil();

        btnEnregistrerProfil.setOnClickListener(v -> enregistrerProfil());
    }

    // -----------------------------------------------------------------------
    // Préférences locales
    // -----------------------------------------------------------------------

    private void configurerPreferences() {
        boolean themeSombre = prefs.getBoolean(PREF_THEME_SOMBRE, false);
        switchTheme.setChecked(themeSombre);
        switchTheme.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(PREF_THEME_SOMBRE, isChecked).apply();
            AppCompatDelegate.setDefaultNightMode(
                    isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
            );
        });

        boolean notifs = prefs.getBoolean(PREF_NOTIFICATIONS, true);
        switchNotifications.setChecked(notifs);
        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) ->
                prefs.edit().putBoolean(PREF_NOTIFICATIONS, isChecked).apply()
        );

        String[] langues = {"Français", "English"};
        String[] codes   = {"fr", "en"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, langues);
        spinnerLangue.setAdapter(adapter);

        String codeActuel = prefs.getString(PREF_LANGUE, "fr");
        for (int i = 0; i < codes.length; i++) {
            if (codes[i].equals(codeActuel)) {
                spinnerLangue.setSelection(i);
                break;
            }
        }

        spinnerLangue.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                String nouveauCode = codes[position];
                if (!nouveauCode.equals(prefs.getString(PREF_LANGUE, "fr"))) {
                    prefs.edit().putString(PREF_LANGUE, nouveauCode).apply();
                    Toast.makeText(ParametresActivity.this,
                            "Redémarrez l'application pour appliquer la langue", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
    }

    // -----------------------------------------------------------------------
    // Profil utilisateur (API distante)
    // -----------------------------------------------------------------------

    private void chargerProfil() {
        if (utilisateurId <= 0) return;

        executeur.execute(() -> {
            try {
                URL url = new URL(API_BASE_URL + "clients.php?id=" + utilisateurId);
                HttpURLConnection connexion = (HttpURLConnection) url.openConnection();
                connexion.setRequestMethod("GET");

                String reponse = lireReponse(connexion);
                JSONObject client = new JSONObject(reponse);

                runOnUiThread(() -> {
                    String nom = client.optString("nom", "");
                    String email = client.optString("email", "");
                    String tel = client.optString("telephone", "");
                    String adr = client.optString("adresse", "");

                    editNom.setText(nom);
                    editEmail.setText(email);
                    editTelephone.setText(tel);
                    editAdresse.setText(adr);

                    Utilisateur u = new Utilisateur(utilisateurId, nom, email, "", adr, tel, 0);
                    DataBaseManager.getInstance(ParametresActivity.this).mettreAJourUtilisateur(u);
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    // Les données locales restent affichées en cas d'erreur réseau
                });
            }
        });
    }

    private void enregistrerProfil() {
        String nom        = editNom.getText().toString().trim();
        String email      = editEmail.getText().toString().trim();
        String telephone  = editTelephone.getText().toString().trim();
        String motDePasse = editMotDePasse.getText().toString().trim();
        String adresse    = editAdresse.getText().toString().trim();

        if (nom.isEmpty()) {
            editNom.setError("Le nom est obligatoire");
            editNom.requestFocus();
            return;
        }
        if (!Validation.estNomValide(nom)) {
            editNom.setError("Nom invalide");
            editNom.requestFocus();
            return;
        }

        if (email.isEmpty()) {
            editEmail.setError("L'email est obligatoire");
            editEmail.requestFocus();
            return;
        }
        if (!Validation.estEmailValide(email)) {
            editEmail.setError("Email invalide");
            editEmail.requestFocus();
            return;
        }

        if (!motDePasse.isEmpty() && !Validation.estMotDePasseValide(motDePasse)) {
            editMotDePasse.setError("Le mot de passe doit faire entre "
                    + Constantes.LONGUEUR_MIN_MOT_DE_PASSE + " et "
                    + Constantes.LONGUEUR_MAX_MOT_DE_PASSE + " caractères");
            editMotDePasse.requestFocus();
            return;
        }

        executeur.execute(() -> {
            try {
                JSONObject corps = new JSONObject();
                corps.put("id",        utilisateurId);
                corps.put("nom",       nom);
                corps.put("email",     email);
                corps.put("telephone", telephone);
                corps.put("adresse",   adresse);
                if (!motDePasse.isEmpty()) {
                    corps.put("mot_de_passe", motDePasse);
                }

                URL url = new URL(API_BASE_URL + "clients.php");
                HttpURLConnection connexion = (HttpURLConnection) url.openConnection();
                connexion.setRequestMethod("PUT");
                connexion.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                connexion.setDoOutput(true);

                try (OutputStream os = connexion.getOutputStream()) {
                    os.write(corps.toString().getBytes(StandardCharsets.UTF_8));
                }

                int code       = connexion.getResponseCode();
                String reponse = lireReponse(connexion);

                runOnUiThread(() -> {
                    if (code == 200) {
                        Toast.makeText(this, "Profil enregistré", Toast.LENGTH_SHORT).show();
                        editMotDePasse.setText("");
                        Utilisateur u = new Utilisateur(utilisateurId, nom, email, motDePasse, adresse, telephone, 0);
                        DataBaseManager.getInstance(ParametresActivity.this).mettreAJourUtilisateur(u);
                    } else {
                        Toast.makeText(this, "Erreur : " + reponse, Toast.LENGTH_LONG).show();
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    // Repli local en cas d'absence de réseau
                    Utilisateur u = new Utilisateur(utilisateurId, nom, email, motDePasse, adresse, telephone, 0);
                    DataBaseManager.getInstance(ParametresActivity.this).mettreAJourUtilisateur(u);
                    Toast.makeText(this, "Profil enregistré localement (mode hors ligne)", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private String lireReponse(HttpURLConnection connexion) throws IOException {
        int code = connexion.getResponseCode();
        InputStreamReader flux = new InputStreamReader(
                code >= 400 ? connexion.getErrorStream() : connexion.getInputStream(),
                StandardCharsets.UTF_8
        );
        BufferedReader lecteur = new BufferedReader(flux);
        StringBuilder resultat = new StringBuilder();
        String ligne;
        while ((ligne = lecteur.readLine()) != null) {
            resultat.append(ligne);
        }
        lecteur.close();
        return resultat.toString();
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (gestionnaireGestes != null) {
            gestionnaireGestes.onTouchEvent(ev);
        }
        return super.dispatchTouchEvent(ev);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executeur.shutdown();
    }
}
