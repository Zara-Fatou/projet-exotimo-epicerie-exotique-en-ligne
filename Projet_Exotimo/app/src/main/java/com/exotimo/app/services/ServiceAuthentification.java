package com.exotimo.app.services;

import com.exotimo.app.modeles.Utilisateur;

import java.util.HashMap;
import java.util.Map;

public class ServiceAuthentification {

    private final Map<String, String> utilisateursBDD = new HashMap<>();

    public ServiceAuthentification(){
        initialiserUtilisateursDemo();
    }
    

    private void initialiserUtilisateursDemo() {

        // email 	-> motDePasse
        utilisateursBDD.put("[EMAIL_ADDRESS]", "Motdepasse1");
        utilisateursBDD.put("[EMAIL_ADDRESS]", "ExotimoPass");

    }

}
