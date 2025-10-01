package com.example.bobineapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class MainActivity extends AppCompatActivity {
    private DatabaseHelper db;
    private TextView stockCount, lastUpdate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);
        stockCount = findViewById(R.id.stock_count);
        lastUpdate = findViewById(R.id.last_update);

        CardView addCard = findViewById(R.id.add_card);
        CardView searchCard = findViewById(R.id.search_card);
        CardView removeCard = findViewById(R.id.remove_card);
        CardView stockCard = findViewById(R.id.stock_card);
        CardView statsCard = findViewById(R.id.stats_card);
        CardView historyCard = findViewById(R.id.history_card);


        addCard.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddBobineActivity.class);
            startActivity(intent);
        });

        searchCard.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SearchActivity.class);
            startActivity(intent);
        });

        removeCard.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, RemoveActivity.class);
            startActivity(intent);
        });

        stockCard.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, StockActivity.class);
            startActivity(intent);
        });

        statsCard.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, StatisticsActivity.class);
            startActivity(intent);
        });

        historyCard.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
            startActivity(intent);
        });


    }

    @Override
    protected void onResume() {
        super.onResume();
        updateDashboard();
    }

    private void updateDashboard() {
        int count = db.getAllBobines().size();
        stockCount.setText(String.valueOf(count));
        lastUpdate.setText("Dernière mise à jour: " + new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault()).format(new java.util.Date()));
    }
}