package com.exotimo.app.reseau;

/**
 * Interface générique de rappel pour les opérations asynchrones.
 * Les méthodes sont toujours invoquées sur le thread principal (UI).
 *
 * @param <T> Type du résultat renvoyé en cas de succès
 */
public interface Callback<T> {
    void onSucces(T resultat);
    void onErreur(String message);
}

