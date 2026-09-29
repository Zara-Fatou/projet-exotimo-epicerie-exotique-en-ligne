package com.exotimo.app.utilitaires;



public class GestionnaireSession {
    

  
}
    private static Integer idUtilisateurConnecte = null;
    private static TypeService serviceChoisi = TypeService.EPICERIE; // valeur par défaut

    public static boolean estConnecte() {
        return idUtilisateurConnecte != null;
    }

    public static Integer getIdUtilisateurConnecte() {
        return idUtilisateurConnecte;
    }

    public static void connecter(int idUtilisateur) {
        idUtilisateurConnecte = idUtilisateur;
    }

    public static void deconnecter() {
        idUtilisateurConnecte = null;
    }

    public static TypeService getServiceChoisi() {
        return serviceChoisi;
    }

    public static void setServiceChoisi(TypeService service) {
        serviceChoisi = service;
    }
}