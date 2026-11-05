package com.exotimo.app.services;

import android.content.Context;

import com.exotimo.app.base_donnees.DataBaseManager;
import com.exotimo.app.modeles.ArticleCommande;
import com.exotimo.app.modeles.Commande;
import com.exotimo.app.modeles.Produit;
import com.exotimo.app.modeles.Utilisateur;
import com.exotimo.app.reseau.ApiClient;
import com.exotimo.app.reseau.Callback;
import com.exotimo.app.utilitaires.Constantes;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Service gérant la passation et l'historique des commandes.
 * Transmet les commandes à l'API distante avec calcul du total tenant
 * compte de la taille des plats et du rabais de points, et gère le programme de points localement.
 */
public class ServiceCommandes {

    private final Context context;
    private final DataBaseManager dataBaseManager;
    private final ApiClient apiClient;

    public ServiceCommandes(Context context) {
        this.context = context != null ? context.getApplicationContext() : null;
        this.dataBaseManager = DataBaseManager.getInstance(context);
        this.apiClient = ApiClient.getInstance();
    }

    // -----------------------------------------------------------------------
    // Méthodes asynchrones (réseau avec synchronisation SQLite locale)
    // -----------------------------------------------------------------------

    public void passerCommandeAsync(int idClient, List<ArticleCommande> articles, Callback<Long> callback) {
        passerCommandeAsync(idClient, articles, 5.00, false, callback);
    }

    public void passerCommandeAsync(int idClient, List<ArticleCommande> articles, double fraisLivraison, Callback<Long> callback) {
        passerCommandeAsync(idClient, articles, fraisLivraison, false, callback);
    }

    public void passerCommandeAsync(int idClient, List<ArticleCommande> articles, double fraisLivraison, boolean utiliserPoints, Callback<Long> callback) {
        if (articles == null || articles.isEmpty()) {
            if (callback != null) callback.onErreur("Le panier est vide");
            return;
        }

        double sousTotal = 0.0;
        for (ArticleCommande article : articles) {
            sousTotal += article.getSousTotal();
        }
        final double finalSousTotal = sousTotal;
        final double montantAvantRabais = sousTotal + (sousTotal > 0 ? fraisLivraison : 0.0);

        double rabaisPoints = 0.0;
        int pointsADebiter = 0;
        if (utiliserPoints && context != null) {
            ServiceUtilisateur serviceUtilisateur = new ServiceUtilisateur(context);
            Utilisateur u = serviceUtilisateur.getUtilisateurParId(idClient);
            int pointsDispo = (u != null) ? Math.max(0, u.getPoints()) : 0;
            if (pointsDispo > 0) {
                double equivalentDollars = pointsDispo * Constantes.VALEUR_DOLLAR_PAR_POINT;
                rabaisPoints = Math.min(equivalentDollars, montantAvantRabais);
                pointsADebiter = (equivalentDollars <= montantAvantRabais)
                        ? pointsDispo
                        : (int) Math.min(pointsDispo, Math.ceil(rabaisPoints / Constantes.VALEUR_DOLLAR_PAR_POINT));
            }
        }

        final int finalPointsADebiter = pointsADebiter;
        final double total = Math.max(0.0, montantAvantRabais - rabaisPoints);

        try {
            JSONObject payload = new JSONObject();
            payload.put("utilisateur_id", idClient);
            payload.put("frais_livraison", fraisLivraison);
            payload.put("rabais_points", rabaisPoints);
            payload.put("total", total);

            JSONArray tableauArticles = new JSONArray();
            for (ArticleCommande article : articles) {
                JSONObject ligne = new JSONObject();
                Produit p = article.getProduit();
                ligne.put("produit_id", p != null ? p.getId() : 0);
                ligne.put("quantite", article.getQuantite());
                // Réconciliation de la taille : on transmet la taille et le prix unitaire ajusté
                ligne.put("taille", article.getTaille() != null ? article.getTaille() : "");
                double prixUnitaire = (p != null) ? p.getPrixParTaille(article.getTaille()) : 0.0;
                ligne.put("prix_unitaire", prixUnitaire);
                tableauArticles.put(ligne);
            }
            payload.put("articles", tableauArticles);

            apiClient.post("commandes.php", payload, new Callback<String>() {
                @Override
                public void onSucces(String resultat) {
                    long idCommande = -1;
                    try {
                        JSONObject reponse = new JSONObject(resultat);
                        idCommande = reponse.optLong("id", -1);
                    } catch (Exception ignored) {
                    }

                    // Enregistrer également dans la base locale (avec conservation de la taille)
                    enregistrerCommandeLocale(idClient, articles, total, idCommande);
                    if (finalPointsADebiter > 0 && context != null) {
                        new ServiceUtilisateur(context).debiterPoints(idClient, finalPointsADebiter);
                    }
                    attribuerPointsFidelite(idClient, finalSousTotal);

                    if (callback != null) {
                        callback.onSucces(idCommande > 0 ? idCommande : System.currentTimeMillis());
                    }
                }

                @Override
                public void onErreur(String message) {
                    // Repli : enregistrement dans la base locale si le serveur est inaccessible
                    long idLocal = passerCommande(idClient, articles, fraisLivraison, utiliserPoints);
                    if (callback != null) {
                        callback.onSucces(idLocal);
                    }
                }
            });

        } catch (Exception e) {
            long idLocal = passerCommande(idClient, articles, fraisLivraison, utiliserPoints);
            if (callback != null) {
                callback.onSucces(idLocal);
            }
        }
    }

