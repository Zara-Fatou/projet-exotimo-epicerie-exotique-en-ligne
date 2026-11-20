package com.exotimo.app.services;

import android.content.Context;

import com.exotimo.app.base_donnees.DataBaseManager;
import com.exotimo.app.modeles.Utilisateur;
import com.exotimo.app.reseau.ApiClient;
import com.exotimo.app.reseau.Callback;

import org.json.JSONObject;

/**
 * Service pour gérer la connexion et l'inscription des utilisateurs.
 */
public class ServiceAuthentification {

    private final DataBaseManager dataBaseManager;
    private final ApiClient apiClient;

    public ServiceAuthentification(Context context) {
        this.dataBaseManager = DataBaseManager.getInstance(context);
        this.apiClient = ApiClient.getInstance();
    }

    /**
     * Connecte l'utilisateur via l'API ou la base de données locale.
     */
    public void connecterAsync(String email, String password, Callback<Long> callback) {
        try {
            JSONObject payload = new JSONObject();
            payload.put("action", "login");
            payload.put("email", email);
            payload.put("mot_de_passe", password);
            payload.put("password", password);

            apiClient.post("clients.php?action=login", payload, new Callback<String>() {
                @Override
                public void onSucces(String resultat) {
                    try {
                        JSONObject json = new JSONObject(resultat);
                        long id = -1;
                        if (json.has("id")) {
                            id = json.getLong("id");
                        } else if (json.has("utilisateur") && json.getJSONObject("utilisateur").has("id")) {
                            id = json.getJSONObject("utilisateur").getLong("id");
                        }

                        if (id > 0) {
                            synchroniserUtilisateurLocal(id, email, password, json.optJSONObject("utilisateur"));
                            callback.onSucces(id);
                        } else {
                            connexionLocale(email, password, callback, "Identifiants invalides");
                        }
                    } catch (Exception e) {
                        connexionLocale(email, password, callback, e.getMessage());
                    }
                }

                @Override
                public void onErreur(String message) {
                    connexionLocale(email, password, callback, message);
                }
            });
        } catch (Exception e) {
            connexionLocale(email, password, callback, e.getMessage());
        }
    }

    /**
     * Inscrit un nouvel utilisateur.
     */
    public void inscrireAsync(String nom, String email, String password, Callback<Long> callback) {
        try {
            JSONObject payload = new JSONObject();
            payload.put("nom", nom);
            payload.put("email", email);
            payload.put("mot_de_passe", password);
            payload.put("password", password);

            apiClient.post("clients.php", payload, new Callback<String>() {
                @Override
                public void onSucces(String resultat) {
                    try {
                        JSONObject json = new JSONObject(resultat);
                        long id = json.optLong("id", -1);
                        if (id > 0) {
                            dataBaseManager.insertUser(nom, email, password, "particulier");
                            callback.onSucces(id);
                        } else {
                            inscriptionLocale(nom, email, password, callback, "Échec de l'inscription");
                        }
                    } catch (Exception e) {
                        inscriptionLocale(nom, email, password, callback, e.getMessage());
                    }
                }

                @Override
                public void onErreur(String message) {
                    inscriptionLocale(nom, email, password, callback, message);
                }
            });
        } catch (Exception e) {
            inscriptionLocale(nom, email, password, callback, e.getMessage());
        }
    }

    /**
     * Vérifie si une adresse courriel est déjà utilisée.
     */
    public void emailDejaUtiliseAsync(String email, Callback<Boolean> callback) {
        apiClient.get("clients.php?check_email=" + email, new Callback<String>() {
            @Override
            public void onSucces(String resultat) {
                try {
                    JSONObject json = new JSONObject(resultat);
                    boolean existe = json.optBoolean("existe", false);
                    callback.onSucces(existe || dataBaseManager.checkUserEmail(email));
                } catch (Exception e) {
                    callback.onSucces(dataBaseManager.checkUserEmail(email));
                }
            }

            @Override
            public void onErreur(String message) {
                callback.onSucces(dataBaseManager.checkUserEmail(email));
            }
        });
    }

    public boolean emailDejaUtilise(String email) {
        return dataBaseManager.checkUserEmail(email);
    }

    public long inscrire(String nom, String email, String password) {
        if (dataBaseManager.checkUserEmail(email)) {
            return -1;
        }
        return dataBaseManager.insertUser(nom, email, password, "particulier");
    }

    public long connecter(String email, String password) {
        return dataBaseManager.verifierUtilisateur(email, password);
    }

    private void connexionLocale(String email, String password, Callback<Long> callback, String messageErreur) {
        long localId = dataBaseManager.verifierUtilisateur(email, password);
        if (localId != -1) {
            callback.onSucces(localId);
        } else {
            callback.onErreur(messageErreur != null ? messageErreur : "Email ou mot de passe incorrect");
        }
    }

    private void inscriptionLocale(String nom, String email, String password, Callback<Long> callback, String messageErreur) {
        if (dataBaseManager.checkUserEmail(email)) {
            callback.onErreur("Cette adresse email est déjà utilisée.");
            return;
        }
        long id = dataBaseManager.insertUser(nom, email, password, "particulier");
        if (id != -1) {
            callback.onSucces(id);
        } else {
            callback.onErreur(messageErreur);
        }
    }

    private void synchroniserUtilisateurLocal(long id, String email, String password, JSONObject distant) {
        Utilisateur existant = dataBaseManager.obtenirUtilisateurParEmail(email);
        if (existant == null) {
            String nom = (distant != null) ? distant.optString("nom", "Utilisateur") : "Utilisateur";
            dataBaseManager.insertUser(nom, email, password, "particulier");
        }
    }
}
