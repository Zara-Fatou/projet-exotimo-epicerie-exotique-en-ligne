package com.exotimo.app.reseau;

/**
 * Interface de retour pour les appels réseau.
 */
public interface Callback<T> {
    void onSucces(T resultat);
    void onErreur(String message);
}

