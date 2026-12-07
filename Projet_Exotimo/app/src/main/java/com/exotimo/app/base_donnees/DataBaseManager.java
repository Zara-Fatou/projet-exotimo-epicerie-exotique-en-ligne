package com.exotimo.app.base_donnees;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.exotimo.app.modeles.ArticleCommande;
import com.exotimo.app.modeles.Commande;
import com.exotimo.app.modeles.Epicerie;
import com.exotimo.app.modeles.Produit;
import com.exotimo.app.modeles.Repas;
import com.exotimo.app.modeles.Utilisateur;
import com.exotimo.app.utilitaires.DonneesDemo;

import java.util.ArrayList;
import java.util.List;

public class DataBaseManager extends SQLiteOpenHelper {

    private static DataBaseManager instance;

    private DataBaseManager(Context context) {
        super(context.getApplicationContext(),
                DataBaseConfig.NOM_BASE_DONNEES,
                null,
                DataBaseConfig.VERSION_BASE_DONNEES);
    }

    public static synchronized DataBaseManager getInstance(Context context) {
        if (instance == null) {
            instance = new DataBaseManager(context);
        }
        return instance;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + DataBaseConfig.TABLE_UTILISATEURS + " (" +
                DataBaseConfig.COL_UTIL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                DataBaseConfig.COL_UTIL_NOM + " TEXT NOT NULL, " +
                DataBaseConfig.COL_UTIL_EMAIL + " TEXT NOT NULL UNIQUE, " +
                DataBaseConfig.COL_UTIL_PASSWORD + " TEXT NOT NULL, " +
                DataBaseConfig.COL_UTIL_ADRESSE + " TEXT, " +
                DataBaseConfig.COL_UTIL_TELEPHONE + " TEXT, " +
                DataBaseConfig.COL_UTIL_POINTS + " INTEGER DEFAULT 0)");

        db.execSQL("CREATE TABLE " + DataBaseConfig.TABLE_PRODUITS + " (" +
                DataBaseConfig.COL_PROD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                DataBaseConfig.COL_PROD_NOM + " TEXT NOT NULL, " +
                DataBaseConfig.COL_PROD_PRIX_BASE + " REAL NOT NULL, " +
                DataBaseConfig.COL_PROD_IMAGE_RES_ID + " INTEGER, " +
                DataBaseConfig.COL_PROD_CATEGORIE + " TEXT NOT NULL, " +
                DataBaseConfig.COL_PROD_UNITE + " TEXT, " +
                DataBaseConfig.COL_PROD_TEMPS_PREPARATION + " INTEGER, " +
                DataBaseConfig.COL_PROD_DESCRIPTION + " TEXT)");

        db.execSQL("CREATE TABLE " + DataBaseConfig.TABLE_COMMANDES + " (" +
                DataBaseConfig.COL_CMD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                DataBaseConfig.COL_CMD_ID_CLIENT + " INTEGER NOT NULL, " +
                DataBaseConfig.COL_CMD_MONTANT_PAYE + " REAL NOT NULL, " +
                DataBaseConfig.COL_CMD_STATUT + " TEXT NOT NULL, " +
                DataBaseConfig.COL_CMD_DATE + " TEXT NOT NULL, " +
                "FOREIGN KEY(" + DataBaseConfig.COL_CMD_ID_CLIENT + ") REFERENCES " +
                DataBaseConfig.TABLE_UTILISATEURS + "(" + DataBaseConfig.COL_UTIL_ID + "))");

        db.execSQL("CREATE TABLE " + DataBaseConfig.TABLE_ARTICLES_COMMANDE + " (" +
                DataBaseConfig.COL_ART_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                DataBaseConfig.COL_ART_ID_COMMANDE + " INTEGER NOT NULL, " +
                DataBaseConfig.COL_ART_ID_PRODUIT + " INTEGER NOT NULL, " +
                DataBaseConfig.COL_ART_QUANTITE + " INTEGER NOT NULL, " +
                DataBaseConfig.COL_ART_TAILLE + " TEXT, " +
                "FOREIGN KEY(" + DataBaseConfig.COL_ART_ID_COMMANDE + ") REFERENCES " +
                DataBaseConfig.TABLE_COMMANDES + "(" + DataBaseConfig.COL_CMD_ID + "), " +
                "FOREIGN KEY(" + DataBaseConfig.COL_ART_ID_PRODUIT + ") REFERENCES " +
                DataBaseConfig.TABLE_PRODUITS + "(" + DataBaseConfig.COL_PROD_ID + "))");

