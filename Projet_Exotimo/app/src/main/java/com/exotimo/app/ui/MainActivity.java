package com.exotimo.app.ui;


import android.os.Bundle;
import android.view.MenuItem;
import androidx.appcompat.widget.Toolbar;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.exotimo.app.R;
import com.exotimo.app.fragments.CatalogueFragment;
import com.exotimo.app.fragments.HomeFragment;
import com.exotimo.app.fragments.OrdersFragment;
import com.exotimo.app.fragments.PanierFragment;
import com.exotimo.app.fragments.PointFragment;
import com.exotimo.app.fragments.ProfilFragment;
import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {



    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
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

        if (savedInstanceState == null){
            chargerFragment(new HomeFragment());
            navView.setCheckedItem(R.id.nav_accueil);
        }



        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.drawer_layout), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (savedInstanceState == null){
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new HomeFragment())
                    .commit();

            navView.setCheckedItem(R.id.nav_accueil);
        }
    }

    /**
     * AppelÃ©e quand l'utilisateur clique sur un item du menu tiroir.
     * DÃ©termine quel Fragment afficher selon l'item sÃ©lectionnÃ©, puis ferme le tiroir.
     */
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {

        Fragment fragment = null;
        int id = item.getItemId();

        if (id==R.id.nav_accueil){
            fragment = new HomeFragment();
        }else if (id==R.id.nav_catalogue){
            fragment = new CatalogueFragment();
        } else if (id==R.id.nav_panier) {
            fragment = new PanierFragment();
        } else if (id==R.id.nav_commandes) {
            fragment = new OrdersFragment();
        } else if (id==R.id.nav_points){
            fragment = new PointFragment();
        } else if (id==R.id.nav_profil) {
            fragment = new ProfilFragment();
        } else if (id==R.id.nav_parametres) {

            // TODO: Ã©cran ParamÃ¨tres, Ã  crÃ©er plus tard

        } else if (id==R.id.nav_deconnexion) {
            //TODO : GestionnaireSession a complter.

        }

        if (fragment != null){
            chargerFragment(fragment);
        }


        drawerLayout.closeDrawers();
        return true;
    }


    /**
     * Remplace le contenu du conteneur (fragment_container) par le Fragment donnÃ©.
     */
    private void chargerFragment(Fragment fragment){
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container,fragment)
                .commit();
    }

    /**
     * Si le tiroir est ouvert, le bouton retour le ferme au lieu de quitter l'Ã©cran.
     */
    @Override
    public void onBackPressed(){


        if (drawerLayout.isDrawerOpen(GravityCompat.START)){
            drawerLayout.closeDrawers();
        }else {
            super.onBackPressed();
        }
    }




}
