package com.example.rhouma.basededonnees;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.rhouma.modele.Voiture;
import com.example.rhouma.modele.Depense;

import java.util.List;

public class ModeleVue extends AndroidViewModel {
    private Depot depot;
    private LiveData<List<Voiture>> toutesLesVoitures;

    public ModeleVue(@NonNull Application application) {
        super(application);
        depot = new Depot(application);
        toutesLesVoitures = depot.obtenirToutesLesVoitures();
    }

    // Opérations Voiture - LECTURE SEULE
    public LiveData<List<Voiture>> obtenirToutesLesVoitures() {
        return toutesLesVoitures;
    }

    public LiveData<Voiture> obtenirVoitureParId(int voitureId) {
        return depot.obtenirVoitureParId(voitureId);
    }

    // Opérations Dépense
    public LiveData<List<Depense>> obtenirDepensesParVoiture(int voitureId) {
        return depot.obtenirDepensesParVoiture(voitureId);
    }

    public LiveData<Double> obtenirTotalDepensesParVoiture(int voitureId) {
        return depot.obtenirTotalDepensesParVoiture(voitureId);
    }

    public LiveData<Depense> obtenirDepenseParId(int depenseId) {
        return depot.obtenirDepenseParId(depenseId);
    }

    public void inserer(Depense depense) {
        depot.inserer(depense);
    }

    public void mettreAJour(Depense depense) {
        depot.mettreAJour(depense);
    }

    public void supprimer(Depense depense) {
        depot.supprimer(depense);
    }

    // Supprimer une voiture par son ID
    public void supprimerVoitureParId(int voitureId) {
        depot.supprimerVoitureParId(voitureId);
    }

}