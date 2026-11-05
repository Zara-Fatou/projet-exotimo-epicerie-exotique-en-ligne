package com.exotimo.app.reseau;

import android.content.Context;

import com.exotimo.app.R;
import com.exotimo.app.modeles.Produit;

/**
 * Utilitaire de réconciliation pour convertir les noms d'images
 * stockés dans MySQL (chaîne de caractères ou URL) en identifiants
 * de ressources locales Android (R.drawable.*).
 */
public class ImageMapper {

    /**
     * Recherche la ressource drawable correspondant au nom fourni par l'API.
     * En cas d'absence, renvoie une image par défaut selon la catégorie.
     */
    public static int obtenirImageResId(Context context, String nomImage, String categorie) {
        if (context != null && nomImage != null && !nomImage.trim().isEmpty()) {
            String netoye = nomImage.trim().toLowerCase();

            // Si c'est un chemin ou une URL, ne garder que le nom du fichier
            int slash = netoye.lastIndexOf('/');
            if (slash >= 0 && slash < netoye.length() - 1) {
                netoye = netoye.substring(slash + 1);
            }

            // Retirer l'extension de fichier (.jpg, .png, etc.)
            int point = netoye.lastIndexOf('.');
            if (point > 0) {
                netoye = netoye.substring(0, point);
            }

            // Normaliser les caractères spéciaux
            netoye = netoye.replaceAll("[^a-z0-9_]", "_");

            try {
                int resId = context.getResources().getIdentifier(netoye, "drawable", context.getPackageName());
                if (resId != 0) {
                    return resId;
                }
            } catch (Exception ignored) {
            }
        }

        // Image de secours selon la catégorie
        if (Produit.CATEGORIE_REPAS.equalsIgnoreCase(categorie)) {
            return R.drawable.photo_resto;
        } else {
            return R.drawable.photo_epicerie;
        }
    }
}

