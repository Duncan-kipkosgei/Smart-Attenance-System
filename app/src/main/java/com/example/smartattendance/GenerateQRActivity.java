package com.example.smartattendance;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.location.Location;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.journeyapps.barcodescanner.BarcodeEncoder;

public class GenerateQRActivity extends AppCompatActivity {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 100;
    private FusedLocationProviderClient fusedLocationClient;
    private Spinner unitCodeSpinner;
    private ImageView qrImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_generate_qr);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        unitCodeSpinner = findViewById(R.id.unitCodeSpinner);
        Button generateBtn = findViewById(R.id.generateBtn);
        qrImage = findViewById(R.id.qrImage);

        // Populate Spinner
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.science_engineering_courses, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        unitCodeSpinner.setAdapter(adapter);

        generateBtn.setOnClickListener(v -> {
            String selectedItem = unitCodeSpinner.getSelectedItem().toString();
            // Extract unit code (first part of the string)
            String unitCode = selectedItem.split(" - ")[0];
            if (unitCode.isEmpty()) {
                Toast.makeText(this, "Please enter a unit code", Toast.LENGTH_SHORT).show();
                return;
            }

            // Check location permission
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
            } else {
                generateQRWithLocation(unitCode);
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                String selectedItem = unitCodeSpinner.getSelectedItem().toString();
                String unitCode = selectedItem.split(" - ")[0];
                if (!unitCode.isEmpty()) {
                    generateQRWithLocation(unitCode);
                }
            } else {
                Toast.makeText(this, "Location permission is required to generate QR code", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void generateQRWithLocation(String unitCode) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                double latitude = location.getLatitude();
                double longitude = location.getLongitude();
                
                // Format: unitCode;latitude;longitude
                String qrContent = unitCode + ";" + latitude + ";" + longitude;
                
                MultiFormatWriter multiFormatWriter = new MultiFormatWriter();
                try {
                    BitMatrix bitMatrix = multiFormatWriter.encode(qrContent, BarcodeFormat.QR_CODE, 300, 300);
                    BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
                    Bitmap bitmap = barcodeEncoder.createBitmap(bitMatrix);
                    qrImage.setImageBitmap(bitmap);
                    Toast.makeText(this, "QR Code generated with location", Toast.LENGTH_SHORT).show();
                } catch (WriterException e) {
                    e.printStackTrace();
                    Toast.makeText(this, "Error generating QR code", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Unable to get location. Please ensure GPS is enabled.", Toast.LENGTH_LONG).show();
            }
        });
    }
}
