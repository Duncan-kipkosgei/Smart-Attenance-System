package com.example.smartattendance;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private EditText nameEt, emailEt, passwordEt;
    private RadioGroup roleRadioGroup;
    private RadioButton studentRb, lecturerRb;
    private Button registerBtn;
    private TextView loginLinkTv;

    private android.widget.Spinner departmentSpinner;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Initialize Firebase
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Initialize Views
        nameEt = findViewById(R.id.nameEt);
        emailEt = findViewById(R.id.emailEt);
        passwordEt = findViewById(R.id.passwordEt);
        roleRadioGroup = findViewById(R.id.roleRadioGroup);
        studentRb = findViewById(R.id.studentRb);
        lecturerRb = findViewById(R.id.lecturerRb);
        departmentSpinner = findViewById(R.id.departmentSpinner);
        registerBtn = findViewById(R.id.registerBtn);
        loginLinkTv = findViewById(R.id.loginLinkTv);

        // Setup Department Spinner
        String[] departments = {"Computer Science", "Information Technology", "Electrical Engineering", "Civil Engineering", "Mechanical Engineering"};
        android.widget.ArrayAdapter<String> adapter = new android.widget.ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, departments);
        departmentSpinner.setAdapter(adapter);

        // Register Button Click
        registerBtn.setOnClickListener(v -> registerUser());

        // Login Link Click
        loginLinkTv.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void registerUser() {
        String name = nameEt.getText().toString().trim();
        String email = emailEt.getText().toString().trim();
        String password = passwordEt.getText().toString().trim();
        String role = studentRb.isChecked() ? "student" : "lecturer";
        String department = departmentSpinner.getSelectedItem().toString();

        if (TextUtils.isEmpty(name)) {
            nameEt.setError("Name is required");
            return;
        }
        if (TextUtils.isEmpty(email)) {
            emailEt.setError("Email is required");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            passwordEt.setError("Password is required");
            return;
        }
        if (password.length() < 6) {
            passwordEt.setError("Password must be at least 6 characters");
            return;
        }

        // Create User in Firebase Auth
        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            FirebaseUser user = auth.getCurrentUser();
                            saveUserToFirestore(user, name, email, role, department);
                        } else {
                            Toast.makeText(RegisterActivity.this, "Registration failed: " + task.getException().getMessage(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void saveUserToFirestore(FirebaseUser user, String name, String email, String role, String department) {
        if (user == null) return;

        Map<String, Object> userMap = new HashMap<>();
        userMap.put("uid", user.getUid());
        userMap.put("name", name);
        userMap.put("email", email);
        userMap.put("role", role);
        userMap.put("department", department);

        db.collection("users").document(user.getUid())
                .set(userMap)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            Toast.makeText(RegisterActivity.this, "Account created successfully!", Toast.LENGTH_SHORT).show();
                            navigateToDashboard(role);
                        } else {
                            Toast.makeText(RegisterActivity.this, "Failed to save user data: " + task.getException().getMessage(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void navigateToDashboard(String role) {
        Intent intent;
        if ("student".equals(role)) {
            intent = new Intent(RegisterActivity.this, StudentDashboardActivity.class);
        } else {
            intent = new Intent(RegisterActivity.this, LecturerDashboardActivity.class);
        }
        // Clear back stack so user can't go back to register
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}
