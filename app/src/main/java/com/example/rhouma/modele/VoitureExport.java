package com.example.rhouma.modele;

import java.util.List;

public class VoitureExport {
    private String marque;
    private String modele;
    private int annee;
    private String matricule;
    private String couleur;
    private List<DepenseExport> depenses;

    public VoitureExport() {}

    public VoitureExport(String marque, String modele, int annee, String matricule,
                         String couleur, List<DepenseExport> depenses) {
        this.marque = marque;
        this.modele = modele;
        this.annee = annee;
        this.matricule = matricule;
        this.couleur = couleur;
        this.depenses = depenses;
    }

    // Getters et Setters
    public String getMarque() { return marque; }
    public void setMarque(String marque) { this.marque = marque; }

    public String getModele() { return modele; }
    public void setModele(String modele) { this.modele = modele; }

    public int getAnnee() { return annee; }
    public void setAnnee(int annee) { this.annee = annee; }

    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }

    public String getCouleur() { return couleur; }
    public void setCouleur(String couleur) { this.couleur = couleur; }

    public List<DepenseExport> getDepenses() { return depenses; }
    public void setDepenses(List<DepenseExport> depenses) { this.depenses = depenses; }
}