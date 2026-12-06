package com.exotimo.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.widget.TextView;
import com.exotimo.app.R;
import com.exotimo.app.modeles.Utilisateur;
import com.exotimo.app.reseau.Callback;
import com.exotimo.app.services.ServiceUtilisateur;
import com.exotimo.app.utilitaires.Constantes;

import java.util.Locale;

public class PointFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_points, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TextView toolbarTitle = getActivity() != null ? getActivity().findViewById(R.id.textView6) : null;
        if (toolbarTitle != null) {
            toolbarTitle.setText(R.string.mes_points);
        }

        TextView valeurPoints = view.findViewById(R.id.valeur_points);
        TextView valeurEquivalent = view.findViewById(R.id.valeur_equivalent_dollars);
        ServiceUtilisateur service = new ServiceUtilisateur(requireContext());
        Utilisateur user = service.getUtilisateurConnecte();

        int points = (user != null) ? user.getPoints() : 0;
        afficherSoldePoints(valeurPoints, valeurEquivalent, points);

        // Rafraîchir les informations de l'utilisateur
        service.getUtilisateurConnecteAsync(new Callback<Utilisateur>() {
            @Override
            public void onSucces(Utilisateur distant) {
                if (!isAdded()) return;
                if (distant != null) {
                    afficherSoldePoints(valeurPoints, valeurEquivalent, distant.getPoints());
                }
            }

            @Override
            public void onErreur(String message) {
                // Maintien de la valeur locale
            }
        });
    }

    private void afficherSoldePoints(TextView tvPoints, TextView tvEquivalent, int points) {
        tvPoints.setText(String.valueOf(points));
        if (tvEquivalent != null) {
            double equivalent = points * Constantes.VALEUR_DOLLAR_PAR_POINT;
            tvEquivalent.setText(String.format(Locale.CANADA, "Équivalent : %.2f $", equivalent));
        }
    }
}
