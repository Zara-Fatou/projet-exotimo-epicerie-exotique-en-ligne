package com.exotimo.app.utilitaires;

import android.text.TextUtils;

import java.util.regex.Pattern;
public class Validation {

    // Lettres (avec accents), espaces et traits d'union - pour nom, prénom, adresse...
    private static final Pattern PATTERN_TEXTE =
            Pattern.compile("^[A-Za-zÀ-ÿ]+([ '-][A-Za-zÀ-ÿ]+)*$");

    // Chiffres, espaces et traits d'union - pour le téléphone
    private static final Pattern PATTERN_TELEPHONE =
            Pattern.compile("^[0-9]+([ -][0-9]+)*$");

    private static final Pattern PATTERN_EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    public static boolean estTexteValide(String valeur, int longueurMax) {
        if (TextUtils.isEmpty(valeur)) return false;
        if (valeur.trim().length() > longueurMax) return false;
        return PATTERN_TEXTE.matcher(valeur.trim()).matches();
    }

    public static boolean estTelephoneValide(String telephone) {
        if (TextUtils.isEmpty(telephone)) return false;
        if (telephone.trim().length() > Constantes.LONGUEUR_MAX_TELEPHONE) return false;
        return PATTERN_TELEPHONE.matcher(telephone.trim()).matches();
    }

    public static boolean estEmailValide(String email) {
        if (TextUtils.isEmpty(email)) return false;
        if (email.trim().length() > Constantes.LONGUEUR_MAX_EMAIL) return false;
        return PATTERN_EMAIL.matcher(email.trim()).matches();
    }

    public static boolean estMotDePasseValide(String motDePasse) {
        if (TextUtils.isEmpty(motDePasse)) return false;
        int longueur = motDePasse.length();
        return longueur >= Constantes.LONGUEUR_MIN_MOT_DE_PASSE
                && longueur <= Constantes.LONGUEUR_MAX_MOT_DE_PASSE;
    }

    public static boolean estNomValide(String nom) {
        return estTexteValide(nom, Constantes.LONGUEUR_MAX_NOM);

    }

    public static boolean estAdresseValide(String adresse) {
        return estTexteValide(adresse, Constantes.LONGUEUR_MAX_ADRESSE);
    }
}
