package com.example.rhouma;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.lifecycle.ViewModelProvider;

import com.example.rhouma.basededonnees.ModeleVue;
import com.example.rhouma.modele.Depense;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class ActiviteAjouterDepense extends AppCompatActivity {

    private static final int DEMANDE_CAPTURE_IMAGE = 1;
    private static final int DEMANDE_PERMISSION_CAMERA = 100;

    private ModeleVue modeleVue;
    private Spinner spinnerCategorie;
    private EditText saisieMontant;
    private EditText saisieDate;
    private EditText saisieNotes;
    private ImageView imageViewRecu;
    private Button boutonPrendrePhoto;
    private Button boutonSauvegarder;

    private int idVoiture;
    private String cheminPhotoActuel;
    private Calendar calendrier;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        idVoiture = getIntent().getIntExtra("ID_VOITURE", -1);

        // Initialiser les vues
        spinnerCategorie = findViewById(R.id.spinnerCategorie);
        saisieMontant = findViewById(R.id.saisieMontant);
        saisieDate = findViewById(R.id.saisieDate);
        saisieNotes = findViewById(R.id.saisieNotes);
        imageViewRecu = findViewById(R.id.imageViewRecu);
        boutonPrendrePhoto = findViewById(R.id.boutonPrendrePhoto);
        boutonSauvegarder = findViewById(R.id.boutonSauvegarder);

        modeleVue = new ViewModelProvider(this).get(ModeleVue.class);
        calendrier = Calendar.getInstance();

        // Configurer le spinner de catégorie
        configurerSpinnerCategorie();

        // Configurer le sélecteur de date
        configurerSelecteurDate();

        // Définir la date par défaut à aujourd'hui
        definirDateParDefaut();

        // Bouton prendre photo
        boutonPrendrePhoto.setOnClickListener(v -> {
            if (verifierPermissionCamera()) {
                prendrePhoto();
            } else {
                demanderPermissionCamera();
            }
        });

        // Bouton sauvegarder
        boutonSauvegarder.setOnClickListener(v -> sauvegarderDepense());
    }

    private void configurerSpinnerCategorie() {
        String[] categories = {
                "Carburant",
                "Entretien",
                "Réparation",
                "Assurance",
                "Parking",
                "Péage",
                "Lavage",
                "Accessoires",
                "Immatriculation",
                "Autre"
        };

        ArrayAdapter<String> adaptateur = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );
        adaptateur.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategorie.setAdapter(adaptateur);
    }

    private void configurerSelecteurDate() {
        saisieDate.setOnClickListener(v -> {
            DatePickerDialog dialogueSelecteurDate = new DatePickerDialog(
                    ActiviteAjouterDepense.this,
                    (view, annee, mois, jourDuMois) -> {
                        calendrier.set(Calendar.YEAR, annee);
                        calendrier.set(Calendar.MONTH, mois);
                        calendrier.set(Calendar.DAY_OF_MONTH, jourDuMois);
                        mettreAJourSaisieDate();
                    },
                    calendrier.get(Calendar.YEAR),
                    calendrier.get(Calendar.MONTH),
                    calendrier.get(Calendar.DAY_OF_MONTH)
            );
            dialogueSelecteurDate.show();
        });
    }

    private void definirDateParDefaut() {
        mettreAJourSaisieDate();
    }

    private void mettreAJourSaisieDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        saisieDate.setText(sdf.format(calendrier.getTime()));
    }

    private boolean verifierPermissionCamera() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void demanderPermissionCamera() {
        ActivityCompat.requestPermissions(
                this,
                new String[]{Manifest.permission.CAMERA},
                DEMANDE_PERMISSION_CAMERA
        );
    }

    @Override
    public void onRequestPermissionsResult(int codeDemande, @NonNull String[] permissions, @NonNull int[] resultatsAccord) {
        super.onRequestPermissionsResult(codeDemande, permissions, resultatsAccord);
        if (codeDemande == DEMANDE_PERMISSION_CAMERA) {
            if (resultatsAccord.length > 0 && resultatsAccord[0] == PackageManager.PERMISSION_GRANTED) {
                prendrePhoto();
            } else {
                Toast.makeText(this, "La permission de la caméra est requise pour prendre des photos", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void prendrePhoto() {
        // Check if camera app exists
        Intent intentPrendrePhoto = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (intentPrendrePhoto.resolveActivity(getPackageManager()) != null) {
            File fichierPhoto = null;
            try {
                fichierPhoto = creerFichierImage();
            } catch (IOException e) {
                Toast.makeText(this, "Erreur lors de la création du fichier image", Toast.LENGTH_SHORT).show();
                return;
            }

            if (fichierPhoto != null) {
                Uri uriPhoto = FileProvider.getUriForFile(
                        this,
                        "com.example.rhouma.fileprovider",
                        fichierPhoto
                );

                // Grant temporary write permission
                intentPrendrePhoto.putExtra(MediaStore.EXTRA_OUTPUT, uriPhoto);
                intentPrendrePhoto.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);

                startActivityForResult(intentPrendrePhoto, DEMANDE_CAPTURE_IMAGE);
            }
        } else {
            Toast.makeText(this, "Aucune application caméra trouvée", Toast.LENGTH_SHORT).show();
        }
    }



    private File creerFichierImage() throws IOException {
        String horodatage = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        String nomFichierImage = "RECU_" + horodatage + "_";
        File repertoireStockage = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(nomFichierImage, ".jpg", repertoireStockage);
        cheminPhotoActuel = image.getAbsolutePath();
        return image;
    }

    @Override
    protected void onActivityResult(int codeDemande, int codeResultat, Intent donnees) {
        super.onActivityResult(codeDemande, codeResultat, donnees);
        if (codeDemande == DEMANDE_CAPTURE_IMAGE && codeResultat == RESULT_OK) {
            // Afficher la photo
            definirPhoto();
        }
    }

    private void definirPhoto() {
        // Obtenir les dimensions de la vue
        int largeurCible = imageViewRecu.getWidth();
        int hauteurCible = imageViewRecu.getHeight();

        // Obtenir les dimensions du bitmap
        BitmapFactory.Options optionsBm = new BitmapFactory.Options();
        optionsBm.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(cheminPhotoActuel, optionsBm);
        int largeurPhoto = optionsBm.outWidth;
        int hauteurPhoto = optionsBm.outHeight;

        // Déterminer de combien réduire l'image
        int facteurEchelle = Math.max(1, Math.min(largeurPhoto/largeurCible, hauteurPhoto/hauteurCible));

        // Décoder le fichier image en un Bitmap dimensionné pour remplir la vue
        optionsBm.inJustDecodeBounds = false;
        optionsBm.inSampleSize = facteurEchelle;

        Bitmap bitmap = BitmapFactory.decodeFile(cheminPhotoActuel, optionsBm);
        imageViewRecu.setImageBitmap(bitmap);
    }

    private void sauvegarderDepense() {
        String categorie = spinnerCategorie.getSelectedItem().toString();
        String chMontant = saisieMontant.getText().toString().trim();
        String date = saisieDate.getText().toString().trim();
        String notes = saisieNotes.getText().toString().trim();

        // Validation
        if (chMontant.isEmpty()) {
            Toast.makeText(this, "Veuillez entrer un montant", Toast.LENGTH_SHORT).show();
            return;
        }

        double montant;
        try {
            montant = Double.parseDouble(chMontant);
            if (montant <= 0) {
                Toast.makeText(this, "Le montant doit être supérieur à 0", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Montant invalide", Toast.LENGTH_SHORT).show();
            return;
        }

        // Créer la dépense
        Depense depense = new Depense(
                idVoiture,
                categorie,
                montant,
                date,
                notes,
                cheminPhotoActuel
        );

        // Sauvegarder dans la base de données
        modeleVue.inserer(depense);

        Toast.makeText(this, "Dépense sauvegardée!", Toast.LENGTH_SHORT).show();
        finish();
    }
}