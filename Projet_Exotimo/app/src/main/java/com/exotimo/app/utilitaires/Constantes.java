package com.exotimo.app.utilitaires;

public class Constantes {

    public static final int LONGUEUR_MAX_NOM = 50;
    public static final int LONGUEUR_MAX_ADRESSE = 100;
    public static final int LONGUEUR_MAX_EMAIL = 100;
    public static final int LONGUEUR_MAX_TELEPHONE = 15;
    public static final int LONGUEUR_MIN_MOT_DE_PASSE = 6;
    public static final int LONGUEUR_MAX_MOT_DE_PASSE = 30;
    // --- Préférences partagées (session utilisateur) ---
    public static final String PREFS_NOM = "exotimo_prefs";
    public static final String CLE_UTILISATEUR_ID = "utilisateur_id";
    public static final String CLE_UTILISATEUR_CONNECTE = "utilisateur_connecte";

    // --- Codes de requête (startActivityForResult / Fragment Result API) ---
    public static final int CODE_REQUETE_CONNEXION = 100;
    public static final int CODE_REQUETE_PAIEMENT = 200;

    // --- Programme de points ---
    // Accumulation : 10 $ dépensés = 100 points (10 points par dollar)
    public static final double MONTANT_DOLLARS_REFERENCE = 10.0;
    public static final int POINTS_REFERENCE = 100;
    public static final int POINTS_PAR_DOLLAR_DEPENSE =
            (int) (POINTS_REFERENCE / MONTANT_DOLLARS_REFERENCE);

    // Utilisation : 100 points = 0,75 $ de rabais (0,0075 $ par point)
    public static final double RABAIS_DOLLARS_PAR_TRANCHE = 0.75;
    public static final double VALEUR_DOLLAR_PAR_POINT =
            RABAIS_DOLLARS_PAR_TRANCHE / POINTS_REFERENCE;

    // --- Tailles des plats ---
    // Les tailles sont représentées par de simples String ("Petit", "Moyen",
    // "Grand") à travers toute l'appli (Produit.getPrixParTaille,
    // ArticleCommande, GestionnairePanier, la colonne "taille" en base) :
    // c'est cette chaîne-là qui doit être utilisée, pas un enum séparé.
    public static final String TAILLE_PAR_DEFAUT = "Moyen";
}
