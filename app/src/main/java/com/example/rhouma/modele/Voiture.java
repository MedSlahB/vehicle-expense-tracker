package com.example.rhouma.modele;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "voitures")
public class Voiture {
    @PrimaryKey(autoGenerate = true)
    private int id;

    private String marque;
    private String modele;
    private int annee;
    private String matricule;
    private String couleur;

    public Voiture(String marque, String modele, int annee, String matricule, String couleur) {
        this.marque = marque;
        this.modele = modele;
        this.annee = annee;
        this.matricule = matricule;
        this.couleur = couleur;
    }

    // Getters et Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMarque() {
        return marque;
    }

    public void setMarque(String marque) {
        this.marque = marque;
    }

    public String getModele() {
        return modele;
    }

    public void setModele(String modele) {
        this.modele = modele;
    }

    public int getAnnee() {
        return annee;
    }

    public void setAnnee(int annee) {
        this.annee = annee;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getCouleur() {
        return couleur;
    }

    public void setCouleur(String couleur) {
        this.couleur = couleur;
    }
}