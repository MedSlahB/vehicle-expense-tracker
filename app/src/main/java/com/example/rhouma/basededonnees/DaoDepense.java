package com.example.rhouma.basededonnees;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.rhouma.modele.Depense;

import java.util.List;

@Dao
public interface DaoDepense {

    @Insert
    long inserer(Depense depense);

    @Update
    void mettreAJour(Depense depense);

    @Delete
    void supprimer(Depense depense);

    @Query("SELECT * FROM depenses WHERE voitureId = :voitureId ORDER BY date DESC")
    LiveData<List<Depense>> obtenirDepensesParVoiture(int voitureId);

    @Query("SELECT SUM(montant) FROM depenses WHERE voitureId = :voitureId")
    LiveData<Double> obtenirTotalDepensesParVoiture(int voitureId);

    @Query("SELECT * FROM depenses WHERE id = :depenseId")
    LiveData<Depense> obtenirDepenseParId(int depenseId);

    @Query("SELECT * FROM depenses WHERE voitureId = :voitureId")
    List<Depense> obtenirDepensesParVoitureSync(int voitureId);
}