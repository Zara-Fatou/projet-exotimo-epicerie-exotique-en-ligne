package com.exotimo.app;

import com.exotimo.app.utilitaires.Validation;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ValidationTest {

    @Test
    public void testNomValide() {
        assertTrue(Validation.estNomValide("Fatou"));
        assertTrue(Validation.estNomValide("Jean-Pierre"));
        assertTrue(Validation.estNomValide("Kouamé N'guessan"));
        assertTrue(Validation.estNomValide("Amadou"));

        assertFalse(Validation.estNomValide(null));
        assertFalse(Validation.estNomValide(""));
        assertFalse(Validation.estNomValide("   "));
        assertFalse(Validation.estNomValide("1234"));
        assertFalse(Validation.estNomValide("Fatou@123"));
    }

    @Test
    public void testEmailValide() {
        assertTrue(Validation.estEmailValide("test@exotimo.com"));
        assertTrue(Validation.estEmailValide("zara.fatou@gmail.ca"));
        assertTrue(Validation.estEmailValide("client+promo@domaine.org"));

        assertFalse(Validation.estEmailValide(null));
        assertFalse(Validation.estEmailValide(""));
        assertFalse(Validation.estEmailValide("invalide"));
        assertFalse(Validation.estEmailValide("test@"));
        assertFalse(Validation.estEmailValide("@domaine.com"));
    }

    @Test
    public void testMotDePasseValide() {
        assertTrue(Validation.estMotDePasseValide("secret123"));
        assertTrue(Validation.estMotDePasseValide("123456")); // 6 caractères minimum

        assertFalse(Validation.estMotDePasseValide(null));
        assertFalse(Validation.estMotDePasseValide(""));
        assertFalse(Validation.estMotDePasseValide("12345")); // trop court (<6)
        assertFalse(Validation.estMotDePasseValide("a".repeat(31))); // trop long (>30)
    }

    @Test
    public void testTelephoneValide() {
        assertTrue(Validation.estTelephoneValide("514-123-4567"));
        assertTrue(Validation.estTelephoneValide("+1 514 123 4567"));
        assertTrue(Validation.estTelephoneValide("0123456789"));

        assertFalse(Validation.estTelephoneValide(null));
        assertFalse(Validation.estTelephoneValide(""));
        assertFalse(Validation.estTelephoneValide("123")); // trop court (<10 chiffres)
        assertFalse(Validation.estTelephoneValide("abcdefghijk"));
    }

    @Test
    public void testCartePaiementValide() {
        assertTrue(Validation.estNumeroCarteValide("4532 1234 5678 9012"));
        assertTrue(Validation.estNumeroCarteValide("4532123456789012"));
        assertFalse(Validation.estNumeroCarteValide(null));
        assertFalse(Validation.estNumeroCarteValide("1234 5678"));
        assertFalse(Validation.estNumeroCarteValide("4532 1234 5678 abcd"));

        assertTrue(Validation.estDateExpirationValide("08/28"));
        assertTrue(Validation.estDateExpirationValide("12/30"));
        assertFalse(Validation.estDateExpirationValide(null));
        assertFalse(Validation.estDateExpirationValide("13/28"));
        assertFalse(Validation.estDateExpirationValide("00/28"));
        assertFalse(Validation.estDateExpirationValide("8/28"));

        assertTrue(Validation.estCvvValide("123"));
        assertFalse(Validation.estCvvValide(null));
        assertFalse(Validation.estCvvValide("12"));
        assertFalse(Validation.estCvvValide("1234"));
        assertFalse(Validation.estCvvValide("12a"));
    }
}
