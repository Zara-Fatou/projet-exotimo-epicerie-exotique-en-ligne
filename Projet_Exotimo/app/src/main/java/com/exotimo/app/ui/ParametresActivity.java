package com.exotimo.app.ui;

import android.content.SharedPreferences;
import android.os.Bundle;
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
import com.exotimo.app.utilitaires.GestionnaireSession;

/**
 * Écran Paramètres.
 *
 * Deux types de données sont gérés ici :
 *  1. Préférences locales (thème, langue, notifications) — stockées dans SharedPreferences,
 *     appliquées immédiatement sans appel réseau.
 *  2. Profil utilisateur (nom, email, téléphone, mot de passe, adresse) — synchronisé
 *     avec le serveur via clients.php (méthodes GET et PUT).
 */
public class ParametresActivity extends AppCompatActivity {

    // URL de base de l'API
    private static final String API_BASE_URL = "https://exotimodb.free.je/api/";

    // Noms des clés utilisées dans SharedPreferences
    private static final String PREFS_NAME         = "preferences_app";
    private static final String PREF_THEME_SOMBRE  = "theme_sombre";
    private static final String PREF_NOTIFICATIONS = "notifications_actives";
    private static final String PREF_LANGUE        = "langue";

    // Exécuteur pour les appels réseau en arrière-plan (hors thread UI)
    private final ExecutorService executeur = Executors.newSingleThreadExecutor();

    // Champs de l'interface
    private EditText editNom, editEmail, editTelephone, editMotDePasse, editAdresse;
    private Switch switchTheme, switchNotifications;
    private Spinner spinnerLangue;
    private SharedPreferences prefs;

    // Id de l'utilisateur connecté, lu depuis GestionnaireSession
    private int utilisateurId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parametres);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Récupérer l'id de l'utilisateur connecté via GestionnaireSession
        Integer id = GestionnaireSession.getIdUtilisateurConnecte();
        utilisateurId = (id != null) ? id : -1;

        // Rattacher les vues de l'interface
        editNom             = findViewById(R.id.editNom);
        editEmail           = findViewById(R.id.editEmail);
        editTelephone       = findViewById(R.id.editTelephone);
        editMotDePasse      = findViewById(R.id.editMotDePasse);
        editAdresse         = findViewById(R.id.editAdresse);
        switchTheme         = findViewById(R.id.switchTheme);
        switchNotifications = findViewById(R.id.switchNotifications);
        spinnerLangue       = findViewById(R.id.spinnerLangue);
        Button btnEnregistrerProfil = findViewById(R.id.btnEnregistrerProfil);

        configurerPreferences();
        chargerProfil();

        btnEnregistrerProfil.setOnClickListener(v -> enregistrerProfil());
    }

    // -----------------------------------------------------------------------
    // Préférences locales (thème, langue, notifications)
    // -----------------------------------------------------------------------

    private void configurerPreferences() {

        // --- Thème jour / nuit ---
        boolean themeSombre = prefs.getBoolean(PREF_THEME_SOMBRE, false);
        switchTheme.setChecked(themeSombre);
        switchTheme.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(PREF_THEME_SOMBRE, isChecked).apply();
            AppCompatDelegate.setDefaultNightMode(
                    isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
            );
        });

        // --- Notifications ---
        boolean notifs = prefs.getBoolean(PREF_NOTIFICATIONS, true);
        switchNotifications.setChecked(notifs);
        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) ->
                prefs.edit().putBoolean(PREF_NOTIFICATIONS, isChecked).apply()
        );

        // --- Langue ---
        String[] langues = {"Français", "English"};
        String[] codes   = {"fr", "en"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, langues);
        spinnerLangue.setAdapter(adapter);

        // Sélectionner la langue actuellement sauvegardée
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
                    // Le changement de locale prend effet au prochain démarrage de l'app.
                    // Pour un changement immédiat, appliquer la Locale ici et appeler recreate().
                    Toast.makeText(ParametresActivity.this,
                            "Redémarre l'app pour appliquer la langue", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
    }

    // -----------------------------------------------------------------------
    // Profil utilisateur — communication avec clients.php
    // -----------------------------------------------------------------------

    /** Charge le profil du client depuis le serveur et remplit les champs. */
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
                    editNom.setText(client.optString("nom", ""));
                    editEmail.setText(client.optString("email", ""));
                    editTelephone.setText(client.optString("telephone", ""));
                    editAdresse.setText(client.optString("adresse", ""));
                });
            } catch (Exception e) {
                runOnUiThread(() ->
                        Toast.makeText(this,
                                "Impossible de charger le profil : " + e.getMessage(),
                                Toast.LENGTH_LONG).show()
                );
            }
        });
    }

    /** Envoie les modifications du profil au serveur via une requête PUT. */
    private void enregistrerProfil() {
        String nom        = editNom.getText().toString().trim();
        String email      = editEmail.getText().toString().trim();
        String telephone  = editTelephone.getText().toString().trim();
        String motDePasse = editMotDePasse.getText().toString().trim();
        String adresse    = editAdresse.getText().toString().trim();

        // Nom et email sont obligatoires
        if (nom.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Le nom et l'email sont obligatoires", Toast.LENGTH_SHORT).show();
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
                // Le mot de passe n'est inclus que si l'utilisateur en saisit un nouveau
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
                        editMotDePasse.setText(""); // vider le champ mot de passe après sauvegarde
                    } else {
                        Toast.makeText(this, "Erreur : " + reponse, Toast.LENGTH_LONG).show();
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() ->
                        Toast.makeText(this, "Erreur réseau : " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
            }
        });
    }

    // -----------------------------------------------------------------------
    // Utilitaires
    // -----------------------------------------------------------------------

    /**
     * Lit le corps de la réponse HTTP.
     * En cas d'erreur (code >= 400), lit le flux d'erreur plutôt que le flux normal.
     */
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
    protected void onDestroy() {
        super.onDestroy();
        // Arrêter l'exécuteur pour éviter les fuites mémoire
        executeur.shutdown();
    }
}
