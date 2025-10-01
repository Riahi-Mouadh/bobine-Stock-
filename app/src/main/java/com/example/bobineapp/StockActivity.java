package com.example.bobineapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class StockActivity extends AppCompatActivity {
    private DatabaseHelper db;
    private LinearLayout container;
    private TextView tvEmptyState, tvTotalCount, tvStockCount, tvLastUpdate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stock);

        db = new DatabaseHelper(this);
        container = findViewById(R.id.stock_container);
        tvEmptyState = findViewById(R.id.tv_empty_state);
        tvTotalCount = findViewById(R.id.tv_total_count);
        tvStockCount = findViewById(R.id.tv_stock_count);
        tvLastUpdate = findViewById(R.id.tv_last_update);

        setupBackButton();
        displayStock();
        updateLastUpdateTime();
    }

    private void setupBackButton() {
        findViewById(R.id.back_button).setOnClickListener(v -> finish());
    }

    private void displayStock() {
        container.removeAllViews();

        List<Bobine> bobines = db.getAllBobines();

        // Mettre à jour les statistiques
        updateStatistics(bobines);

        if (bobines.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
        } else {
            tvEmptyState.setVisibility(View.GONE);

            for (int i = 0; i < bobines.size(); i++) {
                Bobine bobine = bobines.get(i);
                addBobineCard(bobine, i);
            }
        }
    }

    private void updateStatistics(List<Bobine> bobines) {
        int total = bobines.size();
        tvTotalCount.setText(String.valueOf(total));
        tvStockCount.setText(String.valueOf(total));

        // Ici vous pouvez ajouter d'autres statistiques si nécessaire
        // Par exemple : bobines avec alertes, bobines récentes, etc.
    }

    private void updateLastUpdateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
        String currentTime = sdf.format(new Date());
        tvLastUpdate.setText(currentTime);
    }

    private void addBobineCard(Bobine bobine, int position) {
        CardView cardView = (CardView) LayoutInflater.from(this)
                .inflate(R.layout.item_bobine_stock, container, false);

        TextView tvCode = cardView.findViewById(R.id.tv_code);
        TextView tvLocation = cardView.findViewById(R.id.tv_location);
        TextView tvDate = cardView.findViewById(R.id.tv_date);
        TextView tvTime = cardView.findViewById(R.id.tv_time);
        View statusIndicator = cardView.findViewById(R.id.status_indicator);

        // Appliquer une alternance de couleurs subtile
        if (position % 2 == 0) {
            cardView.setCardBackgroundColor(ContextCompat.getColor(this, R.color.surface));
        } else {
            cardView.setCardBackgroundColor(ContextCompat.getColor(this, R.color.surface_variant));
        }

        tvCode.setText(bobine.getCodeBobine());
        tvLocation.setText("Étage " + bobine.getEtage() + " - Couloir " + bobine.getCouloir());

        // Formater date et heure
        String[] dateTime = formatDateTimeWithSeconds(bobine.getDateEntree());
        tvDate.setText(dateTime[0]);
        tvTime.setText(dateTime[1]);

        // Définir la couleur de l'indicateur de statut
        setStatusIndicator(statusIndicator, bobine);

        // Ajouter un clic sur l'élément
        cardView.setOnClickListener(v -> showBobineDetails(bobine));

        container.addView(cardView);
    }

    private void setStatusIndicator(View indicator, Bobine bobine) {
        // Vous pouvez personnaliser la couleur en fonction du statut
        // Par exemple : vert pour récent, orange pour ancien, etc.
        int colorRes = R.color.success; // Par défaut vert
        indicator.setBackgroundColor(ContextCompat.getColor(this, colorRes));
    }

    private String[] formatDateTimeWithSeconds(String dateTime) {
        String[] result = new String[2];

        try {
            if (dateTime.contains(" ")) {
                String[] parts = dateTime.split(" ");
                result[0] = parts[0];

                if (parts.length > 1) {
                    String timePart = parts[1];
                    if (timePart.length() == 5) {
                        result[1] = timePart + ":00";
                    } else if (timePart.length() >= 8) {
                        result[1] = timePart.substring(0, 8);
                    } else {
                        result[1] = timePart + ":00";
                    }
                } else {
                    result[1] = "00:00:00";
                }
            } else {
                result[0] = dateTime.length() > 10 ? dateTime.substring(0, 10) : dateTime;
                result[1] = "00:00:00";
            }
        } catch (Exception e) {
            result[0] = dateTime;
            result[1] = "00:00:00";
        }

        return result;
    }

    private void showBobineDetails(Bobine bobine) {
        String[] dateTime = formatDateTimeWithSeconds(bobine.getDateEntree());

        new android.app.AlertDialog.Builder(this)
                .setTitle("Détails de la bobine")
                .setMessage(
                        "📦 Code: " + bobine.getCodeBobine() + "\n\n" +
                                "📍 Localisation: Étage " + bobine.getEtage() + ", Couloir " + bobine.getCouloir() + "\n\n" +
                                "📅 Date d'entrée: " + dateTime[0] + "\n\n" +
                                "⏰ Heure d'ajout: " + dateTime[1] + "\n\n" +
                                "🆔 Référence: " + bobine.getDateEntree()
                )
                .setPositiveButton("Fermer", null)
                .setNeutralButton("Modifier", (dialog, which) -> {
                    // Action de modification
                })
                .show();
    }
}