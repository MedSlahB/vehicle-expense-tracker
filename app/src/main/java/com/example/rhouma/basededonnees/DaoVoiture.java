package com.example.rhouma.basededonnees;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.rhouma.modele.Voiture;

import java.util.List;

@Dao
public interface DaoVoiture {

    @Insert
    void inserer(Voiture voiture);

    @Insert
    long insererAvecId(Voiture voiture);  // ← AJOUTE CETTE LIGNE

    @Query("SELECT * FROM voitures ORDER BY id DESC")
    LiveData<List<Voiture>> obtenirToutesLesVoitures();

    @Query("SELECT * FROM voitures WHERE id = :voitureId")
    LiveData<Voiture> obtenirVoitureParId(int voitureId);

    @Query("SELECT * FROM voitures WHERE id = :voitureId LIMIT 1")
    Voiture obtenirVoitureParIdSync(int voitureId);

    @Delete
    void supprimer(Voiture voiture);
}