    public void getCommandesUtilisateurAsync(int idClient, Callback<List<Commande>> callback) {
        apiClient.get("commandes.php?utilisateur_id=" + idClient, new Callback<String>() {
            @Override
            public void onSucces(String resultat) {
                try {
                    JSONArray array = new JSONArray(resultat);
                    List<Commande> commandesDistantes = new ArrayList<>();
                    ServiceProduits serviceProduits = new ServiceProduits(context);

                    for (int i = 0; i < array.length(); i++) {
                        JSONObject obj = array.getJSONObject(i);
                        int id = obj.optInt("id", 0);
                        double montant = obj.optDouble("total", 0.0);
                        String statut = obj.optString("statut", "En attente");
                        String date = obj.optString("date_commande", "");

                        Commande c = new Commande(id, idClient, montant, statut, date);

                        // Si les articles de la commande sont inclus
                        if (obj.has("articles")) {
                            JSONArray articlesJson = obj.getJSONArray("articles");
                            for (int j = 0; j < articlesJson.length(); j++) {
                                JSONObject artObj = articlesJson.getJSONObject(j);
                                int produitId = artObj.optInt("produit_id", 0);
                                int qte = artObj.optInt("quantite", 1);
                                String taille = artObj.optString("taille", null);
                                Produit p = serviceProduits.obtenirProduitParId(produitId);
                                if (p != null) {
                                    c.ajouterArticle(new ArticleCommande(p, qte, taille));
                                }
                            }
                        }
                        commandesDistantes.add(c);
                    }

                    if (!commandesDistantes.isEmpty()) {
                        callback.onSucces(commandesDistantes);
                    } else {
                        callback.onSucces(dataBaseManager.obtenirCommandesParClient(idClient));
                    }
                } catch (Exception e) {
                    callback.onSucces(dataBaseManager.obtenirCommandesParClient(idClient));
                }
            }

            @Override
            public void onErreur(String message) {
                callback.onSucces(dataBaseManager.obtenirCommandesParClient(idClient));
            }
        });
    }

    // -----------------------------------------------------------------------
    // Méthodes synchrones (fonctionnement local DataBaseManager)
    // -----------------------------------------------------------------------

    public long passerCommande(int idClient, List<ArticleCommande> articles) {
        return passerCommande(idClient, articles, 5.00, false);
    }

    public long passerCommande(int idClient, List<ArticleCommande> articles, double fraisLivraison) {
        return passerCommande(idClient, articles, fraisLivraison, false);
    }

    public long passerCommande(int idClient, List<ArticleCommande> articles, double fraisLivraison, boolean utiliserPoints) {
        if (articles == null || articles.isEmpty()) {
            return -1;
        }

        double sousTotal = 0;
        for (ArticleCommande article : articles) {
            sousTotal += article.getSousTotal();
        }

        double montantAvantRabais = sousTotal + (sousTotal > 0 ? fraisLivraison : 0.0);
        double rabaisPoints = 0.0;
        int pointsADebiter = 0;

        if (utiliserPoints && context != null) {
            ServiceUtilisateur serviceUtilisateur = new ServiceUtilisateur(context);
            Utilisateur u = serviceUtilisateur.getUtilisateurParId(idClient);
            int pointsDispo = (u != null) ? Math.max(0, u.getPoints()) : 0;
            if (pointsDispo > 0) {
                double equivalentDollars = pointsDispo * Constantes.VALEUR_DOLLAR_PAR_POINT;
                rabaisPoints = Math.min(equivalentDollars, montantAvantRabais);
                pointsADebiter = (equivalentDollars <= montantAvantRabais)
                        ? pointsDispo
                        : (int) Math.min(pointsDispo, Math.ceil(rabaisPoints / Constantes.VALEUR_DOLLAR_PAR_POINT));
            }
        }

        double total = Math.max(0.0, montantAvantRabais - rabaisPoints);
        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.CANADA).format(new Date());
        long idCommande = dataBaseManager.insererCommande(idClient, total, "En attente", date);

        if (idCommande != -1) {
            for (ArticleCommande article : articles) {
                dataBaseManager.insererArticleCommande((int) idCommande,
                        article.getProduit().getId(), article.getQuantite(), article.getTaille());
            }
            if (pointsADebiter > 0 && context != null) {
                new ServiceUtilisateur(context).debiterPoints(idClient, pointsADebiter);
            }
            attribuerPointsFidelite(idClient, sousTotal);
        }
        return idCommande;
    }

    public List<Commande> getCommandesUtilisateur(int idClient) {
        return dataBaseManager.obtenirCommandesParClient(idClient);
    }

    // -----------------------------------------------------------------------
    // Gestion locale des points et sauvegarde
    // -----------------------------------------------------------------------

    private void enregistrerCommandeLocale(int idClient, List<ArticleCommande> articles, double total, long idDistant) {
        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.CANADA).format(new Date());
        long idCommande = dataBaseManager.insererCommande(idClient, total, "Confirmée", date);
        long idFinal = (idCommande != -1) ? idCommande : idDistant;

        if (idFinal > 0) {
            for (ArticleCommande article : articles) {
                dataBaseManager.insererArticleCommande((int) idFinal,
                        article.getProduit().getId(), article.getQuantite(), article.getTaille());
            }
        }
    }

    private void attribuerPointsFidelite(int idClient, double sousTotal) {
        // Accumulation : 10 $ dépensés = 100 points (10 points par dollar)
        int pointsGagnes = (int) Math.round(sousTotal * Constantes.POINTS_PAR_DOLLAR_DEPENSE);
        if (pointsGagnes > 0 && context != null) {
            ServiceUtilisateur serviceUtilisateur = new ServiceUtilisateur(context);
            serviceUtilisateur.crediterPoints(idClient, pointsGagnes);
        }
    }
}
