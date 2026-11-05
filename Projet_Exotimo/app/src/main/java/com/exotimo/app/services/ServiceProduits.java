package com.exotimo.app.services;

import android.content.Context;

import com.exotimo.app.base_donnees.DataBaseManager;
import com.exotimo.app.modeles.Epicerie;
import com.exotimo.app.modeles.Produit;
import com.exotimo.app.modeles.Repas;
import com.exotimo.app.reseau.ApiClient;
import com.exotimo.app.reseau.Callback;
import com.exotimo.app.reseau.ImageMapper;
import com.exotimo.app.utilitaires.TypeService;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Service gérant le catalogue de produits (épicerie et restaurant).
 * Récupère les données depuis l'API distante et réconcilie les schémas
 * (nom d'image string vers drawable id, prix base, unités et temps de préparation).
 */
public class ServiceProduits {

    private final Context context;
    private final DataBaseManager dataBaseManager;
    private final ApiClient apiClient;

    public ServiceProduits(Context context) {
        this.context = context.getApplicationContext();
        this.dataBaseManager = DataBaseManager.getInstance(context);
        this.apiClient = ApiClient.getInstance();
    }

    // -----------------------------------------------------------------------
    // Méthodes asynchrones (réseau avec repli SQLite)
    // -----------------------------------------------------------------------

    public void obtenirCatalogueEpicerieAsync(Callback<List<Produit>> callback) {
        obtenirCatalogueParCategorieAsync("epicerie", Produit.CATEGORIE_EPICERIE, callback);
    }

    public void obtenirCatalogueRestaurantAsync(Callback<List<Produit>> callback) {
        obtenirCatalogueParCategorieAsync("repas", Produit.CATEGORIE_REPAS, callback);
    }

    public void obtenirCatalogueAsync(TypeService serviceChoisi, Callback<List<Produit>> callback) {
        if (serviceChoisi == TypeService.RESTAURANT) {
            obtenirCatalogueRestaurantAsync(callback);
        } else {
            obtenirCatalogueEpicerieAsync(callback);
        }
    }

    public void obtenirProduitParIdAsync(int id, Callback<Produit> callback) {
        apiClient.get("produits.php?id=" + id, new Callback<String>() {
            @Override
            public void onSucces(String resultat) {
                try {
                    JSONObject json = new JSONObject(resultat);
                    Produit produit = convertirJsonEnProduit(json);
                    if (produit != null) {
                        callback.onSucces(produit);
                        return;
                    }
                } catch (Exception ignored) {
                }
                repliProduitLocal(id, callback);
            }

            @Override
            public void onErreur(String message) {
                repliProduitLocal(id, callback);
            }
        });
    }

    // -----------------------------------------------------------------------
    // Méthodes synchrones (accès immédiat local)
    // -----------------------------------------------------------------------

    public List<Produit> obtenirCatalogueEpicerie() {
        return dataBaseManager.obtenirProduitsParCategorie(Produit.CATEGORIE_EPICERIE);
    }

    public List<Produit> obtenirCatalogueRestaurant() {
        return dataBaseManager.obtenirProduitsParCategorie(Produit.CATEGORIE_REPAS);
    }

    public Produit obtenirProduitParId(int id) {
        return dataBaseManager.obtenirProduitParId(id);
    }

    // -----------------------------------------------------------------------
    // Réconciliation des schémas et conversion
    // -----------------------------------------------------------------------

    private void obtenirCatalogueParCategorieAsync(String paramUrl, String categorieLocale, Callback<List<Produit>> callback) {
        apiClient.get("produits.php?categorie=" + paramUrl, new Callback<String>() {
            @Override
            public void onSucces(String resultat) {
                try {
                    JSONArray array = new JSONArray(resultat);
                    List<Produit> liste = new ArrayList<>();
                    for (int i = 0; i < array.length(); i++) {
                        JSONObject item = array.getJSONObject(i);
                        Produit p = convertirJsonEnProduit(item);
                        if (p != null) {
                            liste.add(p);
                        }
                    }

                    if (!liste.isEmpty()) {
                        callback.onSucces(liste);
                    } else {
                        // Si le serveur renvoie une liste vide, se replier sur la base locale
                        repliCatalogueLocal(categorieLocale, callback);
                    }
                } catch (Exception e) {
                    repliCatalogueLocal(categorieLocale, callback);
                }
            }

            @Override
            public void onErreur(String message) {
                repliCatalogueLocal(categorieLocale, callback);
            }
        });
    }

    private Produit convertirJsonEnProduit(JSONObject json) {
        if (json == null) return null;

        int id = json.optInt("id", 0);
        String nom = json.optString("nom", "Produit");
        double prix = json.optDouble("prix", json.optDouble("prix_base", 0.0));
        String rawImage = json.optString("image", "");
        String rawCategorie = json.optString("categorie", "").toLowerCase();

        boolean estRepas = rawCategorie.contains("repas") || rawCategorie.contains("plat") || rawCategorie.contains("resto");
        String categorieNorm = estRepas ? Produit.CATEGORIE_REPAS : Produit.CATEGORIE_EPICERIE;

        // Réconciliation de l'image (URL/nom fichier MySQL -> R.drawable local)
        int imageResId = ImageMapper.obtenirImageResId(context, rawImage, categorieNorm);

        if (estRepas) {
            int tempsPreparation = json.optInt("temps_preparation", 25);
            return new Repas(id, nom, prix, imageResId, tempsPreparation);
        } else {
            String unite = json.optString("unite", "kg");
            return new Epicerie(id, nom, prix, imageResId, unite);
        }
    }

    private void repliCatalogueLocal(String categorieLocale, Callback<List<Produit>> callback) {
        List<Produit> produitsLocaux = dataBaseManager.obtenirProduitsParCategorie(categorieLocale);
        callback.onSucces(produitsLocaux);
    }

    private void repliProduitLocal(int id, Callback<Produit> callback) {
        Produit p = dataBaseManager.obtenirProduitParId(id);
        if (p != null) {
            callback.onSucces(p);
        } else {
            callback.onErreur("Produit introuvable.");
        }
    }
}
