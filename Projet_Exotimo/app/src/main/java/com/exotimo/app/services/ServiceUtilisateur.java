package com.exotimo.app.services;

import com.exotimo.app.modeles.Utilisateur;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ServiceUtilisateur {

    private final Map<Integer, Utilisateur> utilisateursBDD = new HashMap<>();
    private int prochainIdUtilisateur = 1;

    public ServiceUtilisateur() {
        initialiserUtilisateursDemo();
    }

    private void initialiserUtilisateursDemo() {
        // Ajout d'utilisateurs démo pour le développement
        Utilisateur admin = new Utilisateur(prochainIdUtilisateur++, "Admin", "[EMAIL_ADDRESS]", "1234", "123 Rue de l'Exotisme", "+221 78 123 45 67", 1000);
        utilisateursBDD.put(admin.getId(), admin);
        
        Utilisateur user1 = new Utilisateur(prochainIdUtilisateur++, "Mamadou Diallo", "[EMAIL_ADDRESS]", "Motdepasse1", "10 Avenue de la Gare", "+221 77 123 45 67", 150);
        utilisateursBDD.put(user1.getId(), user1);
        
        Utilisateur user2 = new Utilisateur(prochainIdUtilisateur++, "Fatou Kane", "[EMAIL_ADDRESS]", "ExotimoPass", "25 Rue de la Liberté", "+221 70 123 45 67", 80);
        utilisateursBDD.put(user2.getId(), user2);
    }

    /**
     * Récupère un utilisateur par son ID
     * @param id L'identifiant de l'utilisateur
     * @return L'objet Utilisateur correspondant, ou null si non trouvé
     */
    public Utilisateur getUtilisateurParId(int id) {
        return utilisateursBDD.get(id);
    }

    /**
     * Récupère un utilisateur par son email
     * @param email L'email de l'utilisateur
     * @return L'objet Utilisateur correspondant, ou null si non trouvé
     */
    public Utilisateur getUtilisateurParEmail(String email) {
        for (Utilisateur utilisateur : utilisateursBDD.values()) {
            if (utilisateur.getEmail().equalsIgnoreCase(email)) {
                return utilisateur;
            }
        }
        return null;
    }

    /**
     * Ajoute un nouvel utilisateur
     * @param utilisateur L'utilisateur à ajouter
     * @return true si l'ajout a réussi, false sinon
     */
    public boolean ajouterUtilisateur(Utilisateur utilisateur) {
        if (utilisateur == null || utilisateur.getId() != 0 || getUtilisateurParEmail(utilisateur.getEmail()) != null) {
            return false;
        }
        
        utilisateur.setId(prochainIdUtilisateur++);
        utilisateur.setPoints(0);
        utilisateursBDD.put(utilisateur.getId(), utilisateur);
        return true;
    }

    /**
     * Met à jour un utilisateur existant
     * @param utilisateur L'utilisateur avec les modifications
     * @return true si la mise à jour a réussi, false sinon
     */
    public boolean modifierUtilisateur(Utilisateur utilisateur) {
        if (utilisateur == null || !utilisateursBDD.containsKey(utilisateur.getId())) {
            return false;
        }
        utilisateursBDD.put(utilisateur.getId(), utilisateur);
        return true;
    }

    /**
     * Supprime un utilisateur
     * @param id L'identifiant de l'utilisateur à supprimer
     * @return true si la suppression a réussi, false sinon
     */
    public boolean supprimerUtilisateur(int id) {
        Utilisateur utilisateur = utilisateursBDD.remove(id);
        return utilisateur != null;
    }

    /**
     * Récupère tous les utilisateurs
     * @return Une liste de tous les utilisateurs
     */
    public List<Utilisateur> getAllUtilisateurs() {
        return new ArrayList<>(utilisateursBDD.values());
    }

    /**
     * Vérifie si un utilisateur est admin
     * @param email Email de l'utilisateur
     * @param password Mot de passe de l'utilisateur
     * @return true si l'utilisateur est admin, false sinon
     */
    public boolean isAdmin(String email, String password) {
        Utilisateur utilisateur = getUtilisateurParEmail(email);
        if (utilisateur != null && utilisateur.getPassword().equals(password)) {
            return utilisateur.getEmail().equalsIgnoreCase("[EMAIL_ADDRESS]");
        }
        return false;
    }

    /**
     * Vérifie si les identifiants sont corrects
     * @param email Email de l'utilisateur
     * @param password Mot de passe de l'utilisateur
     * @return true si les identifiants sont corrects, false sinon
     */
    public boolean verifierConnexion(String email, String password) {
        Utilisateur utilisateur = getUtilisateurParEmail(email);
        return utilisateur != null && utilisateur.getPassword().equals(password);
    }

    /**
     * Crédite des points fidélité à un utilisateur
     * @param idUtilisateur L'identifiant de l'utilisateur
     * @param points Le nombre de points à créditer
     */
    public void crediterPoints(int idUtilisateur, int points) {
        Utilisateur utilisateur = utilisateursBDD.get(idUtilisateur);
        if (utilisateur != null) {
            utilisateur.setPoints(utilisateur.getPoints() + points);
        }
    }

    /**
     * Débite des points fidélité à un utilisateur
     * @param idUtilisateur L'identifiant de l'utilisateur
     * @param points Le nombre de points à débiter
     * @return true si le débit a réussi, false sinon
     */
    public boolean debiterPoints(int idUtilisateur, int points) {
        Utilisateur utilisateur = utilisateursBDD.get(idUtilisateur);
        if (utilisateur != null && utilisateur.getPoints() >= points) {
            utilisateur.setPoints(utilisateur.getPoints() - points);
            return true;
        }
        return false;
    }

    /**
     * Obtient le solde de points fidélité d'un utilisateur
     * @param idUtilisateur L'identifiant de l'utilisateur
     * @return Le nombre de points fidélité
     */
    public int getSoldePoints(int idUtilisateur) {
        Utilisateur utilisateur = utilisateursBDD.get(idUtilisateur);
        return utilisateur != null ? utilisateur.getPoints() : 0;
    }
}

