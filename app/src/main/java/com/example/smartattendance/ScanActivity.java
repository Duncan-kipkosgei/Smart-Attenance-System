package com.example.smartattendance;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ScanActivity extends AppCompatActivity {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 101;
    private static final double MAX_DISTANCE_METERS = 50.0; // 50 meters radius
    private FusedLocationProviderClient fusedLocationClient;
    private String pendingQRData = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        Button scanBtn = findViewById(R.id.scanBtn);
        scanBtn.setOnClickListener(v -> {
            IntentIntegrator integrator = new IntentIntegrator(ScanActivity.this);
            integrator.setPrompt("Scan Attendance QR");
            integrator.setBeepEnabled(true);
            integrator.setOrientationLocked(true);
            integrator.initiateScan();
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (result != null && result.getContents() != null) {
            String scannedData = result.getContents();
            processQRCode(scannedData);
        }
    }

    private void processQRCode(String scannedData) {
        // Parse QR data: format is "unitCode;latitude;longitude" or just "unitCode" for old QR codes
        String[] parts = scannedData.split(";");
        
        if (parts.length == 3) {
            // New format with location
            String unitCode = parts[0];
            double qrLatitude = Double.parseDouble(parts[1]);
            double qrLongitude = Double.parseDouble(parts[2]);
            
            // Check location permission
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                pendingQRData = scannedData;
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
            } else {
                validateLocationAndSave(unitCode, qrLatitude, qrLongitude);
            }
        } else {
            // Old format without location - allow for backward compatibility
            saveAttendance(parts[0]);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (pendingQRData != null) {
                    processQRCode(pendingQRData);
                    pendingQRData = null;
                }
            } else {
                Toast.makeText(this, "Location permission is required to mark attendance", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void validateLocationAndSave(String unitCode, double qrLatitude, double qrLongitude) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                double studentLatitude = location.getLatitude();
                double studentLongitude = location.getLongitude();
                
                // Calculate distance between student and QR location
                float[] results = new float[1];
                Location.distanceBetween(studentLatitude, studentLongitude, qrLatitude, qrLongitude, results);
                float distance = results[0];
                
                if (distance <= MAX_DISTANCE_METERS) {
                    // Student is within range
                    saveAttendance(unitCode);
                } else {
                    // Student is too far
                    Toast.makeText(this, "You are too far from the lecture hall. Distance: " + Math.round(distance) + "m (Max: " + Math.round(MAX_DISTANCE_METERS) + "m)", Toast.LENGTH_LONG).show();
                    finish();
                }
            } else {
                Toast.makeText(this, "Unable to get your location. Please ensure GPS is enabled.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void saveAttendance(String unitCode) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String studentId = FirebaseAuth.getInstance().getUid();
        String todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        db.collection("attendance")
                .whereEqualTo("studentId", studentId)
                .whereEqualTo("unitCode", unitCode)
                .whereEqualTo("date", todayDate)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        QuerySnapshot querySnapshot = task.getResult();
                        if (querySnapshot != null && querySnapshot.isEmpty()) {
                            // No record found, so save attendance
                            Map<String, Object> attendance = new HashMap<>();
                            attendance.put("studentId", studentId);
                            attendance.put("unitCode", unitCode);
                            attendance.put("date", todayDate);
                            attendance.put("time", new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date()));

                            db.collection("attendance")
                                    .add(attendance)
                                    .addOnSuccessListener(documentReference -> {
                                        Toast.makeText(this, "Attendance Saved", Toast.LENGTH_SHORT).show();
                                        finish();
                                    })
                                    .addOnFailureListener(e -> {
                                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                    });
                        } else {
                            // A record already exists
                            Toast.makeText(this, "Attendance already marked for this unit today.", Toast.LENGTH_LONG).show();
                            finish();
                        }
                    } else {
                        Toast.makeText(this, "Error checking attendance: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
