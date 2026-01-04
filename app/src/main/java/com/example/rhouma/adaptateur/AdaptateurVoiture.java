package com.example.rhouma.adaptateur;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.example.rhouma.ActiviteDetailVoiture;
import com.example.rhouma.R;
import com.example.rhouma.basededonnees.ModeleVue;
import com.example.rhouma.modele.Voiture;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AdaptateurVoiture extends RecyclerView.Adapter<AdaptateurVoiture.VueVoiture> {

    private List<Voiture> voitures = new ArrayList<>();
    private Map<Integer, Double> carteTotauxDepenses = new HashMap<>();
    private Context contexte;
    private ModeleVue modeleVue;

    // Constructeur modifié pour recevoir ModeleVue directement
    public AdaptateurVoiture(Context contexte, ModeleVue modeleVue) {
        this.contexte = contexte;
        this.modeleVue = modeleVue;
    }

    @NonNull
    @Override
    public VueVoiture onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vue = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.car_item, parent, false);
        return new VueVoiture(vue);
    }

    @Override
    public void onBindViewHolder(@NonNull VueVoiture holder, int position) {
        Voiture voitureActuelle = voitures.get(position);
        holder.marqueModeleVoiture.setText(voitureActuelle.getMarque() + " " + voitureActuelle.getModele());
        holder.anneeVoiture.setText(String.valueOf(voitureActuelle.getAnnee()));
        holder.matriculeVoiture.setText(voitureActuelle.getMatricule());


        // Afficher le total des dépenses
        Double total = carteTotauxDepenses.get(voitureActuelle.getId());
        if (total != null && total > 0) {
            holder.texteDepenseTotal.setText(String.format(Locale.US, "Total Dépensé: $%.2f", total));
        } else {
            holder.texteDepenseTotal.setText("Total Dépensé: $0.00");
        }

        // Ouvrir le détail voiture
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(contexte, ActiviteDetailVoiture.class);
            intent.putExtra("ID_VOITURE", voitureActuelle.getId());
            intent.putExtra("MARQUE_VOITURE", voitureActuelle.getMarque());
            intent.putExtra("MODELE_VOITURE", voitureActuelle.getModele());
            contexte.startActivity(intent);
        });

        // Supprimer la voiture avec confirmation
        holder.boutonSupprimerVoiture.setOnClickListener(v -> {
            new AlertDialog.Builder(contexte)
                    .setTitle("Supprimer la voiture")
                    .setMessage("Voulez-vous vraiment supprimer cette voiture et toutes ses dépenses ?")
                    .setPositiveButton("Supprimer", (dialog, which) -> {
                        modeleVue.supprimerVoitureParId(voitureActuelle.getId());
                    })
                    .setNegativeButton("Annuler", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return voitures.size();
    }

    public void definirVoitures(List<Voiture> voitures) {
        this.voitures = voitures;
        notifyDataSetChanged();
    }

    public void definirTotalDepenses(int voitureId, Double total) {
        carteTotauxDepenses.put(voitureId, total);
        notifyDataSetChanged();
    }

    private String obtenirHexCouleur(String nomCouleur) {
        switch (nomCouleur.toLowerCase()) {
            case "rouge": return "#F44336";
            case "bleu": return "#2196F3";
            case "argent": return "#9E9E9E";
            case "noir": return "#000000";
            case "blanc": return "#FFFFFF";
            case "gris": return "#757575";
            case "vert": return "#4CAF50";
            case "jaune": return "#FFEB3B";
            default: return "#CCCCCC";
        }
    }

    public static class VueVoiture extends RecyclerView.ViewHolder {
        TextView marqueModeleVoiture;
        TextView anneeVoiture;
        TextView matriculeVoiture;
        TextView texteDepenseTotal;

        ImageButton boutonSupprimerVoiture;

        public VueVoiture(@NonNull View itemView) {
            super(itemView);
            marqueModeleVoiture = itemView.findViewById(R.id.texteMarqueModele);
            anneeVoiture = itemView.findViewById(R.id.texteAnnee);
            matriculeVoiture = itemView.findViewById(R.id.texteMatricule);
            texteDepenseTotal = itemView.findViewById(R.id.texteTotalDepense);
            boutonSupprimerVoiture = itemView.findViewById(R.id.boutonSupprimerVoiture);
        }
    }
}
