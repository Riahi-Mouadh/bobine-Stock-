package com.example.bobineapp;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class StatisticsActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private TextView entriesView, exitsView, stockView, totalView, lastUpdateView;
    private TextView etageStatsView, couloirStatsView, typeStatsView;

    private static final String TAG = "StatisticsActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        Log.d(TAG, "StatisticsActivity créé");

        try {
            db = new DatabaseHelper(this);

            // Initialisation des vues avec vérification null
            entriesView = findViewById(R.id.entries_view);
            exitsView = findViewById(R.id.exits_view);
            stockView = findViewById(R.id.stock_view);
            totalView = findViewById(R.id.total_view);
            lastUpdateView = findViewById(R.id.last_update_view);

            // Vérifier si ces vues existent dans votre layout


            Button backBtn = findViewById(R.id.back_btn);

            // Vérifier que toutes les vues sont initialisées
            if (entriesView == null || exitsView == null || stockView == null ||
                    totalView == null || lastUpdateView == null || backBtn == null) {
                Log.e(TAG, "Une ou plusieurs vues sont null");
                Toast.makeText(this, "Erreur d'initialisation des vues", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            displayStatistics();

            backBtn.setOnClickListener(v -> finish());



        } catch (Exception e) {
            Log.e(TAG, "Erreur dans onCreate: " + e.getMessage(), e);
            Toast.makeText(this, "Erreur: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void displayStatistics() {
        Log.d(TAG, "Affichage des statistiques");

        if (db == null) {
            Log.e(TAG, "DatabaseHelper est null");
            Toast.makeText(this, "Erreur de base de données", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // Récupérer toutes les bobines (avec historique)
            List<Bobine> allBobines = db.getAllBobinesWithHistory();
            Log.d(TAG, "Nombre total de bobines (avec historique): " + allBobines.size());

            // Récupérer seulement le stock actuel
            List<Bobine> currentStock = db.getAllBobines();
            Log.d(TAG, "Stock actuel: " + currentStock.size());

            // Calculer les statistiques CORRECTES
            int entries = 0;
            int exits = 0;
            int stock = currentStock.size(); // Stock actuel = bobines sans date de sortie

            // CORRECTION : Le total des mouvements = entrées + sorties
            // Chaque bobine peut avoir une entrée ET une sortie
            for (Bobine bobine : allBobines) {
                if (bobine.getDateEntree() != null && !bobine.getDateEntree().isEmpty()) {
                    entries++; // Compter l'entrée
                }
                if (bobine.getDateSortie() != null && !bobine.getDateSortie().isEmpty()) {
                    exits++; // Compter la sortie
                }
            }

            // Total des mouvements = entrées + sorties
            int totalMovements = entries + exits;

            Log.d(TAG, String.format("Stats calculées - Entrées: %d, Sorties: %d, Stock: %d, Total mouvements: %d",
                    entries, exits, stock, totalMovements));

            // Afficher les statistiques principales
            entriesView.setText(String.valueOf(entries));
            exitsView.setText(String.valueOf(exits));
            stockView.setText(String.valueOf(stock));
            totalView.setText(String.valueOf(totalMovements));

            // Afficher les statistiques par catégorie (si les vues existent)
            if (etageStatsView != null && couloirStatsView != null && typeStatsView != null) {
                displayCategoryStatistics();
            }

            // Date de dernière mise à jour
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());
            String currentDate = sdf.format(new java.util.Date());
            lastUpdateView.setText("Dernière mise à jour : " + currentDate);

        } catch (Exception e) {
            Log.e(TAG, "Erreur dans displayStatistics: " + e.getMessage(), e);
            Toast.makeText(this, "Erreur de calcul des statistiques", Toast.LENGTH_SHORT).show();

            // Afficher des valeurs par défaut en cas d'erreur
            entriesView.setText("0");
            exitsView.setText("0");
            stockView.setText("0");
            totalView.setText("0");
            lastUpdateView.setText("Erreur de calcul");
        }
    }

    private void displayCategoryStatistics() {
        try {
            // Statistiques par étage
            List<String> etages = db.getUniqueEtages();
            StringBuilder etageStats = new StringBuilder();
            if (etages != null && !etages.isEmpty()) {
                for (String etage : etages) {
                    int count = db.getBobinesCountByEtage(etage);
                    if (count > 0) {
                        if (etageStats.length() > 0) {
                            etageStats.append(" • ");
                        }
                        etageStats.append(etage).append(" (").append(count).append(")");
                    }
                }
            } else {
                etageStats.append("Aucun étage");
            }
            if (etageStatsView != null) {
                etageStatsView.setText(etageStats.toString());
            }

            // Statistiques par couloir
            List<String> couloirs = db.getUniqueCouloirs();
            StringBuilder couloirStats = new StringBuilder();
            if (couloirs != null && !couloirs.isEmpty()) {
                for (String couloir : couloirs) {
                    int count = db.getBobinesCountByCouloir(couloir);
                    if (count > 0) {
                        if (couloirStats.length() > 0) {
                            couloirStats.append(" • ");
                        }
                        couloirStats.append(couloir).append(" (").append(count).append(")");
                    }
                }
            } else {
                couloirStats.append("Aucun couloir");
            }
            if (couloirStatsView != null) {
                couloirStatsView.setText(couloirStats.toString());
            }

            // Statistiques par type
            List<String> types = db.getUniqueTypes();
            StringBuilder typeStats = new StringBuilder();
            if (types != null && !types.isEmpty()) {
                for (String type : types) {
                    int count = db.getBobinesCountByType(type);
                    if (count > 0) {
                        if (typeStats.length() > 0) {
                            typeStats.append(" • ");
                        }
                        typeStats.append(type).append(" (").append(count).append(")");
                    }
                }
            } else {
                typeStats.append("Aucun type");
            }
            if (typeStatsView != null) {
                typeStatsView.setText(typeStats.toString());
            }

        } catch (Exception e) {
            Log.e(TAG, "Erreur dans displayCategoryStatistics: " + e.getMessage(), e);
            if (etageStatsView != null) etageStatsView.setText("Erreur de chargement");
            if (couloirStatsView != null) couloirStatsView.setText("Erreur de chargement");
            if (typeStatsView != null) typeStatsView.setText("Erreur de chargement");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume appelé");
        displayStatistics();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) {
            db.close();
        }
    }
}