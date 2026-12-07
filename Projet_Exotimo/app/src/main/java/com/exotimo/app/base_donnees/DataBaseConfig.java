package com.exotimo.app.base_donnees;

public class DataBaseConfig {

    public static final String NOM_BASE_DONNEES = "exotimo.db";
    public static final int VERSION_BASE_DONNEES = 3;


    // Table Utilisateurs
    public static final String TABLE_UTILISATEURS = "utilisateurs";
    public static final String COL_UTIL_ID = "id";
    public static final String COL_UTIL_NOM = "nom";
    public static final String COL_UTIL_EMAIL = "email";
    public static final String COL_UTIL_PASSWORD = "password";
    public static final String COL_UTIL_ADRESSE = "adresse";
    public static final String COL_UTIL_TELEPHONE = "telephone";
    public static final String COL_UTIL_POINTS = "points";

    // Table Produits (Epicerie et Repas partagent la même table)
    public static final String TABLE_PRODUITS = "produits";
    public static final String COL_PROD_ID = "id";
    public static final String COL_PROD_NOM = "nom";
    public static final String COL_PROD_PRIX_BASE = "prix_base";
    public static final String COL_PROD_IMAGE_RES_ID = "image_res_id";
    public static final String COL_PROD_CATEGORIE = "categorie";
    public static final String COL_PROD_UNITE = "unite";
    public static final String COL_PROD_TEMPS_PREPARATION = "temps_preparation";
    public static final String COL_PROD_DESCRIPTION = "description";

    // Table Commandes
    public static final String TABLE_COMMANDES = "commandes";
    public static final String COL_CMD_ID = "id";
    public static final String COL_CMD_ID_CLIENT = "id_client";
    public static final String COL_CMD_MONTANT_PAYE = "montant_paye";
    public static final String COL_CMD_STATUT = "statut";
    public static final String COL_CMD_DATE = "date";

    // Table Articles de commande
    public static final String TABLE_ARTICLES_COMMANDE = "articles_commande";
    public static final String COL_ART_ID = "id";
    public static final String COL_ART_ID_COMMANDE = "id_commande";
    public static final String COL_ART_ID_PRODUIT = "id_produit";
    public static final String COL_ART_QUANTITE = "quantite";
    public static final String COL_ART_TAILLE = "taille";
}