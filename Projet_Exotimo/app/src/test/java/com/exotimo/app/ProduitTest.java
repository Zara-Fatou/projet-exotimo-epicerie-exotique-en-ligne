package com.exotimo.app;

import com.exotimo.app.modeles.Epicerie;
import com.exotimo.app.modeles.Produit;
import com.exotimo.app.modeles.Repas;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ProduitTest {

    @Test
    public void testPrixParTailleRepas() {
        Repas repas = new Repas(1, "Poulet Yassa", 20.00, 0, 30);
        assertTrue(repas.estRepas());
        assertFalse(repas.estEpicerie());

        assertEquals(16.00, repas.getPrixParTaille("Petit"), 0.001);  // 20 * 0.8
        assertEquals(20.00, repas.getPrixParTaille("Moyen"), 0.001);  // 20 * 1.0
        assertEquals(24.00, repas.getPrixParTaille("Grand"), 0.001);  // 20 * 1.2

        // Null ou taille inconnue ne doit pas crasher et renvoie le prix de base
        assertEquals(20.00, repas.getPrixParTaille(null), 0.001);
        assertEquals(20.00, repas.getPrixParTaille("Inconnu"), 0.001);
    }

    @Test
    public void testPrixEpicerieFixe() {
        Epicerie epicerie = new Epicerie(2, "Gombo frais", 3.50, 0, "500g");
        assertTrue(epicerie.estEpicerie());
        assertFalse(epicerie.estRepas());

        // L'épicerie ignore la taille
        assertEquals(3.50, epicerie.getPrixParTaille("Grand"), 0.001);
        assertEquals(3.50, epicerie.getPrixParTaille(null), 0.001);
    }

    @Test
    public void testDescriptionRepas() {
        Repas repas = new Repas(3, "Ndole", 18.99, 0, 30, "Feuilles de ndolé aux arachides et crevettes.");
        assertEquals("Feuilles de ndolé aux arachides et crevettes.", repas.getDescription());

        Repas sansDesc = new Repas(4, "Sushi", 18.49, 0, 30);
        assertEquals("", sansDesc.getDescription());
    }
}
