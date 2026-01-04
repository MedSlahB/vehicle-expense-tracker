package com.example.rhouma;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.rhouma.basededonnees.BaseDeDonnees;
import com.example.rhouma.basededonnees.ModeleVue;
import com.example.rhouma.modele.Voiture;
import com.example.rhouma.modele.DepenseExport;
import com.example.rhouma.modele.Depense;
import com.example.rhouma.modele.VoitureExport;
import com.google.gson.Gson;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;


public class QRScanActivity extends AppCompatActivity {

    private ModeleVue modeleVue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        modeleVue = new ViewModelProvider(this).get(ModeleVue.class);

        lancerScanQR();
    }

    private void lancerScanQR() {
        IntentIntegrator integrator = new IntentIntegrator(this);
        integrator.setDesiredBarcodeFormats(IntentIntegrator.QR_CODE);
        integrator.setPrompt("Scannez le QR code d'une voiture");
        integrator.setBeepEnabled(true);
        integrator.setBarcodeImageEnabled(true);
        integrator.setOrientationLocked(true);
        integrator.initiateScan();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);

        if (result != null) {
            if (result.getContents() == null) {
                // Scan annulé
                Toast.makeText(this, "Scan annulé", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                // Scan réussi
                traiterResultatQR(result.getContents());
            }
        } else {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }

    private void traiterResultatQR(String contenuQR) {
        try {
            // Désérialiser le JSON
            Gson gson = new Gson();
            VoitureExport voitureExport = gson.fromJson(contenuQR, VoitureExport.class);

            // Afficher une confirmation
            afficherConfirmationImport(voitureExport);

        } catch (Exception e) {
            Toast.makeText(this, "QR code invalide: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
            finish();
        }
    }

    private void afficherConfirmationImport(VoitureExport voitureExport) {
        String message = "Voulez-vous importer cette voiture?\n\n" +
                "Marque: " + voitureExport.getMarque() + "\n" +
                "Modèle: " + voitureExport.getModele() + "\n" +
                "Année: " + voitureExport.getAnnee() + "\n" +
                "Matricule: " + voitureExport.getMatricule() + "\n" +
                "Dépenses: " + (voitureExport.getDepenses() != null ?
                voitureExport.getDepenses().size() : 0);

        new AlertDialog.Builder(this)
                .setTitle("Importer la voiture")
                .setMessage(message)
                .setPositiveButton("Importer", (dialog, which) -> {
                    importerVoiture(voitureExport);
                })
                .setNegativeButton("Annuler", (dialog, which) -> {
                    finish();
                })
                .setCancelable(false)
                .show();
    }

    private void importerVoiture(VoitureExport voitureExport) {
        // Exécuter dans un thread séparé
        BaseDeDonnees.executeurEcritureBD.execute(() -> {
            try {
                // Créer la voiture
                Voiture nouveleVoiture = new Voiture(
                        voitureExport.getMarque(),
                        voitureExport.getModele(),
                        voitureExport.getAnnee(),
                        voitureExport.getMatricule(),
                        voitureExport.getCouleur()
                );

                // Insérer la voiture et obtenir son ID
                long idVoiture = BaseDeDonnees.obtenirBaseDeDonnees(getApplicationContext())
                        .daoVoiture()
                        .insererAvecId(nouveleVoiture);

                // Importer les dépenses
                if (voitureExport.getDepenses() != null) {
                    for (DepenseExport depExport : voitureExport.getDepenses()) {
                        Depense depense = new Depense(
                                (int) idVoiture,
                                depExport.getCategorie(),
                                depExport.getMontant(),
                                depExport.getDate(),
                                depExport.getNotes(),
                                null  // Pas de photo lors de l'import
                        );

                        BaseDeDonnees.obtenirBaseDeDonnees(getApplicationContext())
                                .daoDepense()
                                .inserer(depense);
                    }
                }

                // Retour au thread principal pour afficher le message
                runOnUiThread(() -> {
                    Toast.makeText(this, "Voiture importée avec succès!", Toast.LENGTH_LONG).show();

                    // Retour à MainActivity
                    Intent intent = new Intent(QRScanActivity.this, ActivitePrincipale.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    finish();
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Erreur d'importation: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                    e.printStackTrace();
                    finish();
                });
            }
        });
    }
}