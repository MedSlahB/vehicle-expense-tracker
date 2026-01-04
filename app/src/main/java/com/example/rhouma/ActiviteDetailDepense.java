package com.example.rhouma;

import android.app.AlertDialog;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.rhouma.basededonnees.ModeleVue;
import com.example.rhouma.modele.Depense;

import java.util.Locale;

public class ActiviteDetailDepense extends AppCompatActivity {

    private ModeleVue modeleVue;
    private TextView texteCategorie;
    private TextView texteMontant;
    private TextView texteDate;
    private TextView etiquetteNotes;
    private TextView texteNotes;
    private ImageView imageViewRecu;
    private TextView texteAucunePhoto;
    private Button boutonSupprimer;

    private int idDepense;
    private Depense depenseActuelle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expense_detail);

        idDepense = getIntent().getIntExtra("ID_DEPENSE", -1);

        // Initialiser les vues
        texteCategorie = findViewById(R.id.texteCategorie);
        texteMontant = findViewById(R.id.texteMontant);
        texteDate = findViewById(R.id.texteDate);
        etiquetteNotes = findViewById(R.id.etiquetteNotes);
        texteNotes = findViewById(R.id.texteNotes);
        imageViewRecu = findViewById(R.id.imageViewRecu);
        texteAucunePhoto = findViewById(R.id.texteAucunePhoto);
        boutonSupprimer = findViewById(R.id.boutonSupprimer);

        modeleVue = new ViewModelProvider(this).get(ModeleVue.class);

        // Charger les détails de la dépense
        chargerDetailsDepense();

        // Bouton supprimer
        boutonSupprimer.setOnClickListener(v -> afficherConfirmationSuppression());
    }

    private void chargerDetailsDepense() {
        modeleVue.obtenirDepenseParId(idDepense).observe(this, depense -> {
            if (depense != null) {
                depenseActuelle = depense;

                texteCategorie.setText(depense.getCategorie());
                texteMontant.setText(String.format(Locale.US, "$%.2f", depense.getMontant()));
                texteDate.setText(depense.getDate());

                // Notes
                if (depense.getNotes() != null && !depense.getNotes().isEmpty()) {
                    texteNotes.setText(depense.getNotes());
                    etiquetteNotes.setVisibility(View.VISIBLE);
                    texteNotes.setVisibility(View.VISIBLE);
                } else {
                    etiquetteNotes.setVisibility(View.GONE);
                    texteNotes.setVisibility(View.GONE);
                }

                // Photo
                if (depense.getCheminPhoto() != null && !depense.getCheminPhoto().isEmpty()) {
                    chargerPhoto(depense.getCheminPhoto());
                    imageViewRecu.setVisibility(View.VISIBLE);
                    texteAucunePhoto.setVisibility(View.GONE);
                } else {
                    imageViewRecu.setVisibility(View.GONE);
                    texteAucunePhoto.setVisibility(View.VISIBLE);
                }
            }
        });
    }

    private void chargerPhoto(String cheminPhoto) {
        Bitmap bitmap = BitmapFactory.decodeFile(cheminPhoto);
        if (bitmap != null) {
            imageViewRecu.setImageBitmap(bitmap);
        } else {
            imageViewRecu.setVisibility(View.GONE);
            texteAucunePhoto.setVisibility(View.VISIBLE);
        }
    }

    private void afficherConfirmationSuppression() {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer la dépense")
                .setMessage("Êtes-vous sûr de vouloir supprimer cette dépense?")
                .setPositiveButton("Supprimer", (dialogue, which) -> supprimerDepense())
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void supprimerDepense() {
        if (depenseActuelle != null) {
            modeleVue.supprimer(depenseActuelle);
            Toast.makeText(this, "Dépense supprimée", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}