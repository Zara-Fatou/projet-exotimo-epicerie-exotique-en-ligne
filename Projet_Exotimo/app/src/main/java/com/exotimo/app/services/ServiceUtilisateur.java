package com.exotimo.app.services;

import android.content.Context;

import com.exotimo.app.base_donnees.DataBaseManager;
import com.exotimo.app.modeles.Utilisateur;
import com.exotimo.app.utilitaires.GestionnaireSession;

public class ServiceUtilisateur {

    private final DataBaseManager dataBaseManager;

    public ServiceUtilisateur(Context context) {
        this.dataBaseManager = DataBaseManager.getInstance(context);
    }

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
}