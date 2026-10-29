package com.exotimo.app.services;

import android.content.Context;

import com.exotimo.app.base_donnees.DataBaseManager;

public class ServiceAuthentification {

    private final DataBaseManager dataBaseManager;

    public ServiceAuthentification(Context context) {
        this.dataBaseManager = DataBaseManager.getInstance(context);
    }

    public boolean emailDejaUtilise(String email) {
        return dataBaseManager.checkUserEmail(email);
    }

    // Retourne l'id du nouvel utilisateur, ou -1 si l'email existe deja
    public long inscrire(String nom, String email, String password) {
        if (dataBaseManager.checkUserEmail(email)) {
            return -1;
        }
        return dataBaseManager.insertUser(nom, email, password, "particulier");
    }

    // Retourne l'id de l'utilisateur si les identifiants sont valides, sinon -1
    public long connecter(String email, String password) {
        return dataBaseManager.verifierUtilisateur(email, password);
    }
}