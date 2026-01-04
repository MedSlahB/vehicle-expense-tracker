package com.example.rhouma.basededonnees;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.rhouma.modele.Voiture;
import com.example.rhouma.modele.Depense;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {Voiture.class, Depense.class}, version = 1, exportSchema = false)
public abstract class BaseDeDonnees extends RoomDatabase {

    public abstract DaoVoiture daoVoiture();
    public abstract DaoDepense daoDepense();

    private static volatile BaseDeDonnees INSTANCE;
    private static final int NOMBRE_DE_THREADS = 4;
    public static final ExecutorService executeurEcritureBD =
            Executors.newFixedThreadPool(NOMBRE_DE_THREADS);

    private static RoomDatabase.Callback callbackBD = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            executeurEcritureBD.execute(() -> {
                DaoVoiture daoVoiture = INSTANCE.daoVoiture();

                // Insérer des voitures statiques
                daoVoiture.inserer(new Voiture("Toyota", "Camry", 2020, "ABC-123", "Argent"));
                daoVoiture.inserer(new Voiture("Honda", "Civic", 2019, "XYZ-789", "Bleu"));
                daoVoiture.inserer(new Voiture("Ford", "Mustang", 2021, "DEF-456", "Rouge"));
                daoVoiture.inserer(new Voiture("BMW", "X5", 2022, "GHI-789", "Noir"));
                daoVoiture.inserer(new Voiture("Tesla", "Model 3", 2023, "TES-001", "Blanc"));
            });
        }
    };

    public static BaseDeDonnees obtenirBaseDeDonnees(final Context context) {
        if (INSTANCE == null) {
            synchronized (BaseDeDonnees.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    BaseDeDonnees.class, "base_depenses_voitures")
                            .addCallback(callbackBD)
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}