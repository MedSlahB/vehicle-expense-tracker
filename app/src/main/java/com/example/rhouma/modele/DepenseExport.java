package com.example.rhouma.modele;

public class DepenseExport {
    private String categorie;
    private double montant;
    private String date;
    private String notes;

    public DepenseExport() {}

    public DepenseExport(String categorie, double montant, String date, String notes) {
        this.categorie = categorie;
        this.montant = montant;
        this.date = date;
        this.notes = notes;
    }

    // Getters et Setters
    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }

    public double getMontant() { return montant; }
    public void setMontant(double montant) { this.montant = montant; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}