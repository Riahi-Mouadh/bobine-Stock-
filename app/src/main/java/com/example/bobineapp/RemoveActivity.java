package com.example.bobineapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class RemoveActivity extends AppCompatActivity {
    private DatabaseHelper db;
    private TextView resultView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_remove);

        db = new DatabaseHelper(this);
        resultView = findViewById(R.id.result_view);

        Button scanBtn = findViewById(R.id.scan_btn);
        Button backButton = findViewById(R.id.back_button);

        scanBtn.setOnClickListener(v -> startScan());
        backButton.setOnClickListener(v -> finish());
    }

    private void startScan() {
        IntentIntegrator integrator = new IntentIntegrator(RemoveActivity.this);
        integrator.setPrompt("Scannez le code de la bobine à retirer");
        integrator.setBeepEnabled(true);
        integrator.setOrientationLocked(false);
        integrator.setDesiredBarcodeFormats(IntentIntegrator.ALL_CODE_TYPES);
        integrator.initiateScan();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (result != null) {
            if (result.getContents() != null) {
                removeBobine(result.getContents());
            } else {
                Toast.makeText(this, "Scan annulé", Toast.LENGTH_SHORT).show();
            }
        } else {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }

    private void removeBobine(String code) {
        Bobine bobine = db.getBobine(code);
        if (bobine != null && bobine.getDateSortie() == null) {
            String dateSortie = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());
            db.updateBobineSortie(code, dateSortie);

            String result = "✅ Bobine retirée\n\n" +
                    "Code: " + bobine.getCodeBobine() + "\n" +
                    "Localisation: Étage " + bobine.getEtage() + ", Couloir " + bobine.getCouloir() + "\n" +
                    "Type: " + bobine.getType() + "\n" +
                    "Date d'entrée: " + bobine.getDateEntree() + "\n" +
                    "Date de sortie: " + dateSortie;
            resultView.setText(result);

            Toast.makeText(this, "Bobine retirée avec succès", Toast.LENGTH_SHORT).show();
        } else {
            String message = "❌ Bobine " + code + " non trouvée";
            if (bobine != null && bobine.getDateSortie() != null) {
                message += "\n\nCette bobine a déjà été retirée le: " + bobine.getDateSortie();
            }
            resultView.setText(message);
            Toast.makeText(this, "Bobine non trouvée en stock", Toast.LENGTH_SHORT).show();
        }
    }
}
