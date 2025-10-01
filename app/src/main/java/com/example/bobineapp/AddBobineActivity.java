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

public class AddBobineActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private String scannedCode = null;
    private String scannedEtage = null;

    private TextView scannedCodeView;
    private TextView scannedEtageView;
    private Button backBtn;

    private enum ScanTarget { CODE, ETAGE }
    private ScanTarget currentScanTarget = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_bobine);

        // Initialisation de la base de données
        db = new DatabaseHelper(this);

        // Récupération des boutons et TextView
        Button addBtn = findViewById(R.id.add_btn);
        Button scanCodeBtn = findViewById(R.id.scan_code_btn);
        Button scanEtageBtn = findViewById(R.id.scan_etage_btn);
        backBtn = findViewById(R.id.back_btn);

        scannedCodeView = findViewById(R.id.scanned_code_view);
        scannedEtageView = findViewById(R.id.scanned_etage_view);

        // Listeners pour scanner
        scanCodeBtn.setOnClickListener(v -> startScan(ScanTarget.CODE));
        scanEtageBtn.setOnClickListener(v -> startScan(ScanTarget.ETAGE));

        // Listener pour ajouter la bobine
        addBtn.setOnClickListener(v -> addBobine());

        // Listener pour le bouton Retour
        backBtn.setOnClickListener(v -> finish());
    }

    // Démarre le scan avec ZXing
    private void startScan(ScanTarget target) {
        currentScanTarget = target;
        IntentIntegrator integrator = new IntentIntegrator(AddBobineActivity.this);
        integrator.setPrompt(target == ScanTarget.CODE ? "Scannez le code de la bobine" : "Scannez le code de l'étage");
        integrator.setBeepEnabled(true);
        integrator.setOrientationLocked(false);
        integrator.setDesiredBarcodeFormats(IntentIntegrator.ALL_CODE_TYPES);
        integrator.initiateScan();
    }

    // Résultat du scan
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (result != null) {
            if (result.getContents() != null) {
                if (currentScanTarget == ScanTarget.CODE) {
                    scannedCode = result.getContents();
                    // Générer des informations basées sur le code scanné
                    String bobineDetails = generateBobineDetails(scannedCode);
                    scannedCodeView.setText(bobineDetails);
                    Toast.makeText(this, "Code bobine scanné", Toast.LENGTH_SHORT).show();
                } else if (currentScanTarget == ScanTarget.ETAGE) {
                    scannedEtage = result.getContents();
                    // Générer des informations basées sur le code étage scanné
                    String etageDetails = generateEtageDetails(scannedEtage);
                    scannedEtageView.setText(etageDetails);
                    Toast.makeText(this, "Étage scanné", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Scan annulé", Toast.LENGTH_SHORT).show();
            }
        } else {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }

    // Génère les détails de la bobine basés sur le code scanné
    private String generateBobineDetails(String code) {
        // Vérifier si le code correspond à un format avec données détaillées
        if (hasDetailedBobineData(code)) {
            // Simulation d'une base de données ou d'un mapping de codes
            switch (code) {
                case "123456":
                    return "Code: 123456\nLongueur: 1500m\nDiamètre: 150mm\nCouleur: Noir\nType: Standard";
                case "123457":
                    return "Code: 123457\nLongueur: 2000m\nDiamètre: 200mm\nCouleur: Blanc\nType: Premium";
                case "123458":
                    return "Code: 123458\nLongueur: 1800m\nDiamètre: 180mm\nCouleur: Rouge\nType: Industriel";
                case "789012":
                    return "Code: 789012\nLongueur: 1600m\nDiamètre: 160mm\nCouleur: Bleu\nType: Standard";
                case "789013":
                    return "Code: 789013\nLongueur: 2200m\nDiamètre: 220mm\nCouleur: Vert\nType: Premium";
                default:
                    // Pour les autres codes reconnus comme ayant des données détaillées
                    return generateDefaultBobineDetails(code);
            }
        } else {
            // Si pas de données détaillées, afficher seulement le code
            return "Code: " + code;
        }
    }

    // Vérifie si le code de bobine a des données détaillées
    private boolean hasDetailedBobineData(String code) {
        // Logique pour déterminer si le code a des données détaillées
        // Ici, on suppose que les codes courts (6-8 chiffres) ont des données détaillées
        // et les codes longs (plus de 8 chiffres) n'en ont pas
        return code.length() <= 8 && code.matches("\\d+");
    }

    // Génère des détails par défaut pour les bobines reconnues
    private String generateDefaultBobineDetails(String code) {
        int hash = Math.abs(code.hashCode());
        String[] couleurs = {"Noir", "Blanc", "Rouge", "Bleu", "Vert", "Jaune", "Orange"};
        String[] types = {"Standard", "Premium", "Industriel", "Spécial"};

        String couleur = couleurs[hash % couleurs.length];
        String type = types[hash % types.length];
        int longueur = 1000 + (hash % 2000); // Longueur entre 1000 et 3000m
        int diametre = 100 + (hash % 150); // Diamètre entre 100 et 250mm

        return String.format("Code: %s\nLongueur: %dm\nDiamètre: %dmm\nCouleur: %s\nType: %s",
                code, longueur, diametre, couleur, type);
    }

    // Génère les détails de l'étage basés sur le code scanné
    private String generateEtageDetails(String code) {
        // Vérifier si le code correspond à un format avec données détaillées
        if (hasDetailedEtageData(code)) {
            // Simulation d'une base de données ou d'un mapping de codes
            switch (code) {
                case "12586789":
                    return "Code: 12586789\nÉtage: E02\nCouloir: B05\nZone: Stockage A\nSecteur: Nord";
                case "12586790":
                    return "Code: 12586790\nÉtage: F01\nCouloir: A03\nZone: Stockage B\nSecteur: Sud";
                case "12586791":
                    return "Code: 12586791\nÉtage: G03\nCouloir: C07\nZone: Stockage C\nSecteur: Est";
                case "12586792":
                    return "Code: 12586792\nÉtage: H01\nCouloir: D02\nZone: Stockage D\nSecteur: Ouest";
                case "12586793":
                    return "Code: 12586793\nÉtage: J04\nCouloir: E06\nZone: Stockage E\nSecteur: Central";
                default:
                    // Pour les autres codes reconnus comme ayant des données détaillées
                    return generateDefaultEtageDetails(code);
            }
        } else {
            // Si pas de données détaillées, afficher seulement le code
            return "Code: " + code;
        }
    }

    // Vérifie si le code d'étage a des données détaillées
    private boolean hasDetailedEtageData(String code) {
        // Logique pour déterminer si le code a des données détaillées
        // Ici, on suppose que les codes avec 8 chiffres ont des données détaillées
        // et les autres n'en ont pas
        return code.length() == 8 && code.matches("\\d+");
    }

    // Génère des détails par défaut pour les étages reconnus
    private String generateDefaultEtageDetails(String code) {
        int hash = Math.abs(code.hashCode());
        String[] etages = {"E", "F", "G", "H", "J", "K", "L"};
        String[] couloirs = {"A", "B", "C", "D", "E", "F"};
        String[] zones = {"Stockage A", "Stockage B", "Stockage C", "Stockage D", "Stockage E"};
        String[] secteurs = {"Nord", "Sud", "Est", "Ouest", "Central"};

        String etage = etages[hash % etages.length] + String.format("%02d", (hash % 5) + 1);
        String couloir = couloirs[hash % couloirs.length] + String.format("%02d", (hash % 10) + 1);
        String zone = zones[hash % zones.length];
        String secteur = secteurs[hash % secteurs.length];

        return String.format("Code: %s\nÉtage: %s\nCouloir: %s\nZone: %s\nSecteur: %s",
                code, etage, couloir, zone, secteur);
    }

    // Ajoute la bobine dans la base de données
    private void addBobine() {
        if (scannedCode == null || scannedEtage == null) {
            Toast.makeText(this, "Veuillez scanner le code et l'étage avant d'ajouter", Toast.LENGTH_SHORT).show();
            return;
        }

        // Vérifier si la bobine existe déjà
        Bobine existingBobine = db.getBobine(scannedCode);
        if (existingBobine != null && existingBobine.getDateSortie() == null) {
            Toast.makeText(this, "❌ Cette bobine est déjà en stock!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Date actuelle
        String currentDate = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());

        // Extraire les informations des détails générés
        String detailsBobine = scannedCodeView.getText().toString();
        String detailsEtage = scannedEtageView.getText().toString();

        // Création de l'objet Bobine avec les informations
        Bobine bobine = new Bobine(scannedCode, scannedEtage, detailsBobine, detailsEtage, currentDate, null);

        // Ajout dans la base
        db.addBobine(bobine);

        Toast.makeText(this, "✅ Bobine ajoutée avec succès", Toast.LENGTH_SHORT).show();

        // Afficher un résumé de l'ajout
        showSummary(detailsBobine, detailsEtage);
    }

    // Affiche un résumé de l'ajout
    private void showSummary(String detailsBobine, String detailsEtage) {
        String summary = "Résumé de l'ajout:\n\n";

        // Bobine
        summary += "BOBINE:\n";
        String[] bobineLines = detailsBobine.split("\n");
        for (String line : bobineLines) {
            summary += "• " + line + "\n";
        }

        // Emplacement
        summary += "\nEMPLACEMENT:\n";
        String[] etageLines = detailsEtage.split("\n");
        for (String line : etageLines) {
            summary += "• " + line + "\n";
        }

        Toast.makeText(this, summary, Toast.LENGTH_LONG).show();
        finish();
    }
}