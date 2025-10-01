package com.example.bobineapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        Button backBtn = findViewById(R.id.back_btn);
        Button resetBtn = findViewById(R.id.reset_btn);
        Button exportBtn = findViewById(R.id.export_btn);

        backBtn.setOnClickListener(v -> finish());

        resetBtn.setOnClickListener(v -> {
            // Fonctionnalité à implémenter
            Toast.makeText(this, "Réinitialisation des données", Toast.LENGTH_SHORT).show();
        });

        exportBtn.setOnClickListener(v -> {
            // Fonctionnalité à implémenter
            Toast.makeText(this, "Export des données", Toast.LENGTH_SHORT).show();
        });
    }
}