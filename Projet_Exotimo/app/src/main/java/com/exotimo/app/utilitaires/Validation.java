package com.exotimo.app.utilitaires;

import java.util.regex.Pattern;

public final class Validation {

    private Validation() {}

    // Nom de personne : lettres, espaces, apostrophes, traits d'union
    private static final Pattern PATTERN_NOM =
            Pattern.compile("^[\\p{L}]+([ '’-][\\p{L}]+)*$");

    // Nom d'entreprise : autorise aussi chiffres, & et points
    private static final Pattern PATTERN_ENTREPRISE =
            Pattern.compile("^[\\p{L}\\p{N}][\\p{L}\\p{N} &.'’-]*$");

    // Adresse : lettres, chiffres, espaces et ponctuation courante
    private static final Pattern PATTERN_ADRESSE =
            Pattern.compile("^[\\p{L}\\p{N}][\\p{L}\\p{N} ,.'’#/-]*$");

    private static final Pattern PATTERN_TELEPHONE =
            Pattern.compile("^\\+?[0-9 ()-]+$");

    private static final Pattern PATTERN_EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static boolean correspond(String valeur, int longueurMax, Pattern pattern) {
        if (valeur == null || valeur.trim().isEmpty()) return false;
        String v = valeur.trim();
        return v.length() <= longueurMax && pattern.matcher(v).matches();
    }

    public static boolean estNomValide(String nom) {
        return correspond(nom, Constantes.LONGUEUR_MAX_NOM, PATTERN_NOM);
    }

    public static boolean estNomEntrepriseValide(String nom) {
        return correspond(nom, Constantes.LONGUEUR_MAX_NOM, PATTERN_ENTREPRISE);
    }

    public static boolean estAdresseValide(String adresse) {
        return correspond(adresse, Constantes.LONGUEUR_MAX_ADRESSE, PATTERN_ADRESSE);
    }

    public static boolean estEmailValide(String email) {
        return correspond(email, Constantes.LONGUEUR_MAX_EMAIL, PATTERN_EMAIL);
    }

    public static boolean estTelephoneValide(String telephone) {
        if (!correspond(telephone, Constantes.LONGUEUR_MAX_TELEPHONE, PATTERN_TELEPHONE)) {
            return false;
        }
        int chiffres = telephone.replaceAll("\\D", "").length();
        return chiffres >= 10 && chiffres <= 15;
    }

    public static boolean estMotDePasseValide(String motDePasse) {
        if (motDePasse == null) return false;
        int longueur = motDePasse.length();
        return longueur >= Constantes.LONGUEUR_MIN_MOT_DE_PASSE
                && longueur <= Constantes.LONGUEUR_MAX_MOT_DE_PASSE;
    }

    public static boolean estNumeroCarteValide(String numero) {
        if (numero == null) return false;
        String nettoye = numero.replaceAll("\\s+", "");
        return nettoye.matches("^[0-9]{16}$");
    }

    public static boolean estDateExpirationValide(String dateExp) {
        if (dateExp == null) return false;
        String nettoye = dateExp.trim();
        if (!nettoye.matches("^(0[1-9]|1[0-2])/[0-9]{2}$")) {
            return false;
        }
        return true;
    }

    public static boolean estCvvValide(String cvv) {
        if (cvv == null) return false;
        String nettoye = cvv.trim();
        return nettoye.matches("^[0-9]{3}$");
    }
}