        seedProduitsInitiaux(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion == 2 && newVersion == 3) {
            db.execSQL("ALTER TABLE " + DataBaseConfig.TABLE_PRODUITS + " ADD COLUMN " +
                    DataBaseConfig.COL_PROD_DESCRIPTION + " TEXT");
            for (Produit plat : DonneesDemo.creerCatalogueRestaurant()) {
                ContentValues values = new ContentValues();
                values.put(DataBaseConfig.COL_PROD_DESCRIPTION, plat.getDescription());
                db.update(DataBaseConfig.TABLE_PRODUITS, values,
                        DataBaseConfig.COL_PROD_NOM + "=?", new String[]{plat.getNom()});
            }
            return;
        }
        db.execSQL("DROP TABLE IF EXISTS " + DataBaseConfig.TABLE_ARTICLES_COMMANDE);
        db.execSQL("DROP TABLE IF EXISTS " + DataBaseConfig.TABLE_COMMANDES);
        db.execSQL("DROP TABLE IF EXISTS " + DataBaseConfig.TABLE_PRODUITS);
        db.execSQL("DROP TABLE IF EXISTS " + DataBaseConfig.TABLE_UTILISATEURS);
        onCreate(db);
    }

    // ---------- Utilisateurs ----------

    public boolean checkUserEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(DataBaseConfig.TABLE_UTILISATEURS,
                new String[]{DataBaseConfig.COL_UTIL_ID},
                DataBaseConfig.COL_UTIL_EMAIL + "=?",
                new String[]{email}, null, null, null);
        boolean exists = (cursor.getCount() > 0);
        cursor.close();
        return exists;
    }

    public long insertUser(String nom, String email, String password, String typeUtilisateur) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DataBaseConfig.COL_UTIL_NOM, nom);
        values.put(DataBaseConfig.COL_UTIL_EMAIL, email);
        values.put(DataBaseConfig.COL_UTIL_PASSWORD, password);
        return db.insert(DataBaseConfig.TABLE_UTILISATEURS, null, values);
    }

    public long verifierUtilisateur(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(DataBaseConfig.TABLE_UTILISATEURS,
                new String[]{DataBaseConfig.COL_UTIL_ID},
                DataBaseConfig.COL_UTIL_EMAIL + "=? AND " + DataBaseConfig.COL_UTIL_PASSWORD + "=?",
                new String[]{email, password}, null, null, null);

        long id = -1;
        if (cursor.moveToFirst()) {
            id = cursor.getLong(0);
        }
        cursor.close();
        return id;
    }

    public Utilisateur obtenirUtilisateurParId(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(DataBaseConfig.TABLE_UTILISATEURS, null,
                DataBaseConfig.COL_UTIL_ID + "=?", new String[]{String.valueOf(id)},
                null, null, null);

        Utilisateur utilisateur = null;
        if (cursor.moveToFirst()) {
            utilisateur = creerUtilisateurDepuisCursor(cursor);
        }
        cursor.close();
        return utilisateur;
    }

    public Utilisateur obtenirUtilisateurParEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(DataBaseConfig.TABLE_UTILISATEURS, null,
                DataBaseConfig.COL_UTIL_EMAIL + "=?", new String[]{email},
                null, null, null);

        Utilisateur utilisateur = null;
        if (cursor.moveToFirst()) {
            utilisateur = creerUtilisateurDepuisCursor(cursor);
        }
        cursor.close();
        return utilisateur;
    }

    private Utilisateur creerUtilisateurDepuisCursor(Cursor cursor) {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_UTIL_ID)));
        utilisateur.setNom(cursor.getString(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_UTIL_NOM)));
        utilisateur.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_UTIL_EMAIL)));
        utilisateur.setPassword(cursor.getString(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_UTIL_PASSWORD)));
        utilisateur.setAdresse(cursor.getString(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_UTIL_ADRESSE)));
        utilisateur.setTelephone(cursor.getString(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_UTIL_TELEPHONE)));
        utilisateur.setPoints(cursor.getInt(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_UTIL_POINTS)));
        return utilisateur;
    }

    public boolean mettreAJourUtilisateur(Utilisateur utilisateur) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DataBaseConfig.COL_UTIL_NOM, utilisateur.getNom());
        if (utilisateur.getEmail() != null && !utilisateur.getEmail().isEmpty()) {
            values.put(DataBaseConfig.COL_UTIL_EMAIL, utilisateur.getEmail());
        }
        if (utilisateur.getPassword() != null && !utilisateur.getPassword().isEmpty()) {
            values.put(DataBaseConfig.COL_UTIL_PASSWORD, utilisateur.getPassword());
        }
        values.put(DataBaseConfig.COL_UTIL_ADRESSE, utilisateur.getAdresse());
        values.put(DataBaseConfig.COL_UTIL_TELEPHONE, utilisateur.getTelephone());
        int lignesAffectees = db.update(DataBaseConfig.TABLE_UTILISATEURS, values,
                DataBaseConfig.COL_UTIL_ID + "=?", new String[]{String.valueOf(utilisateur.getId())});
        return lignesAffectees > 0;
    }

    public boolean mettreAJourPoints(int id, int nouveauSolde) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DataBaseConfig.COL_UTIL_POINTS, nouveauSolde);
        int lignesAffectees = db.update(DataBaseConfig.TABLE_UTILISATEURS, values,
                DataBaseConfig.COL_UTIL_ID + "=?", new String[]{String.valueOf(id)});
        return lignesAffectees > 0;
    }

    // ---------- Produits ----------

    private void seedProduitsInitiaux(SQLiteDatabase db) {
        for (Produit produit : DonneesDemo.creerCatalogueRestaurant()) {
            insererProduitDansDb(db, produit);
        }
        for (Produit produit : DonneesDemo.creerCatalogueEpicerie()) {
            insererProduitDansDb(db, produit);
        }
    }

    private void insererProduitDansDb(SQLiteDatabase db, Produit produit) {
        ContentValues values = new ContentValues();
        values.put(DataBaseConfig.COL_PROD_NOM, produit.getNom());
        values.put(DataBaseConfig.COL_PROD_PRIX_BASE, produit.getPrixBase());
        values.put(DataBaseConfig.COL_PROD_IMAGE_RES_ID, produit.getImageResId());
        values.put(DataBaseConfig.COL_PROD_CATEGORIE, produit.getCategorie());
        values.put(DataBaseConfig.COL_PROD_DESCRIPTION, produit.getDescription());

        if (produit instanceof Epicerie) {
            values.put(DataBaseConfig.COL_PROD_UNITE, ((Epicerie) produit).getUnite());
        } else if (produit instanceof Repas) {
            values.put(DataBaseConfig.COL_PROD_TEMPS_PREPARATION, ((Repas) produit).getTempsPreparationMinutes());
        }
        db.insert(DataBaseConfig.TABLE_PRODUITS, null, values);
    }

    public List<Produit> obtenirProduitsParCategorie(String categorie) {
        List<Produit> produits = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(DataBaseConfig.TABLE_PRODUITS, null,
                DataBaseConfig.COL_PROD_CATEGORIE + "=?", new String[]{categorie},
                null, null, null);

        while (cursor.moveToNext()) {
            produits.add(creerProduitDepuisCursor(cursor));
        }
        cursor.close();
        return produits;
    }

    public Produit obtenirProduitParId(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(DataBaseConfig.TABLE_PRODUITS, null,
                DataBaseConfig.COL_PROD_ID + "=?", new String[]{String.valueOf(id)},
                null, null, null);

        Produit produit = null;
        if (cursor.moveToFirst()) {
            produit = creerProduitDepuisCursor(cursor);
        }
        cursor.close();
        return produit;
    }

    // on reconstruit soit une Epicerie soit un Repas selon la
    // colonne categorie, et le reste de l'appli ne manipule plus qu'un Produit.
    private Produit creerProduitDepuisCursor(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_PROD_ID));
        String nom = cursor.getString(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_PROD_NOM));
        double prixBase = cursor.getDouble(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_PROD_PRIX_BASE));
        int imageResId = cursor.getInt(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_PROD_IMAGE_RES_ID));
        String categorie = cursor.getString(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_PROD_CATEGORIE));

        int descIndex = cursor.getColumnIndex(DataBaseConfig.COL_PROD_DESCRIPTION);
        String description = (descIndex >= 0 && !cursor.isNull(descIndex)) ? cursor.getString(descIndex) : "";

        if (Produit.CATEGORIE_REPAS.equals(categorie)) {
            int temps = cursor.getInt(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_PROD_TEMPS_PREPARATION));
            return new Repas(id, nom, prixBase, imageResId, temps, description);
        } else {
            String unite = cursor.getString(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_PROD_UNITE));
            return new Epicerie(id, nom, prixBase, imageResId, unite);
        }
    }

    // ---------- Commandes ----------

    public long insererCommande(int idClient, double montantPaye, String statut, String date) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DataBaseConfig.COL_CMD_ID_CLIENT, idClient);
        values.put(DataBaseConfig.COL_CMD_MONTANT_PAYE, montantPaye);
        values.put(DataBaseConfig.COL_CMD_STATUT, statut);
        values.put(DataBaseConfig.COL_CMD_DATE, date);
        return db.insert(DataBaseConfig.TABLE_COMMANDES, null, values);
    }

    public boolean mettreAJourStatutCommande(int idCommande, String nouveauStatut) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DataBaseConfig.COL_CMD_STATUT, nouveauStatut);
        int lignesAffectees = db.update(DataBaseConfig.TABLE_COMMANDES, values,
                DataBaseConfig.COL_CMD_ID + "=?", new String[]{String.valueOf(idCommande)});
        return lignesAffectees > 0;
    }

    public Commande obtenirCommandeParId(int idCommande) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(DataBaseConfig.TABLE_COMMANDES, null,
                DataBaseConfig.COL_CMD_ID + "=?", new String[]{String.valueOf(idCommande)},
                null, null, null);

        Commande commande = null;
        if (cursor.moveToFirst()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_CMD_ID));
            int idClient = cursor.getInt(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_CMD_ID_CLIENT));
            double montantPaye = cursor.getDouble(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_CMD_MONTANT_PAYE));
            String statut = cursor.getString(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_CMD_STATUT));
            String date = cursor.getString(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_CMD_DATE));
            commande = new Commande(id, idClient, montantPaye, statut, date);

            for (ArticleCommande article : obtenirArticlesParCommande(id)) {
                commande.ajouterArticle(article);
            }
        }
        cursor.close();
        return commande;
    }

    public long insererArticleCommande(int idCommande, int idProduit, int quantite, String taille) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DataBaseConfig.COL_ART_ID_COMMANDE, idCommande);
        values.put(DataBaseConfig.COL_ART_ID_PRODUIT, idProduit);
        values.put(DataBaseConfig.COL_ART_QUANTITE, quantite);
        values.put(DataBaseConfig.COL_ART_TAILLE, taille);
        return db.insert(DataBaseConfig.TABLE_ARTICLES_COMMANDE, null, values);
    }

    public List<Commande> obtenirCommandesParClient(int idClient) {
        List<Commande> commandes = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(DataBaseConfig.TABLE_COMMANDES, null,
                DataBaseConfig.COL_CMD_ID_CLIENT + "=?", new String[]{String.valueOf(idClient)},
                null, null, DataBaseConfig.COL_CMD_ID + " DESC");

        while (cursor.moveToNext()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_CMD_ID));
            double montantPaye = cursor.getDouble(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_CMD_MONTANT_PAYE));
            String statut = cursor.getString(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_CMD_STATUT));
            String date = cursor.getString(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_CMD_DATE));
            Commande commande = new Commande(id, idClient, montantPaye, statut, date);

            for (ArticleCommande article : obtenirArticlesParCommande(id)) {
                commande.ajouterArticle(article);
            }
            commandes.add(commande);
        }
        cursor.close();
        return commandes;
    }

    public List<ArticleCommande> obtenirArticlesParCommande(int idCommande) {
        List<ArticleCommande> articles = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(DataBaseConfig.TABLE_ARTICLES_COMMANDE, null,
                DataBaseConfig.COL_ART_ID_COMMANDE + "=?", new String[]{String.valueOf(idCommande)},
                null, null, null);

        while (cursor.moveToNext()) {
            int idProduit = cursor.getInt(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_ART_ID_PRODUIT));
            int quantite = cursor.getInt(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_ART_QUANTITE));
            String taille = cursor.getString(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_ART_TAILLE));

            Produit produit = obtenirProduitParId(idProduit);
            if (produit != null) {
                articles.add(new ArticleCommande(produit, quantite, taille));
            }
        }
        cursor.close();
        return articles;
    }
}