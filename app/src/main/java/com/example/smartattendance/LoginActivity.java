package com.example.smartattendance;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {

    EditText emailEt, passwordEt;
    Button loginBtn;
    android.widget.TextView registerLinkTv;
    FirebaseAuth auth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        emailEt = findViewById(R.id.emailEt);
        passwordEt = findViewById(R.id.passwordEt);
        loginBtn = findViewById(R.id.loginBtn);
        registerLinkTv = findViewById(R.id.registerLinkTv);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        loginBtn.setOnClickListener(v -> {
            String email = emailEt.getText().toString().trim();
            String password = passwordEt.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show();
                return;
            }

            auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, task -> {
                        if (task.isSuccessful()) {
                            FirebaseUser user = auth.getCurrentUser();
                            if (user != null) {
                                checkUserRole(user.getUid());
                            }
                        } else {
                            // Detailed error message is often better for debugging/user feedback
                            String error = task.getException() != null ? task.getException().getMessage() : "Unknown authentication failed";
                            Toast.makeText(LoginActivity.this, "Authentication failed: " + error,
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        registerLinkTv.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser != null) {
            checkUserRole(currentUser.getUid());
        }
    }

    private void checkUserRole(String uid) {
        DocumentReference docRef = db.collection("users").document(uid);
        docRef.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                DocumentSnapshot document = task.getResult();
                if (document != null && document.exists()) {
                    String role = document.getString("role");
                    if ("student".equals(role)) {
                        startActivity(new Intent(LoginActivity.this, StudentDashboardActivity.class));
                    } else if ("lecturer".equals(role)) {
                        startActivity(new Intent(LoginActivity.this, LecturerDashboardActivity.class));
                    } else {
                        // Fallback to a generic dashboard if role is not set
                        startActivity(new Intent(LoginActivity.this, DashboardActivity.class));
                    }
                    finish();
                } else {
                    Toast.makeText(this, "User data not found.", Toast.LENGTH_SHORT).show();
                    // Optional: Sign out the user if their data doesn't exist
                    // auth.signOut();
                }
            } else {
                Toast.makeText(this, "Failed to get user role.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
