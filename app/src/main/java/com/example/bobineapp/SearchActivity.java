package com.example.bobineapp;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class SearchActivity extends AppCompatActivity {
    private DatabaseHelper db;
    private TextView resultView;
    private EditText searchInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        db = new DatabaseHelper(this);
        resultView = findViewById(R.id.result_view);
        searchInput = findViewById(R.id.search_input);

        Button searchBtn = findViewById(R.id.search_btn);
        Button backButton = findViewById(R.id.back_button);

        searchBtn.setOnClickListener(v -> searchByLastDigits());
        backButton.setOnClickListener(v -> finish());

        // Recherche automatique lors de la saisie
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (s.length() == 3) {
                    searchByLastDigits();
                } else if (s.length() == 0) {
                    resetResultView();
                }
            }
        });
    }

    private void searchByLastDigits() {
        String lastDigits = searchInput.getText().toString().trim();

        if (lastDigits.length() != 3) {
            Toast.makeText(this, "Veuillez entrer exactement 3 chiffres", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!lastDigits.matches("\\d{3}")) {
            Toast.makeText(this, "Veuillez entrer uniquement des chiffres", Toast.LENGTH_SHORT).show();
            return;
        }

        List<Bobine> bobines = db.searchBobinesByLastDigits(lastDigits);

        if (bobines.isEmpty()) {
            String message = "❌ Aucune bobine trouvée avec les 3 derniers chiffres: " + lastDigits;
            resultView.setText(message);
            Toast.makeText(this, "Aucune bobine trouvée", Toast.LENGTH_SHORT).show();
        } else if (bobines.size() == 1) {
            // Une seule bobine trouvée - afficher directement
            displayBobineResult(bobines.get(0));
        } else {
            // Plusieurs bobines trouvées - afficher la liste
            displayMultipleBobines(bobines, lastDigits);
        }
    }

    private void displayMultipleBobines(List<Bobine> bobines, String lastDigits) {
        StringBuilder result = new StringBuilder();
        result.append("🔍 ").append(bobines.size()).append(" bobines trouvées avec les 3 derniers chiffres: ").append(lastDigits).append("\n\n");

        for (int i = 0; i < bobines.size(); i++) {
            Bobine bobine = bobines.get(i);
            result.append("• Code complet: ").append(bobine.getCodeBobine()).append("\n");
            result.append("  Localisation: Étage ").append(bobine.getEtage()).append(", Couloir ").append(bobine.getCouloir()).append("\n");
            result.append("  Type: ").append(bobine.getType()).append("\n");

            if (bobine.getDateSortie() != null) {
                result.append("  ❌ RETIRÉE le: ").append(bobine.getDateSortie()).append("\n");
            } else {
                result.append("  ✅ EN STOCK\n");
            }

            if (i < bobines.size() - 1) {
                result.append("\n");
            }
        }

        resultView.setText(result.toString());
    }

    private void displayBobineResult(Bobine bobine) {
        if (bobine.getDateSortie() == null) {
            String result = "✅ Bobine trouvée\n\n" +
                    "Code: " + bobine.getCodeBobine() + "\n" +
                    "Localisation: Étage " + bobine.getEtage() + ", Couloir " + bobine.getCouloir() + "\n" +
                    "Type: " + bobine.getType() + "\n" +
                    "Date d'entrée: " + bobine.getDateEntree();
            resultView.setText(result);
        } else {
            String result = "❌ Bobine " + bobine.getCodeBobine() + " (RETIRÉE)\n\n" +
                    "Code: " + bobine.getCodeBobine() + "\n" +
                    "Localisation: Étage " + bobine.getEtage() + ", Couloir " + bobine.getCouloir() + "\n" +
                    "Type: " + bobine.getType() + "\n" +
                    "Date d'entrée: " + bobine.getDateEntree() + "\n" +
                    "Date de sortie: " + bobine.getDateSortie();
            resultView.setText(result);
            Toast.makeText(this, "Bobine retirée du stock", Toast.LENGTH_SHORT).show();
        }
    }

    private void resetResultView() {
        resultView.setText("🔍 En attente...\n\nEntrez les 3 derniers chiffres du code de la bobine pour afficher sa localisation.");
    }
}