// File: app/src/main/java/com/karinalestari/kehadiran/KodeQr.java
package com.karinalestari.kehadiran;

import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.zxing.BarcodeFormat;
import com.journeyapps.barcodescanner.BarcodeEncoder;

public class KodeQr extends AppCompatActivity {

    private ImageView qrCodeImageView;
    private TextView nisnTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kode_qr);

        qrCodeImageView = findViewById(R.id.qrCodeImageView);
        nisnTextView = findViewById(R.id.nisnTextView);

        // Ambil NISN dari SharedPreferences
        SharedPreferences sharedPreferences = getSharedPreferences("user_session", MODE_PRIVATE);
        String nisn = sharedPreferences.getString("nisn", null);

        if (nisn != null && !nisn.isEmpty()) {
            nisnTextView.setText("NISN: " + nisn);
            generateQrCode(nisn);
        } else {
            nisnTextView.setText("NISN tidak ditemukan.");
            Toast.makeText(this, "NISN tidak ditemukan di sesi.", Toast.LENGTH_LONG).show();
        }
    }

    private void generateQrCode(String data) {
        try {
            // Inisialisasi BarcodeEncoder
            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
            // Buat Bitmap dari data QR code
            Bitmap bitmap = barcodeEncoder.encodeBitmap(data, BarcodeFormat.QR_CODE, 400, 400); // Lebar dan tinggi QR

            // Tampilkan Bitmap di ImageView
            qrCodeImageView.setImageBitmap(bitmap);
        } catch (Exception e) {
            Toast.makeText(this, "Gagal membuat QR Code: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }
}
