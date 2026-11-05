package com.exotimo.app.utilitaires;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Gestion de la session utilisateur avec persistance dans SharedPreferences.
 */
public class GestionnaireSession {

    private static Integer idUtilisateurConnecte = null;
    private static TypeService serviceChoisi = TypeService.EPICERIE;

    /**
     * Initialise la session depuis les SharedPreferences si l'application vient d'être lancée.
     */
    public static void initialiser(Context context) {
        if (context == null || idUtilisateurConnecte != null) {
            return;
        }
        SharedPreferences prefs = context.getSharedPreferences(Constantes.PREFS_NOM, Context.MODE_PRIVATE);
        int id = prefs.getInt(Constantes.CLE_UTILISATEUR_ID, -1);
        if (id <= 0) {
            SharedPreferences prefsSession = context.getSharedPreferences("session", Context.MODE_PRIVATE);
            id = prefsSession.getInt(Constantes.CLE_UTILISATEUR_ID, -1);
        }
        if (id > 0) {
            idUtilisateurConnecte = id;
        }
    }

    public static boolean estConnecte() {
        return idUtilisateurConnecte != null && idUtilisateurConnecte > 0;
    }

    public static boolean estConnecte(Context context) {
        if (estConnecte()) {
            return true;
        }
        return getIdUtilisateurConnecte(context) != null;
    }

    public static Integer getIdUtilisateurConnecte() {
        return idUtilisateurConnecte;
    }

    public static Integer getIdUtilisateurConnecte(Context context) {
        if (idUtilisateurConnecte != null && idUtilisateurConnecte > 0) {
            return idUtilisateurConnecte;
        }
        if (context != null) {
            SharedPreferences prefs = context.getSharedPreferences(Constantes.PREFS_NOM, Context.MODE_PRIVATE);
            int id = prefs.getInt(Constantes.CLE_UTILISATEUR_ID, -1);
            if (id <= 0) {
                SharedPreferences prefsSession = context.getSharedPreferences("session", Context.MODE_PRIVATE);
                id = prefsSession.getInt(Constantes.CLE_UTILISATEUR_ID, -1);
            }
            if (id > 0) {
                idUtilisateurConnecte = id;
                return id;
            }
        }
        return null;
    }

    public static void connecter(int idUtilisateur) {
        idUtilisateurConnecte = idUtilisateur;
    }

    public static void connecter(Context context, int idUtilisateur) {
        idUtilisateurConnecte = idUtilisateur;
        if (context != null) {
            SharedPreferences prefs = context.getSharedPreferences(Constantes.PREFS_NOM, Context.MODE_PRIVATE);
            prefs.edit()
                    .putInt(Constantes.CLE_UTILISATEUR_ID, idUtilisateur)
                    .putBoolean(Constantes.CLE_UTILISATEUR_CONNECTE, true)
                    .apply();

            SharedPreferences prefsSession = context.getSharedPreferences("session", Context.MODE_PRIVATE);
            prefsSession.edit()
                    .putInt(Constantes.CLE_UTILISATEUR_ID, idUtilisateur)
                    .putBoolean(Constantes.CLE_UTILISATEUR_CONNECTE, true)
                    .apply();
        }
    }

    public static void deconnecter() {
        idUtilisateurConnecte = null;
    }

    public static void deconnecter(Context context) {
        idUtilisateurConnecte = null;
        if (context != null) {
            SharedPreferences prefs = context.getSharedPreferences(Constantes.PREFS_NOM, Context.MODE_PRIVATE);
            prefs.edit()
                    .remove(Constantes.CLE_UTILISATEUR_ID)
                    .remove(Constantes.CLE_UTILISATEUR_CONNECTE)
                    .apply();

            SharedPreferences prefsSession = context.getSharedPreferences("session", Context.MODE_PRIVATE);
            prefsSession.edit()
                    .remove(Constantes.CLE_UTILISATEUR_ID)
                    .remove(Constantes.CLE_UTILISATEUR_CONNECTE)
                    .apply();
        }
    }

    public static TypeService getServiceChoisi() {
        return serviceChoisi;
    }

    public static void setServiceChoisi(TypeService service) {
        serviceChoisi = service;
    }
}
