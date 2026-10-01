package com.exotimo.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.exotimo.app.R;
import com.exotimo.app.databinding.FragmentChoixServiceBinding;
import com.exotimo.app.utilitaires.GestionnaireSession;
import android.widget.TextView;
import com.exotimo.app.utilitaires.TypeService;
import com.exotimo.app.ui.MainActivity;

public class ChoixServiceFragment extends Fragment {

    private FragmentChoixServiceBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentChoixServiceBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getActivity() != null) {
            TextView toolbarTitle = getActivity().findViewById(R.id.textView6);
            if (toolbarTitle != null) {
                toolbarTitle.setText(R.string.titre_choix_service);
            }
        }

        // Bouton Epicerie
        binding.carteEpicerie.setOnClickListener(v -> {
            GestionnaireSession.setServiceChoisi(TypeService.EPICERIE);
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToCatalogue();
            }
        });

        // Bouton Traiteur
        binding.carteRestaurant.setOnClickListener(v -> {
            GestionnaireSession.setServiceChoisi(TypeService.RESTAURANT);
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToCatalogue();
            }
        });
    }
}
