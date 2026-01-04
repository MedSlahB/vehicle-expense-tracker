package com.example.rhouma;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.rhouma.adaptateur.AdaptateurVoiture;
import com.example.rhouma.basededonnees.ModeleVue;
import com.example.rhouma.modele.Voiture;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class ActivitePrincipale extends AppCompatActivity {

    private ModeleVue modeleVue;
    private RecyclerView recyclerView;
    private AdaptateurVoiture adaptateur;

    // ✅ FAB Scanner QR
    private FloatingActionButton fabScanQR;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerViewVoitures);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // 1️⃣ Initialiser ModeleVue avant l'adaptateur
        modeleVue = new ViewModelProvider(this).get(ModeleVue.class);

        // 2️⃣ Créer l'adaptateur avec la référence à ModeleVue
        adaptateur = new AdaptateurVoiture(this, modeleVue);
        recyclerView.setAdapter(adaptateur);

        fabScanQR = findViewById(R.id.fabScanQR);

        // Observer toutes les voitures
        modeleVue.obtenirToutesLesVoitures().observe(this, voitures -> {
            adaptateur.definirVoitures(voitures);

            // Charger le total des dépenses pour chaque voiture
            for (Voiture voiture : voitures) {
                modeleVue.obtenirTotalDepensesParVoiture(voiture.getId())
                        .observe(this, total -> adaptateur.definirTotalDepenses(voiture.getId(), total));
            }
        });

        // Fab QR scan
        fabScanQR.setOnClickListener(v -> {
            Intent intent = new Intent(this, QRScanActivity.class);
            startActivity(intent);
        });
    }
}
