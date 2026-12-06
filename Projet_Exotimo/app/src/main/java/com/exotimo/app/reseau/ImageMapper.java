package com.exotimo.app.reseau;

import android.content.Context;

import com.exotimo.app.R;
import com.exotimo.app.modeles.Produit;

import java.util.Locale;

/**
 * Permet d'associer le nom d'une image de la base de données à une ressource drawable.
 */
public class ImageMapper {

    /**
     * Retourne l'identifiant drawable correspondant au nom d'image ou une image par défaut.
     */
    public static int obtenirImageResId(Context context, String nomImage, String categorie) {
        if (context != null && nomImage != null && !nomImage.trim().isEmpty()) {
            String netoye = nomImage.trim().toLowerCase(Locale.ROOT);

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

