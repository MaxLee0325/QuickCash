package com.example.csci_3130_iteration1.ui.Account;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.csci_3130_iteration1.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

// This is the registration page that the user will see when they first open the app
public class Register extends AppCompatActivity {

    private EditText editTextUserName, editTextPhoneNumber, editTextEmail, editTextPassword;
    private Button buttonReg;
    private Spinner roleSpinner;
    private TextView statusLabel;
    private FirebaseAuth mAuth;
    private Button buttonLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();

        editTextUserName = findViewById(R.id.userName);
        editTextPhoneNumber = findViewById(R.id.phoneNumber);
        editTextEmail = findViewById(R.id.emailBox);
        editTextPassword = findViewById(R.id.passwordBox);
        buttonReg = findViewById(R.id.registerButton);
        statusLabel = findViewById(R.id.statusLabel);
        roleSpinner = findViewById(R.id.roleSpinner);
        buttonLogin = findViewById(R.id.loginButton);

        loadRoleSpinner();
        setupRegistrationButton();
        moveToLoginPage();
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (getCurrentFocus() != null) {
            InputMethodManager inputMethodManager = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            inputMethodManager.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
        }
        return super.dispatchTouchEvent(ev);
    }

    public void loadRoleSpinner() {
        String[] roles = {"Select your role", "Employee", "Employer"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, roles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        roleSpinner.setAdapter(adapter);
    }

    public void setupRegistrationButton() {
        buttonReg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                performRegistration();
            }
        });
    }

    public void moveToLoginPage() {
        buttonLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(Register.this, Login.class));
            }
        });
    }


    private void performRegistration() {
        statusLabel.setText("");

        String username = editTextUserName.getText().toString().trim();
        String phoneNumber = editTextPhoneNumber.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();
        String role = roleSpinner.getSelectedItem().toString();

        if (TextUtils.isEmpty(username)) {
            Toast.makeText(Register.this, "Empty user name", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(phoneNumber)) {
            Toast.makeText(Register.this, "Empty phone number", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!phoneNumber.matches("\\d{10}")) {
            Toast.makeText(Register.this, "Invalid phone number", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(email)) {
            Toast.makeText(Register.this, "Empty email address", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(Register.this, "Invalid email address", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isValidPassword(password)) {
            Toast.makeText(Register.this, "Invalid password", Toast.LENGTH_SHORT).show();
            return;
        }

        if (role.equals("Select your role")) {
            Toast.makeText(Register.this, "Invalid user role", Toast.LENGTH_SHORT).show();
            return;
        }

        statusLabel.setText("");

        // Create the user account
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(Register.this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            FirebaseUser user = mAuth.getCurrentUser();
                            if (user != null) {
                                // Save user information to the Realtime Database
                                DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("users");
                                String uid = user.getUid();

                                // Create a user data
                                Map<String, Object> userInfo = new HashMap<>();
                                userInfo.put("username", username);
                                userInfo.put("phoneNumber", phoneNumber);
                                userInfo.put("email", email);
                                userInfo.put("role", role);
                                userInfo.put("uid", uid);
                                userInfo.put("verification", "no");

                                dbRef.child(uid).setValue(userInfo)
                                        .addOnSuccessListener(aVoid -> {
                                            // If account registration is successful, send verification email
                                            user.sendEmailVerification()
                                                    .addOnCompleteListener(verificationTask -> {
                                                        if (verificationTask.isSuccessful()) {
                                                            Toast.makeText(Register.this,
                                                                    "Verification email sent. Please check your email.",
                                                                    Toast.LENGTH_SHORT).show();
                                                            startActivity(new Intent(Register.this, Login.class));
                                                        } else {
                                                            Toast.makeText(Register.this,
                                                                    "Failed to send verification email.",
                                                                    Toast.LENGTH_SHORT).show();
                                                        }
                                                    });
                                        })
                                        .addOnFailureListener(e -> {
                                            Toast.makeText(Register.this,
                                                    "Failed to save account info: " + e.getMessage(),
                                                    Toast.LENGTH_SHORT).show();
                                        });
                            }
                        } else {
                            if (task.getException() instanceof com.google.firebase.auth.FirebaseAuthUserCollisionException) {
                                Toast.makeText(Register.this, "This email address is already in use.", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(Register.this, "Authentication failed: ", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
                });
    }

    private boolean isValidPassword(String password) {
        if (password == null) {
            return false;
        }
        /* Contains at least one lowercase letter, at least one digit, and either at least one uppercase letter
           or at least one special character, with a total length of at least 8 characters */
        return password.matches("^(?=.*[a-z])(?=.*\\d)(?:(?=.*[A-Z])|(?=.*[^A-Za-z0-9])).{8,}$");
    }
}
