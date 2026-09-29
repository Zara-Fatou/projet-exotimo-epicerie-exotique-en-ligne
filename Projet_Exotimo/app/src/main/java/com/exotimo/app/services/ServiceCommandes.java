package com.exotimo.app.services;

import com.exotimo.app.modeles.Commande;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ServiceCommandes {

    private final Map<Integer, Commande> commandesBDD = new HashMap<>();
    private int prochainIdCommande = 1;

    public ServiceCommandes() {
        initialiserCommandesDemo();
    }

    private void initialiserCommandesDemo() {
        // Ajout de quelques commandes démo pour le développement
        // TODO: Ces commandes devraient être associées à de vrais utilisateurs
        // et produits de la base de données
        List<String> articles1 = new ArrayList<>();
        articles1.add("1x Riz Basmati");
        articles1.add("2x Poulet Thieboudienne");
        Commande cmd1 = new Commande(prochainIdCommande++, 1, 25.50, "En attente", "2023-10-01");
        // TODO: ajouter articles1 a cmd1 si necessaire

        commandesBDD.put(cmd1.getId(), cmd1);

        List<String> articles2 = new ArrayList<>();
        articles2.add("3x Jus de Bissap");
        articles2.add("1x Mafé");
        Commande cmd2 = new Commande(prochainIdCommande++, 1, 32.00, "En cours", "2023-10-02");
        // TODO: ajouter articles2 a cmd2 si necessaire
        commandesBDD.put(cmd2.getId(), cmd2);

        List<String> articles3 = new ArrayList<>();
        articles3.add("2x Gâteau au yaourt");
        Commande cmd3 = new Commande(prochainIdCommande++, 2, 12.75, "Terminée", "2023-10-03");
        // TODO: ajouter articles3 a cmd3 si necessaire
        commandesBDD.put(cmd3.getId(), cmd3);
    }

    /**
     * Récupère toutes les commandes pour un utilisateur donné
     * @param idUtilisateur L'identifiant de l'utilisateur
     * @return Une liste de commandes appartenant à l'utilisateur
     */
    public List<Commande> getCommandesUtilisateur(int idUtilisateur) {
        List<Commande> commandesUtilisateur = new ArrayList<>();
        for (Commande commande : commandesBDD.values()) {
            if (commande.getIdClient() == idUtilisateur) {
                commandesUtilisateur.add(commande);
            }
        }
        return commandesUtilisateur;
    }

    /**
     * Récupère une commande par son ID
     * @param idCommande L'identifiant de la commande
     * @return L'objet Commande correspondant, ou null si non trouvé
     */
    public Commande getCommandeParId(int idCommande) {
        return commandesBDD.get(idCommande);
    }

    /**
     * Ajoute une nouvelle commande
     * @param commande La commande à ajouter
     * @return true si l'ajout a réussi, false sinon
     */
    public boolean ajouterCommande(Commande commande) {
        if (commande == null || commande.getId() != 0) {
            // Si l'ID est 0, c'est une nouvelle commande
            // Si l'ID existe déjà, on pourrait vouloir une méthode update
            return false;
        }
        
        commande.setId(prochainIdCommande++);
        commandesBDD.put(commande.getId(), commande);
        return true;
    }

    /**
     * Met à jour une commande existante
     * @param commande La commande avec les modifications
     * @return true si la mise à jour a réussi, false sinon
     */
    public boolean modifierCommande(Commande commande) {
        if (commande == null || !commandesBDD.containsKey(commande.getId())) {
            return false;
        }
        commandesBDD.put(commande.getId(), commande);
        return true;
    }

    /**
     * Supprime une commande
     * @param idCommande L'identifiant de la commande à supprimer
     * @return true si la suppression a réussi, false sinon
     */
    public boolean supprimerCommande(int idCommande) {
        Commande commande = commandesBDD.remove(idCommande);
        return commande != null;
    }

    /**
     * Récupère toutes les commandes
     * @return Une liste de toutes les commandes
     */
    public List<Commande> getAllCommandes() {
        return new ArrayList<>(commandesBDD.values());
    }
}

