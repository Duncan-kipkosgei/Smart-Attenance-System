package com.example.smartattendance;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileActivity extends AppCompatActivity {

    private TextView nameTv, regNoTv, roleTv, departmentTv;
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        nameTv = findViewById(R.id.nameTv);
        regNoTv = findViewById(R.id.regNoTv);
        roleTv = findViewById(R.id.roleTv);
        departmentTv = findViewById(R.id.departmentTv);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser != null) {
            loadUserProfile(currentUser.getUid());
        } else {
            // No user is signed in, handle appropriately
            Toast.makeText(this, "No user signed in.", Toast.LENGTH_SHORT).show();
            finish(); // Close the profile activity
        }
    }

    private void loadUserProfile(String uid) {
        DocumentReference docRef = db.collection("users").document(uid);
        docRef.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                DocumentSnapshot document = task.getResult();
                if (document != null && document.exists()) {
                    String name = document.getString("name");
                    String regNo = document.getString("regNo");
                    String role = document.getString("role");
                    String department = document.getString("department");

                    nameTv.setText("Name: " + name);
                    regNoTv.setText("Registration No: " + (regNo != null ? regNo : "N/A"));
                    roleTv.setText("Role: " + role);
                    departmentTv.setText("Department: " + (department != null ? department : "N/A"));
                } else {
                    Toast.makeText(ProfileActivity.this, "User data not found.", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(ProfileActivity.this, "Failed to load profile.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
