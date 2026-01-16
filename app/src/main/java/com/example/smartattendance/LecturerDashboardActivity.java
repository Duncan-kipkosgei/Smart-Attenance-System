package com.example.smartattendance;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class LecturerDashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lecturer_dashboard);

        Button generateQrBtn = findViewById(R.id.generateQrBtn);
        Button viewReportBtn = findViewById(R.id.viewReportBtn);
        Button logoutBtn = findViewById(R.id.logoutBtn);
        Button profileBtn = findViewById(R.id.profileBtn);

        generateQrBtn.setOnClickListener(v -> {
            startActivity(new Intent(LecturerDashboardActivity.this, GenerateQRActivity.class));
        });

        viewReportBtn.setOnClickListener(v -> {
            startActivity(new Intent(LecturerDashboardActivity.this, AttendanceReportActivity.class));
        });

        logoutBtn.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(LecturerDashboardActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        profileBtn.setOnClickListener(v -> {
            startActivity(new Intent(LecturerDashboardActivity.this, ProfileActivity.class));
        });
    }
}
