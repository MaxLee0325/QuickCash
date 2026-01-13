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
import com.example.csci_3130_iteration1.ui.Employee.EmployerProfileActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public class JobDetailActivity extends AppCompatActivity {
    private TextView tvTitle, tvLocation, tvJobType, tvSalary, tvAppInstructions;
    private Button applyButton;
    private String jobId;

    private Button markPreferredButton;
    JobPost job;

    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_job_detail);

        tvTitle = findViewById(R.id.detailJobTitle);
        tvLocation = findViewById(R.id.detailJobLocation);
        tvJobType = findViewById(R.id.detailJobType);
        tvSalary = findViewById(R.id.detailJobSalary);
        tvAppInstructions = findViewById(R.id.detailJobApplication);
        applyButton = findViewById(R.id.applyButton);

        job = (JobPost)getIntent().getSerializableExtra("job");
        String authorName = getIntent().getStringExtra("authorName");
        String authorEmail = getIntent().getStringExtra("authorEmail");

        if (job == null) {
            Toast.makeText(this, "Job not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        loadJobDetails(job);

        applyButton.setOnClickListener(view -> {
            Intent intent = new Intent(JobDetailActivity.this, JobApplicationSubmission.class);
            intent.putExtra("job", job);
            startActivity(intent);
        });

        markPreferredButton = findViewById(R.id.btnMarkPreferred);

        markPreferredButton.setOnClickListener(view -> {
            Toast.makeText(JobDetailActivity.this, "Marked as preferred (mocked)", Toast.LENGTH_SHORT).show();
        });
        markPreferredButton.setOnClickListener(view -> {
            SharedPreferences sharedPreferences = getSharedPreferences("UserInfo", MODE_PRIVATE);
            String userEmail = sharedPreferences.getString("email", null);
            String preferredTitle = job.getJobTitle();

            DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users");
            userRef.orderByChild("email").equalTo(userEmail)
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                                List<String> preferredTitles = new ArrayList<>();
                                if (userSnapshot.hasChild("preferredJobTitles")) {
                                    preferredTitles = (List<String>) userSnapshot.child("preferredJobTitles").getValue();
                                }
                                if (!preferredTitles.contains(preferredTitle)) {
                                    preferredTitles.add(preferredTitle);
                                    userSnapshot.getRef().child("preferredJobTitles").setValue(preferredTitles);
                                    Toast.makeText(JobDetailActivity.this, "Marked as preferred", Toast.LENGTH_SHORT).show();
                                }
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            Toast.makeText(JobDetailActivity.this, "Error saving preference", Toast.LENGTH_SHORT).show();
                        }
                    });
        });
        initBackButton();

        Button viewEmployerProfileButton = findViewById(R.id.btnViewEmployerProfile);
        viewEmployerProfileButton.setOnClickListener(v -> {
            Intent intent = new Intent(JobDetailActivity.this, EmployerProfileActivity.class);
            intent.putExtra("employerName", authorName);
            intent.putExtra("employerEmail", authorEmail);
            intent.putExtra("job", job);
            startActivity(intent);
        });
    }

    private void initBackButton(){
        Button backButton = findViewById(R.id.back_to_job_search);
        backButton.setOnClickListener(view -> {
            Intent intent = new Intent(JobDetailActivity.this, JobSearchActivity.class);
            startActivity(intent);
            finish();
        });
    }
    private void loadJobDetails(JobPost job) {
        if (job != null) {
            tvTitle.setText(job.getJobTitle());
            tvLocation.setText(job.getJobLocation());
            tvJobType.setText(job.getJobType());
            tvSalary.setText("Salary: " + job.getSalary());
            tvAppInstructions.setText(job.getInstructions());
        } else {
            Toast.makeText(JobDetailActivity.this, "Job details not found", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}

