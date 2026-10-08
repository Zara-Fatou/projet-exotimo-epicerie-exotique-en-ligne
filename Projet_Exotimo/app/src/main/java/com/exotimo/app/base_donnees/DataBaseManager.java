package com.exotimo.app.base_donnees;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.exotimo.app.modeles.Utilisateur;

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
                DataBaseConfig.COL_PROD_TEMPS_PREPARATION + " INTEGER)");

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
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + DataBaseConfig.TABLE_ARTICLES_COMMANDE);
        db.execSQL("DROP TABLE IF EXISTS " + DataBaseConfig.TABLE_COMMANDES);
        db.execSQL("DROP TABLE IF EXISTS " + DataBaseConfig.TABLE_PRODUITS);
        db.execSQL("DROP TABLE IF EXISTS " + DataBaseConfig.TABLE_UTILISATEURS);
        onCreate(db);
    }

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
        // Note: typeUtilisateur n'est pas dans la table utilisateurs par defaut,
        // je l'ignore ou on l'ajoute plus tard si necessaire.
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

    public Utilisateur obtenirUtilisateurParEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(DataBaseConfig.TABLE_UTILISATEURS, null,
                DataBaseConfig.COL_UTIL_EMAIL + "=?", new String[]{email},
                null, null, null);

        Utilisateur utilisateur = null;
        if (cursor.moveToFirst()) {
            utilisateur = new Utilisateur();
            utilisateur.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_UTIL_ID)));
            utilisateur.setNom(cursor.getString(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_UTIL_NOM)));
            utilisateur.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_UTIL_EMAIL)));
            utilisateur.setPassword(cursor.getString(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_UTIL_PASSWORD)));
            utilisateur.setAdresse(cursor.getString(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_UTIL_ADRESSE)));
            utilisateur.setTelephone(cursor.getString(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_UTIL_TELEPHONE)));
            utilisateur.setPoints(cursor.getInt(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_UTIL_POINTS)));
        }
        cursor.close();
        return utilisateur;
    }

    public Utilisateur obtenirUtilisateurParId(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(DataBaseConfig.TABLE_UTILISATEURS, null,
                DataBaseConfig.COL_UTIL_ID + "=?", new String[]{String.valueOf(id)},
                null, null, null);

        Utilisateur utilisateur = null;
        if (cursor.moveToFirst()) {
            utilisateur = new Utilisateur();
            utilisateur.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_UTIL_ID)));
            utilisateur.setNom(cursor.getString(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_UTIL_NOM)));
            utilisateur.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_UTIL_EMAIL)));
            utilisateur.setPassword(cursor.getString(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_UTIL_PASSWORD)));
            utilisateur.setAdresse(cursor.getString(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_UTIL_ADRESSE)));
            utilisateur.setTelephone(cursor.getString(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_UTIL_TELEPHONE)));
            utilisateur.setPoints(cursor.getInt(cursor.getColumnIndexOrThrow(DataBaseConfig.COL_UTIL_POINTS)));
        }
        cursor.close();
        return utilisateur;
    }

    public boolean mettreAJourUtilisateur(Utilisateur utilisateur) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DataBaseConfig.COL_UTIL_NOM, utilisateur.getNom());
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
}