package com.exotimo.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.exotimo.app.R;
import com.exotimo.app.modeles.Utilisateur;
import com.exotimo.app.reseau.Callback;
import com.exotimo.app.services.ServiceUtilisateur;
import com.exotimo.app.utilitaires.GestionnaireSession;

public class HomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getActivity() != null) {
            TextView toolbarTitle = getActivity().findViewById(R.id.textView6);
            if (toolbarTitle != null) {
                toolbarTitle.setText(R.string.app_name);
            }
        }

        // Coins arrondis sur les images des cartes et du logo
        ImageView logoAccueil = view.findViewById(R.id.logo_accueil);
        ImageView imgEpicerie = view.findViewById(R.id.img_epicerie_accueil);
        ImageView imgResto = view.findViewById(R.id.img_resto_accueil);
        if (logoAccueil != null) logoAccueil.setClipToOutline(true);
        if (imgEpicerie != null) imgEpicerie.setClipToOutline(true);
        if (imgResto != null) imgResto.setClipToOutline(true);

        View zoneBienvenue = view.findViewById(R.id.zone_bienvenue);
        View zoneAuth = view.findViewById(R.id.zone_auth);
        TextView tvBienvenue = view.findViewById(R.id.tv_bienvenue);
        Button btnVoirMenu = view.findViewById(R.id.btn_voir_menu);
        Button btnConnexion = view.findViewById(R.id.btn_connexion);
        Button btnInscription = view.findViewById(R.id.btn_inscription);

        Integer idUtilisateur = GestionnaireSession.getIdUtilisateurConnecte(requireContext());
        if (idUtilisateur != null) {
            if (zoneAuth != null) zoneAuth.setVisibility(View.GONE);
            if (zoneBienvenue != null) zoneBienvenue.setVisibility(View.VISIBLE);

            ServiceUtilisateur serviceUtilisateur = new ServiceUtilisateur(requireContext());
            Utilisateur localUser = serviceUtilisateur.getUtilisateurParId(idUtilisateur);
            afficherMessageBienvenue(tvBienvenue, localUser);

            serviceUtilisateur.getUtilisateurConnecteAsync(new Callback<Utilisateur>() {
                @Override
                public void onSucces(Utilisateur distant) {
                    if (!isAdded()) return;
                    afficherMessageBienvenue(tvBienvenue, distant);
                }

                @Override
                public void onErreur(String message) {
                    // Conserver le message déjà affiché
                }
            });
        } else {
            if (zoneBienvenue != null) zoneBienvenue.setVisibility(View.GONE);
            if (zoneAuth != null) zoneAuth.setVisibility(View.VISIBLE);
        }

        if (btnVoirMenu != null) {
            btnVoirMenu.setOnClickListener(v -> {
                getParentFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, new ChoixServiceFragment())
                        .addToBackStack(null)
                        .commit();
            });
        }

        if (btnConnexion != null) {
            btnConnexion.setOnClickListener(v -> {
                getParentFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, new LoginFragment())
                        .addToBackStack(null)
                        .commit();
            });
        }

        if (btnInscription != null) {
            btnInscription.setOnClickListener(v -> {
                getParentFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, new SignUpFragment())
                        .addToBackStack(null)
                        .commit();
            });
        }
    }

    private void afficherMessageBienvenue(TextView tvBienvenue, Utilisateur utilisateur) {
        if (tvBienvenue == null || !isAdded()) return;
        if (utilisateur != null && utilisateur.getNom() != null && !utilisateur.getNom().trim().isEmpty()) {
            tvBienvenue.setText(getString(R.string.bienvenue_utilisateur, utilisateur.getNom().trim()));
        } else {
            tvBienvenue.setText(R.string.bienvenue_generique);
        }
    }
}
