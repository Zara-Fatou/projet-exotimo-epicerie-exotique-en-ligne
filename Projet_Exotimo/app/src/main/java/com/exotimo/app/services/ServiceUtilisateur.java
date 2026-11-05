package com.exotimo.app.services;

import android.content.Context;

import com.exotimo.app.base_donnees.DataBaseManager;
import com.exotimo.app.modeles.Utilisateur;
import com.exotimo.app.reseau.ApiClient;
import com.exotimo.app.reseau.Callback;
import com.exotimo.app.utilitaires.GestionnaireSession;

import org.json.JSONObject;

/**
 * Service gérant le profil utilisateur et le solde de points de fidélité.
 * Synchronise les informations générales avec l'API MySQL distante (clients.php)
 * et maintient les points de fidélité dans la base locale (DataBaseManager).
 */
public class ServiceUtilisateur {

    private final DataBaseManager dataBaseManager;
    private final ApiClient apiClient;

    public ServiceUtilisateur(Context context) {
        this.dataBaseManager = DataBaseManager.getInstance(context);
        this.apiClient = ApiClient.getInstance();
    }

    // -----------------------------------------------------------------------
    // Méthodes asynchrones (réseau avec réconciliation et repli local)
    // -----------------------------------------------------------------------

    public void getUtilisateurConnecteAsync(Callback<Utilisateur> callback) {
        Integer id = GestionnaireSession.getIdUtilisateurConnecte();
        if (id == null) {
            if (callback != null) callback.onErreur("Aucun utilisateur connecté");
            return;
        }
        getUtilisateurParIdAsync(id, callback);
    }

    public void getUtilisateurParIdAsync(int id, Callback<Utilisateur> callback) {
        apiClient.get("clients.php?id=" + id, new Callback<String>() {
            @Override
            public void onSucces(String resultat) {
                try {
                    JSONObject json = new JSONObject(resultat);
                    Utilisateur u = new Utilisateur();
                    u.setId(json.optInt("id", id));
                    u.setNom(json.optString("nom", ""));
                    u.setEmail(json.optString("email", ""));
                    u.setTelephone(json.optString("telephone", ""));
                    u.setAdresse(json.optString("adresse", ""));

                    // Réconciliation des points : la colonne n'existant pas côté MySQL,
                    // on récupère le solde courant conservé dans SQLite local.
                    Utilisateur local = dataBaseManager.obtenirUtilisateurParId(id);
                    if (local != null) {
                        u.setPoints(local.getPoints());
                        u.setPassword(local.getPassword());
                    } else {
                        u.setPoints(0);
                    }

                    // Mettre à jour les informations en cache local
                    dataBaseManager.mettreAJourUtilisateur(u);

                    if (callback != null) {
                        callback.onSucces(u);
                    }
                } catch (Exception e) {
                    repliUtilisateurLocal(id, callback);
                }
            }

            @Override
            public void onErreur(String message) {
                repliUtilisateurLocal(id, callback);
            }
        });
    }

    public void modifierUtilisateurAsync(Utilisateur utilisateur, Callback<Boolean> callback) {
        if (utilisateur == null) {
            if (callback != null) callback.onErreur("Utilisateur invalide");
            return;
        }

        try {
            JSONObject corps = new JSONObject();
            corps.put("id", utilisateur.getId());
            corps.put("nom", utilisateur.getNom());
            corps.put("email", utilisateur.getEmail());
            corps.put("telephone", utilisateur.getTelephone());
            corps.put("adresse", utilisateur.getAdresse());

            apiClient.put("clients.php", corps, new Callback<String>() {
                @Override
                public void onSucces(String resultat) {
                    // Mettre également à jour la base locale
                    dataBaseManager.mettreAJourUtilisateur(utilisateur);
                    if (callback != null) {
                        callback.onSucces(true);
                    }
                }

                @Override
                public void onErreur(String message) {
                    // Repli : mise à jour locale
                    boolean okLocal = dataBaseManager.mettreAJourUtilisateur(utilisateur);
                    if (callback != null) {
                        if (okLocal) {
                            callback.onSucces(true);
                        } else {
                            callback.onErreur(message);
                        }
                    }
                }
            });
        } catch (Exception e) {
            boolean ok = dataBaseManager.mettreAJourUtilisateur(utilisateur);
            if (callback != null) {
                callback.onSucces(ok);
            }
        }
    }

    // -----------------------------------------------------------------------
    // Méthodes synchrones (accès immédiat local)
    // -----------------------------------------------------------------------

    public Utilisateur getUtilisateurParId(int id) {
        return dataBaseManager.obtenirUtilisateurParId(id);
    }

    public Utilisateur getUtilisateurParEmail(String email) {
        return dataBaseManager.obtenirUtilisateurParEmail(email);
    }

    public Utilisateur getUtilisateurConnecte() {
        Integer id = GestionnaireSession.getIdUtilisateurConnecte();
        if (id == null) return null;
        return dataBaseManager.obtenirUtilisateurParId(id);
    }

    public boolean modifierUtilisateur(Utilisateur utilisateur) {
        return dataBaseManager.mettreAJourUtilisateur(utilisateur);
    }

    public void crediterPoints(int idUtilisateur, int points) {
        Utilisateur utilisateur = getUtilisateurParId(idUtilisateur);
        if (utilisateur != null) {
            dataBaseManager.mettreAJourPoints(idUtilisateur, utilisateur.getPoints() + points);
        }
    }

    public boolean debiterPoints(int idUtilisateur, int points) {
        Utilisateur utilisateur = getUtilisateurParId(idUtilisateur);
        if (utilisateur != null && utilisateur.getPoints() >= points) {
            return dataBaseManager.mettreAJourPoints(idUtilisateur, utilisateur.getPoints() - points);
        }
        return false;
    }

    // -----------------------------------------------------------------------
    // Repli local
    // -----------------------------------------------------------------------

    private void repliUtilisateurLocal(int id, Callback<Utilisateur> callback) {
        Utilisateur u = dataBaseManager.obtenirUtilisateurParId(id);
        if (callback != null) {
            if (u != null) {
                callback.onSucces(u);
            } else {
                callback.onErreur("Utilisateur introuvable");
            }
        }
    }
}
