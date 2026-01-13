package com.example.csci_3130_iteration1.ui.Account;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.StrictMode;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.firebase.JobApplicationsCRUD;
import com.example.csci_3130_iteration1.firebase.JobOffersCRUD;
import com.example.csci_3130_iteration1.models.JobApplication;
import com.example.csci_3130_iteration1.models.JobOffer;
import com.example.csci_3130_iteration1.ui.Employee.MainActivity;
import com.example.csci_3130_iteration1.ui.Employer.EmployerDashboard;
import com.example.csci_3130_iteration1.validator.CredentialValidator;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.List;

public class Login extends AppCompatActivity {
    SharedPreferences sharedPreferences;
    SharedPreferences.Editor editor;
    private FirebaseAuth mAuth;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        //this allows access token to be retrieved from firebase
        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
        StrictMode.setThreadPolicy(policy);

        sharedPreferences=getSharedPreferences("UserInfo", MODE_PRIVATE);
        editor=sharedPreferences.edit();

        initializeSpinner();
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                new AlertDialog.Builder(Login.this)
                        .setTitle("LoginWarning")
                        .setMessage("You should login to access!")
                        .setCancelable(false)
                        .setPositiveButton("OK", (dialog, which) -> {
                            dialog.dismiss();
                        })
                        .show();
            }
        });
        if (sharedPreferences.getBoolean("isLoggedIn", false)){
            if(sharedPreferences.getString("role", null).equals("Employer")) {
                Intent intent = new Intent(Login.this, EmployerDashboard.class);
                startActivity(intent);
                finish();
            }
            else{
                Intent intent = new Intent(Login.this, MainActivity.class);
                startActivity(intent);
                finish();
            }
        }

        mAuth = FirebaseAuth.getInstance();

        Button buttonLogin = findViewById(R.id.LoginButton);
        buttonLogin.setOnClickListener(view -> validateCredentials());
        setUpJumpToRegisterButton();
        setUpForgetPasswordButton();
        getNotificationPermission();
    }

    private void getNotificationPermission(){
        if(ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED){
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
    }

    private void getFCMToken() {
        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        String token = task.getResult();
                        Log.i("FCM Token", token);
                        editor.putString("fcmToken", token);
                        editor.apply();
                        updateTokenIfNecessary(token);
                    }
                    else {
                        Log.i("FCM Token", "Failed to get token");
                    }
                });
    }

    private void updateTokenIfNecessary(String token){
        JobOffersCRUD jobOfferCRUD = new JobOffersCRUD();
        jobOfferCRUD.getJobOffers( new JobOffersCRUD.OnDataRetrievedListener() {
            @Override
            public void onSuccess(List<JobOffer> jobOffers) {
                if(jobOffers != null) {
                    for (JobOffer jobOffer : jobOffers) {
                        if (getRole().equals("Employer")) {
                            if (getEmailAddress().equals(jobOffer.getEmployerEmail()) && !token.equals(jobOffer.getEmployerToken())) {
                                jobOffer.setEmployerToken(token);
                                jobOfferCRUD.updateJobOffer(Login.this, jobOffer, jobOffer.getJobOfferId());
                            }
                        }
                        else{
                            if (getEmailAddress().equals(jobOffer.getCandidateEmail()) && !token.equals(jobOffer.getEmployeeToken())) {
                                jobOffer.setEmployeeToken(token);
                                jobOfferCRUD.updateJobOffer(Login.this, jobOffer, jobOffer.getJobOfferId());
                            }
                        }
                    }
                }
            }
            @Override
            public void onFailure(String errorMessage) {
                Log.e("Error", errorMessage);
            }
        });
        if(getRole().equals("Employee")){
            JobApplicationsCRUD jobApplicationCRUD = new JobApplicationsCRUD();
            jobApplicationCRUD.getJobApplications( new JobApplicationsCRUD.OnDataRetrievedListener() {
                @Override
                public void onSuccess(List<JobApplication> jobApplications) {
                    for (JobApplication jobApplication : jobApplications) {
                        if (getEmailAddress().equals(jobApplication.getUserEmail()) && !token.equals(jobApplication.getEmployeeToken())) {
                            jobApplication.setEmployeeToken(token);
                            jobApplicationCRUD.updateJobApplication(Login.this, jobApplication, jobApplication.getApplicationId());
                        }
                    }
                }
                @Override
                public void onFailure(String errorMessage) {
                    Log.e("Error", errorMessage);
                }
            });
        }

    }

    private void setUpJumpToRegisterButton() {
        Button jumpToRegister = findViewById(R.id.RegisterButton);
        jumpToRegister.setOnClickListener(view -> {
            Intent intent = new Intent(Login.this, Register.class);
            startActivity(intent);
        });
    }

    private void setUpForgetPasswordButton() {
        Button resetPassword = findViewById(R.id.ResetPasswordButton);
        resetPassword.setOnClickListener(view -> {
            Intent intent = new Intent(Login.this, ResetPassword.class);
            startActivity(intent);
        });
    }

    private void validateCredentials() {
        String emailAddress = getEmailAddress();
        String errorMessage = "";
        String password = getPassword();
        String role = getRole();

        CredentialValidator validator = new CredentialValidator();
        if (validator.isEmptyEmailAddress(emailAddress)) {
            errorMessage = getResources().getString(R.string.EMPTY_EMAIL_ADDRESS);
        }
        else if(!validator.isValidEmailAddress(emailAddress)){
            errorMessage = getResources().getString(R.string.INVALID_EMAIL_ADDRESS);
        }
        else if(!validator.isValidPassword(password)){
            errorMessage = getResources().getString(R.string.INVALID_PASSWORD);
        }
        else if(!validator.isValidRole(role)){
            errorMessage = getResources().getString(R.string.INVALID_ROLE);
        }
        setStatusMessage(errorMessage);
        if(errorMessage.isEmpty())
            verifyCredentials(emailAddress, password, role);

    }

    private void verifyCredentials(String email, String password, String role) {

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            // Sign in success, update UI with the signed-in user's information
                            FirebaseUser user = mAuth.getCurrentUser();
                            assert user != null;
                            checkUserRole(user.getUid(), role);
                        } else {
                            // If sign in fails, display a message to the user.
                            Toast.makeText(Login.this, "Authentication failed.",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void confirmLogin(String userName){
        getFCMToken();
        editor.putBoolean("isLoggedIn", true);
        editor.putString("email", getEmailAddress());
        editor.putString("role", getRole());
        editor.putString("password", getPassword());
        editor.putString("userName", userName);
        editor.apply();
        if(getRole().equals("Employer")) {
            Intent intent = new Intent(Login.this, EmployerDashboard.class);
            intent.putExtra("From", "Login");
            startActivity(intent);
        }
        else{
            Intent intent = new Intent(Login.this, MainActivity.class);
            intent.putExtra("From", "Login");
            startActivity(intent);
        }
    }

    private void checkUserRole(String userId, String enteredRole) {
        DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("users").child(userId);
        dbRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String storedRole = snapshot.child("role").getValue(String.class);
                    String userName = snapshot.child("username").getValue(String.class);
                    if (storedRole != null && storedRole.equals(enteredRole)) {
                        confirmLogin(userName);
                        Toast.makeText(getApplicationContext(), "Login Successful.",
                                Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(Login.this, "Role mismatch! Access denied.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(Login.this, "User data not found.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(Login.this, "Error fetching user role.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    protected String getEmailAddress() {
        EditText emailBox = findViewById(R.id.emailBox);
        return emailBox.getText().toString().trim();
    }

    protected String getPassword() {
        EditText passwordBox = findViewById(R.id.passwordBox);
        return passwordBox.getText().toString().trim();
    }

    protected String getRole() {
        Spinner roleSpinner = findViewById(R.id.roleSpinner);
        return roleSpinner.getSelectedItem().toString().trim();
    }

    protected void setStatusMessage(String message) {
        TextView statusLabel = findViewById(R.id.statusLabel);
        statusLabel.setText(message.trim());
    }

    public void initializeSpinner(){
        Spinner roleSpinner = findViewById(R.id.roleSpinner);
        String[] roles = getResources().getStringArray(R.array.roles);
        ArrayAdapter adapter = new ArrayAdapter(this, android.R.layout.simple_spinner_item, roles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        roleSpinner.setAdapter(adapter);
    }
}
