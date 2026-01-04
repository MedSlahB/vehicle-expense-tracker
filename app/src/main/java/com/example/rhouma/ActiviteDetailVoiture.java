package com.example.rhouma;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.rhouma.adaptateur.AdaptateurDepense;
import com.example.rhouma.basededonnees.ModeleVue;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.Locale;

public class ActiviteDetailVoiture extends AppCompatActivity {

    private ModeleVue modeleVue;
    private RecyclerView recyclerView;
    private AdaptateurDepense adaptateur;
    private TextView texteTitreVoiture;
    private TextView texteDepenseTotal;
    private TextView vueVide;
    private FloatingActionButton boutonAjouterDepense;

    // ✅ NOUVEAU : bouton QR
    private Button boutonGenererQR;

    private int idVoiture;
    private String marqueVoiture;
    private String modeleVoiture;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_car_detail);

        // 🔹 Récupérer les infos de la voiture
        idVoiture = getIntent().getIntExtra("ID_VOITURE", -1);
        marqueVoiture = getIntent().getStringExtra("MARQUE_VOITURE");
        modeleVoiture = getIntent().getStringExtra("MODELE_VOITURE");

        // 🔹 Initialiser les vues
        texteTitreVoiture = findViewById(R.id.texteTitreVoiture);
        texteDepenseTotal = findViewById(R.id.texteDepenseTotal);
        vueVide = findViewById(R.id.vueVide);
        recyclerView = findViewById(R.id.recyclerViewDepenses);
        boutonAjouterDepense = findViewById(R.id.boutonAjouterDepense);

        // ✅ NOUVEAU
        boutonGenererQR = findViewById(R.id.boutonGenererQR);

        texteTitreVoiture.setText(marqueVoiture + " " + modeleVoiture);

        // 🔹 RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adaptateur = new AdaptateurDepense(this);
        recyclerView.setAdapter(adaptateur);

        modeleVue = new ViewModelProvider(this).get(ModeleVue.class);

        // 🔹 Observer les dépenses
        modeleVue.obtenirDepensesParVoiture(idVoiture).observe(this, depenses -> {
            adaptateur.definirDepenses(depenses);
            if (depenses == null || depenses.isEmpty()) {
                vueVide.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            } else {
                vueVide.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);
            }
        });

        // 🔹 Observer le total
        modeleVue.obtenirTotalDepensesParVoiture(idVoiture).observe(this, total -> {
            if (total != null && total > 0) {
                texteDepenseTotal.setText(String.format(Locale.US, "Total: $%.2f", total));
            } else {
                texteDepenseTotal.setText("Total: $0.00");
            }
        });

        // 🔹 Bouton ajouter dépense
        boutonAjouterDepense.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ActiviteDetailVoiture.this,
                    ActiviteAjouterDepense.class
            );
            intent.putExtra("ID_VOITURE", idVoiture);
            startActivity(intent);
        });

        // ✅ NOUVEAU : Bouton Générer QR
        boutonGenererQR.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ActiviteDetailVoiture.this,
                    QRGeneratorActivity.class
            );
            intent.putExtra("ID_VOITURE", idVoiture);
            intent.putExtra("MARQUE_VOITURE", marqueVoiture);
            intent.putExtra("MODELE_VOITURE", modeleVoiture);
            startActivity(intent);
        });
    }
}
