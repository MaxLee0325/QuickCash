package com.example.csci_3130_iteration1.ui.Account;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.annotation.NonNull;

import com.example.csci_3130_iteration1.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;

public class ResetPassword extends AppCompatActivity {

    private EditText emailEditText;
    private Button sendResetLinkButton;
    private TextView statusLabel;
    private Button backToLoginButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_reset_password);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        emailEditText = findViewById(R.id.emailBox);
        sendResetLinkButton = findViewById(R.id.sendResetLinkButton);
        statusLabel = findViewById(R.id.statusLabel);
        backToLoginButton = findViewById(R.id.backToLoginButton);

        sendResetLinkButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                resetPassword();
            }
        });

        backToLoginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                navigateToLogin();
            }
        });
    }

    // Search database if have email send reset email
    private void resetPassword() {
        String email = emailEditText.getText().toString().trim();

        if (email.isEmpty()) {
            statusLabel.setText(getString(R.string.empty_email));
            Toast.makeText(this, "Please enter the email address you used to register", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            statusLabel.setText(getString(R.string.invalid_email));
            Toast.makeText(this, "Invalid email address", Toast.LENGTH_SHORT).show();
            return;
        }

        // Search Firebase Realtime Database If have email
        DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("users");
        dbRef.orderByChild("email").equalTo(email)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            // If have send reset email
                            FirebaseAuth.getInstance().sendPasswordResetEmail(email)
                                    .addOnCompleteListener(task -> {
                                        if (task.isSuccessful()) {
                                            statusLabel.setText("Reset email has been sent, please check your email and reset your password.");
                                            Toast.makeText(ResetPassword.this,
                                                    "Reset password email has been sent. Please check your email and reset your password.",
                                                    Toast.LENGTH_LONG).show();
                                            // After User set new password back automatically
                                            navigateToLogin();
                                        } else {
                                            String error = task.getException() != null ? task.getException().getMessage() : "Send Fail";
                                            statusLabel.setText(error);
                                            Toast.makeText(ResetPassword.this, "Error: " + error, Toast.LENGTH_LONG).show();
                                        }
                                    });
                        } else {
                            // If not find
                            statusLabel.setText("This email is not registered.");
                            Toast.makeText(ResetPassword.this, "This email is not registered.", Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        statusLabel.setText("Database error: " + error.getMessage());
                        Toast.makeText(ResetPassword.this, "Database error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void navigateToLogin() {
        startActivity(new Intent(ResetPassword.this, Login.class));
        finish();
    }
}