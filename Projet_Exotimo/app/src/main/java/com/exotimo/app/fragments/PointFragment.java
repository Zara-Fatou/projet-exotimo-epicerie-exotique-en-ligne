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
import com.exotimo.app.services.ServiceUtilisateur;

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
        TextView toolbarTitle = getActivity().findViewById(R.id.textView6);
        if (toolbarTitle != null) {
            toolbarTitle.setText(R.string.mes_points);
        }

        TextView valeurPoints = view.findViewById(R.id.valeur_points);
        ServiceUtilisateur service = new ServiceUtilisateur(requireContext());
        Utilisateur user = service.getUtilisateurConnecte();

        if (user != null) {
            valeurPoints.setText(String.valueOf(user.getPoints()));
        } else {
            valeurPoints.setText("0");
        }
    }
}
