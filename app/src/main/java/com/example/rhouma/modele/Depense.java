package com.example.rhouma.modele;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "depenses",
        foreignKeys = @ForeignKey(
                entity = Voiture.class,
                parentColumns = "id",
                childColumns = "voitureId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index("voitureId")})
public class Depense {
    @PrimaryKey(autoGenerate = true)
    private int id;

    private int voitureId;
    private String categorie;
    private double montant;
    private String date;
    private String notes;
    private String cheminPhoto;

    public Depense(int voitureId, String categorie, double montant, String date, String notes, String cheminPhoto) {
        this.voitureId = voitureId;
        this.categorie = categorie;
        this.montant = montant;
        this.date = date;
        this.notes = notes;
        this.cheminPhoto = cheminPhoto;
    }

    // Getters et Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getVoitureId() {
        return voitureId;
    }

    public void setVoitureId(int voitureId) {
        this.voitureId = voitureId;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public double getMontant() {
        return montant;
    }

    public void setMontant(double montant) {
        this.montant = montant;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getCheminPhoto() {
        return cheminPhoto;
    }

    public void setCheminPhoto(String cheminPhoto) {
        this.cheminPhoto = cheminPhoto;
    }
}