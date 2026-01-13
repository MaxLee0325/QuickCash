package com.example.csci_3130_iteration1.ui.Account;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.csci_3130_iteration1.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class AccountConfirmation extends AppCompatActivity {

    Button backToLoginButton;
    Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable checkVerificationRunnable = new Runnable() {
        @Override
        public void run() {
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user != null) {
                // Checking if email is verified and if verified sets verified data as yes
                user.reload().addOnCompleteListener(task -> {
                    if (user.isEmailVerified()) {
                        DatabaseReference dbRef = FirebaseDatabase.getInstance()
                                .getReference("users")
                                .child(user.getUid());

                        dbRef.child("verification").setValue("yes")
                                .addOnSuccessListener(aVoid -> {
                                    Toast.makeText(AccountConfirmation.this, "Email verified!", Toast.LENGTH_SHORT).show();
                                    Toast.makeText(AccountConfirmation.this, "Email verified!", Toast.LENGTH_SHORT).show();

                                    finish();
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(AccountConfirmation.this, "Error updating verification status: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                });
                    } else {
                        handler.postDelayed(this, 10000);
                    }
                });
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account_confirmation);

        backToLoginButton = findViewById(R.id.backToLoginButton);
        backToLoginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(AccountConfirmation.this, Login.class));
            }
        });

        handler.postDelayed(checkVerificationRunnable, 10000);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(checkVerificationRunnable);
    }
}
