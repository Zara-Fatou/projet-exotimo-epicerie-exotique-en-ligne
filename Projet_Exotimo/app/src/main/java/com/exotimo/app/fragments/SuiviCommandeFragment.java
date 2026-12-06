package com.exotimo.app.fragments;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.exotimo.app.R;
import com.exotimo.app.adapters.ArticleSuiviAdapter;
import com.exotimo.app.modeles.Commande;
import com.exotimo.app.reseau.Callback;
import com.exotimo.app.services.ServiceCommandes;
import com.exotimo.app.utilitaires.GestionnaireSession;

import java.util.List;
import java.util.Locale;

/**
 * Fragment affichant le suivi en direct d'une commande passée.
 */
public class SuiviCommandeFragment extends Fragment {

    private static final String ARG_COMMANDE_ID = "arg_commande_id";

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable runnableProgressionAutomatique;

    private int commandeId = -1;
    private Commande commandeCourante;

    private TextView tvNumeroCommande;
    private TextView tvDateCommande;
    private TextView tvStatutCommande;
    private TextView tvTotalSuivi;
    private TextView etapePreparation;
    private TextView etapeEnRoute;
    private TextView etapeLivree;
    private RecyclerView listeArticlesSuivi;
    private Button btnSimulerAvancement;

    public static SuiviCommandeFragment newInstance(int commandeId) {
        SuiviCommandeFragment fragment = new SuiviCommandeFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_COMMANDE_ID, commandeId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            commandeId = getArguments().getInt(ARG_COMMANDE_ID, -1);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_suivi_commande, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Animation d'entrée identique à CatalogueFragment
        view.startAnimation(AnimationUtils.loadAnimation(requireContext(), R.anim.apparition));

        TextView toolbarTitle = getActivity() != null ? getActivity().findViewById(R.id.textView6) : null;
        if (toolbarTitle != null) {
            toolbarTitle.setText(R.string.suivi_de_commande);
        }

        tvNumeroCommande = view.findViewById(R.id.tv_numero_commande);
        tvDateCommande = view.findViewById(R.id.tv_date_commande);
        tvStatutCommande = view.findViewById(R.id.tv_statut_commande);
        tvTotalSuivi = view.findViewById(R.id.tv_total_suivi);
        etapePreparation = view.findViewById(R.id.etape_preparation);
        etapeEnRoute = view.findViewById(R.id.etape_en_route);
        etapeLivree = view.findViewById(R.id.etape_livree);
        listeArticlesSuivi = view.findViewById(R.id.liste_articles_suivi);
        btnSimulerAvancement = view.findViewById(R.id.btn_simuler_avancement);

        listeArticlesSuivi.setLayoutManager(new LinearLayoutManager(getContext()));

        btnSimulerAvancement.setOnClickListener(v -> passerEtapeSuivante());

        chargerDonneesCommande();
    }

