package com.exotimo.app.services;

import android.content.Context;

import com.exotimo.app.base_donnees.DataBaseManager;
import com.exotimo.app.modeles.Produit;

import java.util.List;

public class ServiceProduits {

    private final DataBaseManager dataBaseManager;

    public ServiceProduits(Context context) {
        this.dataBaseManager = DataBaseManager.getInstance(context);
    }

    public List<Produit> obtenirCatalogueEpicerie() {
        return dataBaseManager.obtenirProduitsParCategorie(Produit.CATEGORIE_EPICERIE);
    }

    public List<Produit> obtenirCatalogueRestaurant() {
        return dataBaseManager.obtenirProduitsParCategorie(Produit.CATEGORIE_REPAS);
    }

    public Produit obtenirProduitParId(int id) {
        return dataBaseManager.obtenirProduitParId(id);
    }
}
