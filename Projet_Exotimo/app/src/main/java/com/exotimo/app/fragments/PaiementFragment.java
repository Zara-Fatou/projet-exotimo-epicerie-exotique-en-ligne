package com.exotimo.app.fragments;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.exotimo.app.R;
import com.exotimo.app.modeles.ArticleCommande;
import com.exotimo.app.reseau.Callback;
import com.exotimo.app.services.ServiceCommandes;
import com.exotimo.app.utilitaires.GestionnairePanier;
import com.exotimo.app.utilitaires.GestionnaireSession;
import com.exotimo.app.utilitaires.Validation;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Fragment simulant le paiement par carte bancaire.
 */
public class PaiementFragment extends Fragment {

    private static final String ARG_TOTAL = "arg_total";
    private static final String ARG_UTILISER_POINTS = "arg_utiliser_points";
    private static final String ARG_FRAIS_LIVRAISON = "arg_frais_livraison";

    private double total = 0.0;
    private boolean utiliserPoints = false;
    private double fraisLivraison = 5.00;

    private EditText champNumeroCarte;
    private EditText champExpiration;
    private EditText champCvv;
    private Button btnPayer;
    private TextView tvStatutChargement;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable runnablePaiement;

    public static PaiementFragment newInstance(double total, boolean utiliserPoints, double fraisLivraison) {
        PaiementFragment fragment = new PaiementFragment();
        Bundle args = new Bundle();
        args.putDouble(ARG_TOTAL, total);
        args.putBoolean(ARG_UTILISER_POINTS, utiliserPoints);
        args.putDouble(ARG_FRAIS_LIVRAISON, fraisLivraison);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            total = getArguments().getDouble(ARG_TOTAL, 0.0);
            utiliserPoints = getArguments().getBoolean(ARG_UTILISER_POINTS, false);
            fraisLivraison = getArguments().getDouble(ARG_FRAIS_LIVRAISON, 5.00);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_paiement, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Animation d'entrée
        view.startAnimation(AnimationUtils.loadAnimation(requireContext(), R.anim.apparition));

        TextView toolbarTitle = getActivity() != null ? getActivity().findViewById(R.id.textView6) : null;
        if (toolbarTitle != null) {
            toolbarTitle.setText(R.string.titre_paiement);
        }

        TextView tvMontantPaiement = view.findViewById(R.id.tv_montant_paiement);
        champNumeroCarte = view.findViewById(R.id.champ_numero_carte);
        champExpiration = view.findViewById(R.id.champ_expiration);
        champCvv = view.findViewById(R.id.champ_cvv);
        btnPayer = view.findViewById(R.id.btn_payer);
        tvStatutChargement = view.findViewById(R.id.tv_statut_chargement);

        String montantFormate = String.format(Locale.CANADA, "%.2f $", total);
        tvMontantPaiement.setText(getString(R.string.montant_a_payer_format, montantFormate));

        configurerFormatageChamps();

        btnPayer.setOnClickListener(v -> validerEtTraiterPaiement());
    }

