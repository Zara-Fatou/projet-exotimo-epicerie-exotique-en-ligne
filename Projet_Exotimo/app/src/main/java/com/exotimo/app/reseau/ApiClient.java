package com.exotimo.app.reseau;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Client HTTP pour communiquer avec l'API PHP hébergée.
 * Exécute les requêtes réseau en arrière-plan et renvoie les réponses
 * sur le thread principal via Callback.
 */
public class ApiClient {

    private static final String BASE_URL_HTTPS = "https://exotimodb.free.je/api/";
    private static final String BASE_URL_HTTP  = "http://exotimodb.free.je/api/";
    private static final int TIMEOUT_MS = 8000;

    private static ApiClient instance;

    private final ExecutorService executeur;
    private final Handler mainHandler;

    private ApiClient() {
        this.executeur = Executors.newFixedThreadPool(4);
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public static synchronized ApiClient getInstance() {
        if (instance == null) {
            instance = new ApiClient();
        }
        return instance;
    }

    public void get(String endpoint, Callback<String> callback) {
        executeur.execute(() -> {
            try {
                String reponse = executerRequete(endpoint, "GET", null);
                posterSucces(callback, reponse);
            } catch (Exception e) {
                posterErreur(callback, e.getMessage());
            }
        });
    }

    public void post(String endpoint, JSONObject corps, Callback<String> callback) {
        executeur.execute(() -> {
            try {
                String payload = (corps != null) ? corps.toString() : null;
                String reponse = executerRequete(endpoint, "POST", payload);
                posterSucces(callback, reponse);
            } catch (Exception e) {
                posterErreur(callback, e.getMessage());
            }
        });
    }

    public void put(String endpoint, JSONObject corps, Callback<String> callback) {
        executeur.execute(() -> {
            try {
                String payload = (corps != null) ? corps.toString() : null;
                String reponse = executerRequete(endpoint, "PUT", payload);
                posterSucces(callback, reponse);
            } catch (Exception e) {
                posterErreur(callback, e.getMessage());
            }
        });
    }

    public void delete(String endpoint, Callback<String> callback) {
        executeur.execute(() -> {
            try {
                String reponse = executerRequete(endpoint, "DELETE", null);
                posterSucces(callback, reponse);
            } catch (Exception e) {
                posterErreur(callback, e.getMessage());
            }
        });
    }

    private String executerRequete(String endpoint, String methode, String corpsJson) throws IOException {
        try {
            return tenterConnexion(BASE_URL_HTTPS + endpoint, methode, corpsJson);
        } catch (IOException e) {
            // Si HTTPS échoue (ex: certificat manquant sur hébergeur gratuit), tenter en HTTP
            return tenterConnexion(BASE_URL_HTTP + endpoint, methode, corpsJson);
        }
    }

    private String tenterConnexion(String urlStr, String methode, String corpsJson) throws IOException {
        URL url = new URL(urlStr);
        HttpURLConnection connexion = (HttpURLConnection) url.openConnection();
        connexion.setRequestMethod(methode);
        connexion.setConnectTimeout(TIMEOUT_MS);
        connexion.setReadTimeout(TIMEOUT_MS);
        connexion.setRequestProperty("Accept", "application/json");

        if (corpsJson != null) {
            connexion.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            connexion.setDoOutput(true);
            try (OutputStream os = connexion.getOutputStream()) {
                os.write(corpsJson.getBytes(StandardCharsets.UTF_8));
            }
        }

        int code = connexion.getResponseCode();
        InputStreamReader flux = new InputStreamReader(
                code >= 400 ? connexion.getErrorStream() : connexion.getInputStream(),
                StandardCharsets.UTF_8
        );

        BufferedReader lecteur = new BufferedReader(flux);
        StringBuilder resultat = new StringBuilder();
        String ligne;
        while ((ligne = lecteur.readLine()) != null) {
            resultat.append(ligne);
        }
        lecteur.close();
        connexion.disconnect();

        if (code >= 400) {
            throw new IOException("Erreur serveur (" + code + ") : " + resultat);
        }

        return resultat.toString();
    }

    private <T> void posterSucces(Callback<T> callback, T resultat) {
        if (callback != null) {
            mainHandler.post(() -> callback.onSucces(resultat));
        }
    }

    private <T> void posterErreur(Callback<T> callback, String message) {
        if (callback != null) {
            mainHandler.post(() -> callback.onErreur(message));
        }
    }
}