    private void chargerDonneesCommande() {
        if (!isAdded() || getContext() == null) return;

        ServiceCommandes serviceCommandes = new ServiceCommandes(requireContext());

        // 1. Chargement immédiat depuis la base SQLite locale
        if (commandeId > 0) {
            commandeCourante = serviceCommandes.getCommandeParId(commandeId);
        }

        // Si non trouvée par id précis (ex. id distant), tenter de chercher dans les commandes du client
        Integer idClient = GestionnaireSession.getIdUtilisateurConnecte(requireContext());
        if (commandeCourante == null && idClient != null) {
            List<Commande> commandesLocales = serviceCommandes.getCommandesUtilisateur(idClient);
            for (Commande c : commandesLocales) {
                if (c.getId() == commandeId) {
                    commandeCourante = c;
                    break;
                }
            }
            if (commandeCourante == null && !commandesLocales.isEmpty()) {
                // Repli sur la commande la plus récente
                commandeCourante = commandesLocales.get(0);
            }
        }

        if (commandeCourante != null) {
            afficherCommande(commandeCourante);
            demarrerSimulationAutomatique();
        }

        // 2. Si la commande n'a pas été trouvée en local, vérifier depuis l'API
        if (commandeCourante == null && idClient != null) {
            serviceCommandes.getCommandesUtilisateurAsync(idClient, new Callback<List<Commande>>() {
                @Override
                public void onSucces(List<Commande> resultat) {
                    if (!isAdded() || resultat == null) return;
                    for (Commande c : resultat) {
                        if (c.getId() == commandeId) {
                            commandeCourante = c;
                            afficherCommande(commandeCourante);
                            demarrerSimulationAutomatique();
                            return;
                        }
                    }
                    if (commandeCourante == null && isAdded()) {
                        Toast.makeText(getContext(), R.string.commande_introuvable, Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onErreur(String message) {
                    if (commandeCourante == null && isAdded()) {
                        Toast.makeText(getContext(), R.string.commande_introuvable, Toast.LENGTH_SHORT).show();
                    }
                }
            });
        } else if (commandeCourante == null && isAdded()) {
            Toast.makeText(getContext(), R.string.commande_introuvable, Toast.LENGTH_SHORT).show();
        }
    }

    private void afficherCommande(Commande commande) {
        if (!isAdded() || commande == null) return;

        tvNumeroCommande.setText(getString(R.string.numero_commande_format, commande.getId()));
        tvDateCommande.setText(getString(R.string.date_commande_format, commande.getDate()));
        tvStatutCommande.setText(commande.getStatut());
        tvTotalSuivi.setText(String.format(Locale.CANADA, "%.2f $", commande.getMontantPaye()));

        ArticleSuiviAdapter adapter = new ArticleSuiviAdapter(commande.getArticles());
        listeArticlesSuivi.setAdapter(adapter);

        mettreAJourIndicateur(commande.getStatut());
    }

    private void mettreAJourIndicateur(String statut) {
        if (!isAdded()) return;

        String statutPreparation = getString(R.string.statut_en_preparation);
        String statutEnRoute = getString(R.string.statut_en_route);
        String statutLivree = getString(R.string.statut_livree);

        int rang = 1;
        if (statutEnRoute.equalsIgnoreCase(statut)) {
            rang = 2;
        } else if (statutLivree.equalsIgnoreCase(statut)) {
            rang = 3;
        } else {
            // "En attente", "Confirmée", ou "En préparation" -> rang 1
            rang = 1;
        }

        appliquerStyleEtape(etapePreparation, rang >= 1);
        appliquerStyleEtape(etapeEnRoute, rang >= 2);
        appliquerStyleEtape(etapeLivree, rang >= 3);
    }

    private void appliquerStyleEtape(TextView tv, boolean active) {
        if (!isAdded() || getContext() == null) return;
        if (active) {
            tv.setBackgroundResource(R.drawable.bg_etape_active);
            tv.setTextColor(ContextCompat.getColor(requireContext(), R.color.creme_ivoire));
        } else {
            tv.setBackgroundResource(R.drawable.bg_etape_inactive);
            tv.setTextColor(ContextCompat.getColor(requireContext(), R.color.texte_secondaire));
        }
    }

    private void passerEtapeSuivante() {
        if (commandeCourante == null || !isAdded() || getContext() == null) return;

        String statutPreparation = getString(R.string.statut_en_preparation);
        String statutEnRoute = getString(R.string.statut_en_route);
        String statutLivree = getString(R.string.statut_livree);

        String statutActuel = commandeCourante.getStatut();
        String nouveauStatut;

        if (statutEnRoute.equalsIgnoreCase(statutActuel)) {
            nouveauStatut = statutLivree;
        } else if (statutLivree.equalsIgnoreCase(statutActuel)) {
            nouveauStatut = statutPreparation;
        } else {
            nouveauStatut = statutEnRoute;
        }

        commandeCourante.setStatut(nouveauStatut);
        tvStatutCommande.setText(nouveauStatut);
        mettreAJourIndicateur(nouveauStatut);

        ServiceCommandes service = new ServiceCommandes(requireContext());
        service.mettreAJourStatutCommande(commandeCourante.getId(), nouveauStatut);
    }

    private void demarrerSimulationAutomatique() {
        if (commandeCourante == null || !isAdded()) return;

        annulerSimulationAutomatique();

        runnableProgressionAutomatique = new Runnable() {
            @Override
            public void run() {
                if (!isAdded() || commandeCourante == null) return;
                String statutLivree = getString(R.string.statut_livree);
                if (!statutLivree.equalsIgnoreCase(commandeCourante.getStatut())) {
                    passerEtapeSuivante();
                    handler.postDelayed(this, 5000);
                }
            }
        };

        // Première transition automatique après 5 secondes
        handler.postDelayed(runnableProgressionAutomatique, 5000);
    }

    private void annulerSimulationAutomatique() {
        if (runnableProgressionAutomatique != null) {
            handler.removeCallbacks(runnableProgressionAutomatique);
            runnableProgressionAutomatique = null;
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        annulerSimulationAutomatique();
    }
}