    private void configurerFormatageChamps() {
        // Formatage automatique du numéro de carte avec espaces tous les 4 chiffres
        champNumeroCarte.addTextChangedListener(new TextWatcher() {
            private boolean isFormatting = false;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (isFormatting) return;
                isFormatting = true;

                String digitsOnly = s.toString().replaceAll("[^0-9]", "");
                if (digitsOnly.length() > 16) {
                    digitsOnly = digitsOnly.substring(0, 16);
                }

                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < digitsOnly.length(); i++) {
                    if (i > 0 && i % 4 == 0) {
                        sb.append(" ");
                    }
                    sb.append(digitsOnly.charAt(i));
                }

                String formatted = sb.toString();
                if (!formatted.equals(s.toString())) {
                    champNumeroCarte.setText(formatted);
                    champNumeroCarte.setSelection(formatted.length());
                }
                isFormatting = false;
            }
        });

        // Formatage automatique date expiration MM/AA
        champExpiration.addTextChangedListener(new TextWatcher() {
            private boolean isFormatting = false;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (isFormatting) return;
                isFormatting = true;

                String digitsOnly = s.toString().replaceAll("[^0-9]", "");
                if (digitsOnly.length() > 4) {
                    digitsOnly = digitsOnly.substring(0, 4);
                }

                StringBuilder sb = new StringBuilder();
                if (digitsOnly.length() > 2) {
                    sb.append(digitsOnly.substring(0, 2)).append("/").append(digitsOnly.substring(2));
                } else {
                    sb.append(digitsOnly);
                }

                String formatted = sb.toString();
                if (!formatted.equals(s.toString())) {
                    champExpiration.setText(formatted);
                    champExpiration.setSelection(formatted.length());
                }
                isFormatting = false;
            }
        });
    }

    private void validerEtTraiterPaiement() {
        champNumeroCarte.setError(null);
        champExpiration.setError(null);
        champCvv.setError(null);

        String numeroCarte = champNumeroCarte.getText().toString().trim();
        String expiration = champExpiration.getText().toString().trim();
        String cvv = champCvv.getText().toString().trim();

        if (!Validation.estNumeroCarteValide(numeroCarte)) {
            champNumeroCarte.setError(getString(R.string.erreur_numero_carte));
            champNumeroCarte.requestFocus();
            return;
        }

        if (!Validation.estDateExpirationValide(expiration)) {
            champExpiration.setError(getString(R.string.erreur_expiration));
            champExpiration.requestFocus();
            return;
        }

        if (!Validation.estCvvValide(cvv)) {
            champCvv.setError(getString(R.string.erreur_cvv));
            champCvv.requestFocus();
            return;
        }

        // Désactiver le bouton pour éviter tout double-clic
        btnPayer.setEnabled(false);
        tvStatutChargement.setText(R.string.paiement_en_cours);
        tvStatutChargement.setVisibility(View.VISIBLE);

        // Simulation d'un court délai de traitement (~1,5 s)
        runnablePaiement = () -> creerCommandeEtFinaliser();
        handler.postDelayed(runnablePaiement, 1500);
    }

    private void creerCommandeEtFinaliser() {
        if (!isAdded() || getContext() == null) return;

        Integer idUtilisateur = GestionnaireSession.getIdUtilisateurConnecte(requireContext());
        if (idUtilisateur == null) {
            Toast.makeText(getContext(), R.string.erreur_commande, Toast.LENGTH_SHORT).show();
            btnPayer.setEnabled(true);
            tvStatutChargement.setVisibility(View.GONE);
            return;
        }

        List<ArticleCommande> articles = new ArrayList<>(GestionnairePanier.getArticles());
        if (articles.isEmpty()) {
            Toast.makeText(getContext(), R.string.erreur_commande, Toast.LENGTH_SHORT).show();
            btnPayer.setEnabled(true);
            tvStatutChargement.setVisibility(View.GONE);
            return;
        }

        ServiceCommandes serviceCommandes = new ServiceCommandes(requireContext());

        serviceCommandes.passerCommandeAsync(idUtilisateur, articles, fraisLivraison, utiliserPoints, new Callback<Long>() {
            @Override
            public void onSucces(Long idCommande) {
                if (!isAdded()) return;

                long finalId = (idCommande != null && idCommande > 0) ? idCommande : System.currentTimeMillis();

                // Vider le panier uniquement après le paiement réussi
                GestionnairePanier.viderPanier();

                Toast.makeText(getContext(), R.string.paiement_reussi, Toast.LENGTH_SHORT).show();

                // Remplacer par SuiviCommandeFragment
                if (getParentFragmentManager() != null) {
                    getParentFragmentManager().beginTransaction()
                            .replace(R.id.fragment_container, SuiviCommandeFragment.newInstance((int) finalId))
                            .commit();
                }
            }

            @Override
            public void onErreur(String message) {
                if (!isAdded()) return;

                // En cas d'erreur réseau, ServiceCommandes a déjà un repli local ou on l'exécute localement
                long idLocal = serviceCommandes.passerCommande(idUtilisateur, articles, fraisLivraison, utiliserPoints);
                if (idLocal <= 0) {
                    idLocal = System.currentTimeMillis();
                }

                GestionnairePanier.viderPanier();
                Toast.makeText(getContext(), R.string.paiement_reussi, Toast.LENGTH_SHORT).show();

                if (getParentFragmentManager() != null) {
                    getParentFragmentManager().beginTransaction()
                            .replace(R.id.fragment_container, SuiviCommandeFragment.newInstance((int) idLocal))
                            .commit();
                }
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (runnablePaiement != null) {
            handler.removeCallbacks(runnablePaiement);
            runnablePaiement = null;
        }
    }
}
