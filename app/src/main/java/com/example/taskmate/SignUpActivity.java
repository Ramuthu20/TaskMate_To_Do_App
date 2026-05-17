package com.example.taskmate;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class SignUpActivity extends AppCompatActivity {

    private TextInputEditText etSignUpUsername, etSignUpEmail, etSignUpPassword, etSignUpConfirmPassword;
    private Button btnRegister;
    private TextView btnSignInNavigation;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etSignUpUsername = findViewById(R.id.etSignUpUsername);
        etSignUpEmail = findViewById(R.id.etSignUpEmail);
        etSignUpPassword = findViewById(R.id.etSignUpPassword);
        etSignUpConfirmPassword = findViewById(R.id.etSignUpConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        btnSignInNavigation = findViewById(R.id.btnSignInNavigation);

        btnRegister.setOnClickListener(v -> registerUser());

        btnSignInNavigation.setOnClickListener(v -> {
            startActivity(new Intent(SignUpActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void registerUser() {
        String username = etSignUpUsername.getText().toString().trim();
        String email = etSignUpEmail.getText().toString().trim();
        String password = etSignUpPassword.getText().toString().trim();
        String confirmPassword = etSignUpConfirmPassword.getText().toString().trim();

        if (username.isEmpty()) {
            etSignUpUsername.setError("Username is required");
            etSignUpUsername.requestFocus();
            return;
        }
        if (email.isEmpty()) {
            etSignUpEmail.setError("Email is required");
            etSignUpEmail.requestFocus();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etSignUpEmail.setError("Enter a valid email");
            etSignUpEmail.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            etSignUpPassword.setError("Password is required");
            etSignUpPassword.requestFocus();
            return;
        }
        if (password.length() < 6) {
            etSignUpPassword.setError("Password must be at least 6 characters");
            etSignUpPassword.requestFocus();
            return;
        }
        if (!password.equals(confirmPassword)) {
            etSignUpConfirmPassword.setError("Passwords do not match");
            etSignUpConfirmPassword.requestFocus();
            return;
        }

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        String userId = mAuth.getCurrentUser().getUid();

                        Map<String, Object> userMap = new HashMap<>();
                        userMap.put("username", username);
                        userMap.put("email", email);
                        userMap.put("uid", userId);

                        db.collection("users").document(userId)
                                .set(userMap)
                                .addOnSuccessListener(unused -> {
                                    Toast.makeText(SignUpActivity.this,
                                            "Account created successfully!",
                                            Toast.LENGTH_LONG).show();
                                    mAuth.signOut();
                                    Intent intent = new Intent(SignUpActivity.this, LoginActivity.class);
                                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                    startActivity(intent);
                                    finish();
                                })
                                .addOnFailureListener(e -> Toast.makeText(SignUpActivity.this,
                                        "Failed: " + e.getMessage(),
                                        Toast.LENGTH_LONG).show());
                    } else {
                        Toast.makeText(SignUpActivity.this,
                                "Sign up failed: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}