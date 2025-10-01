package com.example.bobineapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {
    private List<HistoryItem> historyItems;

    public HistoryAdapter(List<HistoryItem> historyItems) {
        this.historyItems = historyItems;
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.activity_history_item, parent, false);
        return new HistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        HistoryItem historyItem = historyItems.get(position);
        holder.bind(historyItem);
    }

    @Override
    public int getItemCount() {
        return historyItems.size();
    }

    static class HistoryViewHolder extends RecyclerView.ViewHolder {
        private ImageView historyIcon;
        private TextView historyAction, historyDetails, historyTimestamp, historyCode;

        public HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            historyIcon = itemView.findViewById(R.id.history_icon);
            historyAction = itemView.findViewById(R.id.history_action);
            historyDetails = itemView.findViewById(R.id.history_details);
            historyTimestamp = itemView.findViewById(R.id.history_timestamp);
            historyCode = itemView.findViewById(R.id.history_code);
        }

        public void bind(HistoryItem historyItem) {
            // Extraire le code de la bobine des détails si possible
            String details = historyItem.getDetails();
            String code = extractCodeFromDetails(details);

            historyCode.setText(code != null ? code : "N/A");
            historyAction.setText(historyItem.getAction());
            historyDetails.setText(details);
            historyTimestamp.setText(historyItem.getTimestamp());

            // Définir l'icône et la couleur en fonction de l'action
            switch (historyItem.getAction()) {
                case "AJOUT":
                    historyIcon.setImageResource(R.drawable.ic_add);
                    historyIcon.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF4CAF50));
                    break;
                case "RETRAIT":
                    historyIcon.setImageResource(R.drawable.ic_remove);
                    historyIcon.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFFF44336));
                    break;
                case "SUPPRESSION":
                    historyIcon.setImageResource(R.drawable.ic_delete);
                    historyIcon.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFFF44336));
                    break;
                case "HISTORIQUE":
                    historyIcon.setImageResource(R.drawable.ic_clear);
                    historyIcon.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFFFF9800));
                    break;
                default:
                    historyIcon.setImageResource(R.drawable.ic_info);
                    historyIcon.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF2196F3));
                    break;
            }
        }

        private String extractCodeFromDetails(String details) {
            // Extraire le code de la bobine du texte des détails
            // Exemple: "Bobine ABC123 ajoutée au stock" -> "ABC123"
            if (details != null && details.contains("Bobine ")) {
                String[] parts = details.split("Bobine ");
                if (parts.length > 1) {
                    String codePart = parts[1].split(" ")[0];
                    return codePart;
                }
            }
            return null;
        }
    }
}