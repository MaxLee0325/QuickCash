package com.example.csci_3130_iteration1.ui.Employer;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.firebase.JobPostsCRUD;
import com.example.csci_3130_iteration1.models.JobPost;
import com.example.csci_3130_iteration1.validator.JobPostValidator;

import java.util.UUID;

public class JobPosting extends AppCompatActivity {

    private Spinner jobTypeSpinner;
    private final JobPostsCRUD jobPostsCRUD = new JobPostsCRUD();
    private String jobType, jobDescription, jobLocation, jobTitle, jobRelevantInfo, authorName, authorEmail, jobSalary, instructions;
    private SharedPreferences sharedPreferences;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sharedPreferences = getSharedPreferences("UserInfo", MODE_PRIVATE);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_job_posting);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        jobTypeSpinner = findViewById(R.id.jobTypeSpinner);
        loadRoleSpinner();
        initializeJobPostButton();
        initializeCancelButton();
    }

    private void initializeCancelButton() {
        Button cancel = findViewById(R.id.cancel);
        cancel.setOnClickListener(view -> {
            Intent intent = new Intent(JobPosting.this, EmployerDashboard.class);
            startActivity(intent);
            finish();
        });
    }

    public void loadRoleSpinner() {
        //job types include Part-time, Full-time, Contract, Seasonal, Co-op, and Freelance
        String[] roles = {"Select a job type", "Part-time", "Full-time", "Contract", "Seasonal", "Co-op", "Freelance"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, roles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        jobTypeSpinner.setAdapter(adapter);
    }

    private void initializeJobPostButton() {
        Button jobPostButton = findViewById(R.id.jobPostButton);
        jobPostButton.setOnClickListener(view -> {
            if(validateJobPostInput())
                addJobPost();
        });
    }

    private boolean validateJobPostInput() {
        TextView statusLabel = findViewById(R.id.jobPostStatusLabel);
        statusLabel.setText("");
        getValues();
        JobPostValidator validator = new JobPostValidator();
        String status = validator.validateJobPost(jobTitle, jobDescription, jobType, jobSalary, jobLocation);
        if(status.equals("")){
            return true;
        }
        else statusLabel.setText(status);
        return false;
    }

    private void getValues(){
        jobType = jobTypeSpinner.getSelectedItem().toString();
        EditText jobDescriptionText = findViewById(R.id.jobDescription);
        jobDescription = jobDescriptionText.getText().toString().trim();
        EditText jobLocationText = findViewById(R.id.jobLocation);
        jobLocation = jobLocationText.getText().toString().trim();
        EditText jobTitleText = findViewById(R.id.jobTitle);
        jobTitle = jobTitleText.getText().toString().trim();
        EditText jobRelevantInfoText = findViewById(R.id.jobOtherInfo);
        jobRelevantInfo = jobRelevantInfoText.getText().toString().trim();
        EditText jobSalaryText = findViewById(R.id.jobSalary);
        jobSalary = jobSalaryText.getText().toString().trim();
        EditText instructionsText = findViewById(R.id.jobInstructions);
        instructions = instructionsText.getText().toString().trim();
        authorName = sharedPreferences.getString("userName", null);
        authorEmail = sharedPreferences.getString("email", null);
    }

    private void addJobPost() {
        String id = UUID.randomUUID().toString();
        JobPost jobPost = new JobPost(jobTitle, jobDescription, jobType, jobSalary, jobLocation, jobRelevantInfo, authorName, authorEmail, id, instructions);
        jobPost.setTimeStamp(String.valueOf(System.currentTimeMillis()));
        jobPostsCRUD.addJobPost(JobPosting.this, jobPost);
    }
}