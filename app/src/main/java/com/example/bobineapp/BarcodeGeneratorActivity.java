package com.example.bobineapp;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;

public class BarcodeGeneratorActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_barcode_generator);

        ImageView barcodeView = findViewById(R.id.barcode_view);

        // Exemple : Bobine avec couleur et taille
        String bobineCode = "B123-CouleurRouge-Taille1.5";

        try {
            // Générer le BitMatrix
            BitMatrix bitMatrix = new MultiFormatWriter().encode(
                    bobineCode,
                    BarcodeFormat.CODE_128,
                    800, // largeur
                    400  // hauteur
            );

            // Convertir en Bitmap noir/blanc
            int width = bitMatrix.getWidth();
            int height = bitMatrix.getHeight();
            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);

            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    bitmap.setPixel(x, y, bitMatrix.get(x, y) ? 0xFF000000 : 0xFFFFFFFF);
                }
            }

            // Afficher dans l’ImageView
            barcodeView.setImageBitmap(bitmap);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
