package com.example.rhouma;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.rhouma.basededonnees.ModeleVue;
import com.example.rhouma.modele.Voiture;
import com.example.rhouma.modele.DepenseExport;
import com.example.rhouma.modele.Depense;
import com.example.rhouma.modele.VoitureExport;
import com.google.gson.Gson;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;

import java.util.ArrayList;
import java.util.List;

public class QRGeneratorActivity extends AppCompatActivity {

    private ModeleVue modeleVue;
    private TextView texteInfoVoiture;
    private TextView texteNombreDepenses;
    private Button boutonGenerer;
    private ImageView imageViewQR;

    private int idVoiture;
    private Voiture voiture;
    private List<Depense> depenses;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_generator);

        idVoiture = getIntent().getIntExtra("ID_VOITURE", -1);

        // Initialiser les vues
        texteInfoVoiture = findViewById(R.id.texteInfoVoiture);
        texteNombreDepenses = findViewById(R.id.texteNombreDepenses);
        boutonGenerer = findViewById(R.id.boutonGenerer);
        imageViewQR = findViewById(R.id.imageViewQR);

        modeleVue = new ViewModelProvider(this).get(ModeleVue.class);

        // Charger les données de la voiture
        chargerDonneesVoiture();

        // Bouton générer QR
        boutonGenerer.setOnClickListener(v -> genererQRCode());
    }

    private void chargerDonneesVoiture() {
        // Observer la voiture
        modeleVue.obtenirVoitureParId(idVoiture).observe(this, car -> {
            if (car != null) {
                voiture = car;
                texteInfoVoiture.setText(car.getMarque() + " " + car.getModele() +
                        " (" + car.getAnnee() + ")");
            }
        });

        // Observer les dépenses
        modeleVue.obtenirDepensesParVoiture(idVoiture).observe(this, expenses -> {
            if (expenses != null) {
                depenses = expenses;
                texteNombreDepenses.setText("Dépenses: " + expenses.size());
            }
        });
    }

    private void genererQRCode() {
        if (voiture == null) {
            Toast.makeText(this, "Veuillez attendre le chargement des données", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // Créer l'objet d'export
            List<DepenseExport> depensesExport = new ArrayList<>();
            if (depenses != null) {
                    for (Depense dep : depenses) {
                    depensesExport.add(new DepenseExport(
                            dep.getCategorie(),
                            dep.getMontant(),
                            dep.getDate(),
                            dep.getNotes()
                    ));
                }
            }

            VoitureExport voitureExport = new VoitureExport(
                    voiture.getMarque(),
                    voiture.getModele(),
                    voiture.getAnnee(),
                    voiture.getMatricule(),
                    voiture.getCouleur(),
                    depensesExport
            );

            // Convertir en JSON
            Gson gson = new Gson();
            String jsonData = gson.toJson(voitureExport);

            // Vérifier la taille
            if (jsonData.length() > 2000) {
                Toast.makeText(this, "Attention: Trop de données, le QR peut être difficile à scanner",
                        Toast.LENGTH_LONG).show();
            }

            // Générer le QR code
            Bitmap bitmapQR = genererBitmapQR(jsonData, 600, 600);
            imageViewQR.setImageBitmap(bitmapQR);

            Toast.makeText(this, "QR Code généré avec succès!", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(this, "Erreur: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    private Bitmap genererBitmapQR(String contenu, int largeur, int hauteur) throws WriterException {
        BitMatrix bitMatrix = new MultiFormatWriter().encode(
                contenu,
                BarcodeFormat.QR_CODE,
                largeur,
                hauteur
        );

        int width = bitMatrix.getWidth();
        int height = bitMatrix.getHeight();
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                bitmap.setPixel(x, y, bitMatrix.get(x, y) ? 0xFF000000 : 0xFFFFFFFF);
            }
        }

        return bitmap;
    }
}