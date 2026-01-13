package com.example.csci_3130_iteration1.ui.Employee;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.firebase.UserProfileCRUD;
import com.example.csci_3130_iteration1.models.JobPost;
import com.example.csci_3130_iteration1.models.UserProfile;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import kotlinx.coroutines.Job;

public class EmployerProfileActivity extends AppCompatActivity {
    private TextView tvEmployerName, tvEmployerEmail;
    private Button btnAddToPreferred;
    String employerEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employer_profile);

        tvEmployerName = findViewById(R.id.tvEmployerName);
        tvEmployerEmail = findViewById(R.id.tvEmployerEmail);
        btnAddToPreferred = findViewById(R.id.btnAddToPreferred);

        Intent intent = getIntent();
        String employerName = intent.getStringExtra("employerName");
        employerEmail = intent.getStringExtra("employerEmail");
        tvEmployerName.setText(employerName);
        tvEmployerEmail.setText(employerEmail);

        btnAddToPreferred.setOnClickListener(v -> addEmployerToPreferred(employerEmail));

        Button BackButton = findViewById(R.id.BackToJob);

        JobPost job = (JobPost) getIntent().getSerializableExtra("job");

        BackButton.setOnClickListener(v -> {
            Intent intent1 = new Intent(EmployerProfileActivity.this, JobDetailActivity.class);
            intent1.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            intent1.putExtra("job", job);
            startActivity(intent1);
            finish();
        });
        initializeRating();
    }


    private void initializeRating() {
        TextView rating_text = findViewById(R.id.tvEmployerRating);
        UserProfileCRUD crud = new UserProfileCRUD();
        crud.getUserProfile(new UserProfileCRUD.OnDataRetrievedListener() {
            @Override
            public void onSuccess(List<UserProfile> profiles) {
                if (profiles == null) {
                    String rating = "Employer has not received any ratings yet";
                    rating_text.setText(rating);
                } else if(employerEmail != null){
                    Optional<UserProfile> result = profiles.stream()
                            .filter(profile -> employerEmail.equals(profile.getUserEmail()) && "employer".equals(profile.getUserRole()))
                            .findFirst();
                    if (result.isPresent()) {
                        rating_text.setText(String.format("Employer rating: %.2f", result.get().getAverageRating()));
                    } else {
                        String rating = "Employer has not received any ratings yet";
                        rating_text.setText(rating);
                    }
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                Log.e("JobDetailActivity", "Error retrieving user profile: " + errorMessage);
            }
        });
    }

    private void addEmployerToPreferred(String employerEmail) {
        SharedPreferences sp = getSharedPreferences("UserInfo", MODE_PRIVATE);
        String employeeEmail = sp.getString("email", null);
        if (employeeEmail == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            return;
        }
        DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("users");
        usersRef.orderByChild("email").equalTo(employeeEmail)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for (DataSnapshot userSnap : snapshot.getChildren()) {
                            List<String> preferredEmployers = new ArrayList<>();
                            if (userSnap.hasChild("preferredEmployers")) {
                                for (DataSnapshot empSnap : userSnap.child("preferredEmployers").getChildren()) {
                                    String e = empSnap.getValue(String.class);
                                    if (e != null) {
                                        preferredEmployers.add(e);
                                    }
                                }
                            }
                            if (!preferredEmployers.contains(employerEmail)) {
                                preferredEmployers.add(employerEmail);
                                userSnap.getRef().child("preferredEmployers").setValue(preferredEmployers);
                                Toast.makeText(EmployerProfileActivity.this,
                                        "Employer added to preferred list", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(EmployerProfileActivity.this,
                                        "Already in preferred list", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(EmployerProfileActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
