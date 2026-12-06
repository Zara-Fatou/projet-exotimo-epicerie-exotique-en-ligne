package com.exotimo.app.ui;


import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;

import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.exotimo.app.R;
import com.exotimo.app.fragments.CatalogueFragment;
import com.exotimo.app.fragments.HomeFragment;
import com.exotimo.app.fragments.OrdersFragment;
import com.exotimo.app.fragments.PanierFragment;
import com.exotimo.app.fragments.PointFragment;
import com.exotimo.app.fragments.ProfilFragment;
import com.exotimo.app.fragments.ChoixServiceFragment;
import com.exotimo.app.utilitaires.GestionnaireSession;
import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {



    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SharedPreferences prefsApp = getSharedPreferences("preferences_app", MODE_PRIVATE);
        boolean themeSombre = prefsApp.getBoolean("theme_sombre", false);
        AppCompatDelegate.setDefaultNightMode(
                themeSombre ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );
        super.onCreate(savedInstanceState);
        GestionnaireSession.initialiser(this);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);


        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }



        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navView = findViewById(R.id.nav_view);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar, R.string.ouvrir, R.string.fermer);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navView.setNavigationItemSelectedListener(this);

        ImageView iconProfilToolbar = findViewById(R.id.icon_profil_toolbar);
        if (iconProfilToolbar != null) {
            iconProfilToolbar.setOnClickListener(v -> {
                if (GestionnaireSession.estConnecte()) {
                    navigateToProfile();
                }
            });
        }

        if (savedInstanceState == null){
            if (GestionnaireSession.estConnecte()) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new ChoixServiceFragment())
                        .commit();
            } else {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new HomeFragment())
                        .commit();
            }
            navView.setCheckedItem(R.id.nav_accueil);
        }

        updateMenuVisibility();
    }

    public void updateMenuVisibility() {
        NavigationView navView = findViewById(R.id.nav_view);
        if (navView != null) {
            Menu menu = navView.getMenu();
            boolean estConnecte = GestionnaireSession.estConnecte();

            if (menu.findItem(R.id.nav_catalogue) != null) menu.findItem(R.id.nav_catalogue).setVisible(estConnecte);
            if (menu.findItem(R.id.nav_panier) != null) menu.findItem(R.id.nav_panier).setVisible(estConnecte);
            if (menu.findItem(R.id.nav_commandes) != null) menu.findItem(R.id.nav_commandes).setVisible(estConnecte);
            if (menu.findItem(R.id.nav_points) != null) menu.findItem(R.id.nav_points).setVisible(estConnecte);
            if (menu.findItem(R.id.nav_profil) != null) menu.findItem(R.id.nav_profil).setVisible(estConnecte);
            if (menu.findItem(R.id.nav_parametres) != null) menu.findItem(R.id.nav_parametres).setVisible(estConnecte);
            if (menu.findItem(R.id.nav_deconnexion) != null) menu.findItem(R.id.nav_deconnexion).setVisible(estConnecte);
        }
        
        ImageView iconProfilToolbar = findViewById(R.id.icon_profil_toolbar);
        if (iconProfilToolbar != null) {
            iconProfilToolbar.setVisibility(GestionnaireSession.estConnecte() ? View.VISIBLE : View.GONE);
        }
    }

    /**
     * Appel quand l'utilisateur clique sur un item du menu tiroir.
     * Determine quel Fragment afficher selon l'item selectionne, puis ferme le tiroir.
     */
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {

        Fragment fragment = null;
        int id = item.getItemId();

        if (id==R.id.nav_accueil){
            fragment = new HomeFragment();
        }else if (id==R.id.nav_catalogue){
            fragment = new ChoixServiceFragment();
        } else if (id==R.id.nav_panier) {
            fragment = new PanierFragment();
        } else if (id==R.id.nav_commandes) {
            fragment = new OrdersFragment();
        } else if (id==R.id.nav_points){
            fragment = new PointFragment();
        } else if (id==R.id.nav_profil) {
            navigateToProfile();
            drawerLayout.closeDrawers();
            return true;
        } else if (id==R.id.nav_parametres) {
            startActivity(new Intent(this, ParametresActivity.class));
            drawerLayout.closeDrawers();
            return true;
        } else if (id==R.id.nav_deconnexion) {
            logout();
            return true;
        }

        if (fragment != null){
            chargerFragment(fragment);
        }


        drawerLayout.closeDrawers();
        return true;
    }


    /**
     * Remplace le contenu du conteneur (fragment_container) par le Fragment donné.
     */
    private void chargerFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    /**
     * Si le tiroir est ouvert, le bouton retour le ferme au lieu de quitter l'ecran.
     */
    @Override
    public void onBackPressed(){


        if (drawerLayout.isDrawerOpen(GravityCompat.START)){
            drawerLayout.closeDrawers();
        }else {
            super.onBackPressed();
        }
    }

    
    /**
     * Méthode appelée depuis LoginFragment pour lancer l'activité principale
     */
    public void demarrerMainActivity() {
        // On démarre l'activité principale
        // Ici c'est déjà la MainActivity, donc on ne fait rien de spécial
        // On pourrait fermer l'activité de connexion si elle existait
    }

    /**
     * Méthode appelée depuis LoginFragment pour afficher un message
     */
    public void afficherMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    public void navigateToCatalogue() {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, new CatalogueFragment())
                .addToBackStack(null)
                .commit();
    }

    public void navigateToCart() {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, new PanierFragment())
                .addToBackStack(null)
                .commit();
    }

    public void navigateToOrders() {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, new OrdersFragment())
                .addToBackStack(null)
                .commit();
    }

    public void navigateToPoints() {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, new PointFragment())
                .addToBackStack(null)
                .commit();
    }

    public void navigateToProfile() {
        startActivity(new Intent(this, ParametresActivity.class));
    }

    public void logout() {
        GestionnaireSession.deconnecter(this);
        updateMenuVisibility();
        chargerFragment(new HomeFragment());
        Toast.makeText(this, "Vous avez été déconnecté", Toast.LENGTH_SHORT).show();
    }




}
