package com.example.rhouma.basededonnees;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.rhouma.modele.Voiture;
import com.example.rhouma.modele.Depense;

import java.util.List;

public class Depot {
    private DaoVoiture daoVoiture;
    private DaoDepense daoDepense;
    private LiveData<List<Voiture>> toutesLesVoitures;

    public Depot(Application application) {
        BaseDeDonnees baseDeDonnees = BaseDeDonnees.obtenirBaseDeDonnees(application);
        daoVoiture = baseDeDonnees.daoVoiture();
        daoDepense = baseDeDonnees.daoDepense();
        toutesLesVoitures = daoVoiture.obtenirToutesLesVoitures();
    }

    // -----------------------
    // Opérations Voiture
    // -----------------------
    public LiveData<List<Voiture>> obtenirToutesLesVoitures() {
        return toutesLesVoitures;
    }

    public LiveData<Voiture> obtenirVoitureParId(int voitureId) {
        return daoVoiture.obtenirVoitureParId(voitureId);
    }

    // -----------------------
    // Opérations Dépense
    // -----------------------
    public LiveData<List<Depense>> obtenirDepensesParVoiture(int voitureId) {
        return daoDepense.obtenirDepensesParVoiture(voitureId);
    }

    public LiveData<Double> obtenirTotalDepensesParVoiture(int voitureId) {
        return daoDepense.obtenirTotalDepensesParVoiture(voitureId);
    }

    public LiveData<Depense> obtenirDepenseParId(int depenseId) {
        return daoDepense.obtenirDepenseParId(depenseId);
    }

    public void inserer(Depense depense) {
        BaseDeDonnees.executeurEcritureBD.execute(() -> {
            daoDepense.inserer(depense);
        });
    }

    public void mettreAJour(Depense depense) {
        BaseDeDonnees.executeurEcritureBD.execute(() -> {
            daoDepense.mettreAJour(depense);
        });
    }

    public void supprimer(Depense depense) {
        BaseDeDonnees.executeurEcritureBD.execute(() -> {
            daoDepense.supprimer(depense);
        });
    }

    // -----------------------
    // Suppression d'une voiture et de toutes ses dépenses
    // -----------------------
    public void supprimerVoitureParId(int voitureId) {
        BaseDeDonnees.executeurEcritureBD.execute(() -> {
            // Récupérer la voiture de manière synchrone
            Voiture voiture = obtenirVoitureSynchronise(voitureId);
            if (voiture != null) {
                // Supprimer toutes les dépenses liées
                List<Depense> depenses = obtenirDepensesSynchroniseParVoiture(voitureId);
                for (Depense d : depenses) {
                    daoDepense.supprimer(d);
                }
                // Supprimer la voiture
                daoVoiture.supprimer(voiture);
            }
        });
    }

    // -----------------------
    // Méthodes synchrones pour DAO
    // -----------------------
    private Voiture obtenirVoitureSynchronise(int voitureId) {
        return daoVoiture.obtenirVoitureParIdSync(voitureId); // méthode DAO synchrone à créer
    }

    private List<Depense> obtenirDepensesSynchroniseParVoiture(int voitureId) {
        return daoDepense.obtenirDepensesParVoitureSync(voitureId); // méthode DAO synchrone à créer
    }
}
