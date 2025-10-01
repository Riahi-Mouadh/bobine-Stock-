package com.example.bobineapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.cardview.widget.CardView;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {
    private DatabaseHelper db;
    private RecyclerView recyclerView;
    private HistoryAdapter adapter;
    private CardView emptyState;
    private TextView entriesCount, exitsCount, stockCount, historyCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        db = new DatabaseHelper(this);

        // Initialisation des vues
        recyclerView = findViewById(R.id.history_recyclerview);
        emptyState = findViewById(R.id.empty_state);
        entriesCount = findViewById(R.id.entries_count);
        exitsCount = findViewById(R.id.exits_count);
        stockCount = findViewById(R.id.stock_count);
        historyCount = findViewById(R.id.history_count);
        Button backBtn = findViewById(R.id.back_btn);

        // Configuration du RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);

        displayHistory();

        backBtn.setOnClickListener(v -> finish());


    }

    private void displayHistory() {
        // Utiliser la table HISTORY au lieu de BOBINES
        List<HistoryItem> historyItems = db.getAllHistory();

        // Mise à jour des statistiques
        updateStatistics(historyItems);

        if (historyItems.isEmpty()) {
            showEmptyState();
        } else {
            showHistoryList(historyItems);
        }
    }

    private void updateStatistics(List<HistoryItem> historyItems) {
        int entries = 0;
        int exits = 0;
        int stock = db.getTotalBobines(); // Stock actuel depuis la table bobines

        // Compter les entrées et sorties dans l'historique
        for (HistoryItem item : historyItems) {
            if (item.getAction().equals("AJOUT")) {
                entries++;
            } else if (item.getAction().equals("RETRAIT")) {
                exits++;
            }
        }

        entriesCount.setText(String.valueOf(entries));
        exitsCount.setText(String.valueOf(exits));
        stockCount.setText(String.valueOf(stock));
        historyCount.setText("(" + historyItems.size() + ")");
    }

    private void showEmptyState() {
        recyclerView.setVisibility(android.view.View.GONE);
        emptyState.setVisibility(android.view.View.VISIBLE);
    }

    private void showHistoryList(List<HistoryItem> historyItems) {
        recyclerView.setVisibility(android.view.View.VISIBLE);
        emptyState.setVisibility(android.view.View.GONE);

        adapter = new HistoryAdapter(historyItems);
        recyclerView.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        displayHistory(); // Rafraîchir à chaque retour sur l'activité
    }
}