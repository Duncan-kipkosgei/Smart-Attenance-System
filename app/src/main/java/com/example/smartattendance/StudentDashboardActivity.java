package com.example.smartattendance;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class StudentDashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);

        Button scanQrBtn = findViewById(R.id.scanQrBtn);
        Button logoutBtn = findViewById(R.id.logoutBtn);
        Button profileBtn = findViewById(R.id.profileBtn);

        scanQrBtn.setOnClickListener(v -> {
            startActivity(new Intent(StudentDashboardActivity.this, ScanActivity.class));
        });

        logoutBtn.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(StudentDashboardActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        profileBtn.setOnClickListener(v -> {
            startActivity(new Intent(StudentDashboardActivity.this, ProfileActivity.class));
        });
    }
}
