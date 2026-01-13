package com.example.csci_3130_iteration1.ui.Employer;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.firebase.JobApplicationsCRUD;
import com.example.csci_3130_iteration1.models.JobApplication;

public class ApplicationDetailsEmployerView extends AppCompatActivity {

    TextView jobTitle, jobType, etFirstName, etLastName, etEmail, etContactNumber, etAddress, etZipcode, eligibilityStatus, etWorkExperience, applicationStatus, etLinkedIn, etCoverLetter, etAdditionalDetails;
    JobApplicationsCRUD crud = new JobApplicationsCRUD();
    Button initiateContact;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_application_details_employer_view);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        initializeFields();
        initializeButtons();
        updateInitiateContactButton();
        initializeContactButton();
    }

    private void initializeContactButton() {
        initiateContact.setOnClickListener(v -> {
            showOptions();
        });
    }

    private void showOptions() {
        final String[] options = {"Email", "Phone", "Customize Offer"};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Choose an option");
        builder.setItems(options, (dialog, which) -> {
            switch (which) {
                case 0:
                    sendEmail();
                    break;
                case 1:
                    makePhoneCall();
                    break;
                case 2:
                    customizeOffer();
                    break;
            }
        });
        builder.show();
    }

    private void sendEmail(){
        String emailAddress = etEmail.getText().toString();
        Uri uri = Uri.parse("mailto:" + emailAddress); // Append email addresses to mailto:
        Intent sendIntent = new Intent(Intent.ACTION_SENDTO);
        sendIntent.setData(uri); // only email apps should handle this
        sendIntent.putExtra(Intent.EXTRA_SUBJECT, "");

        Intent shareIntent = Intent.createChooser(sendIntent, "Choose an email client");
        startActivity(shareIntent);
    }

    private void makePhoneCall(){
        String phone = etContactNumber.getText().toString();
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:" + phone));
        startActivity(intent);
    }

    private void customizeOffer(){
        Intent intent = new Intent(this, SendJobOfferActivity.class);
        intent.putExtra("jobApplication", (JobApplication) getIntent().getSerializableExtra("jobApplication"));
        startActivity(intent);
        finish();
    }

    private void updateInitiateContactButton() {
        initiateContact = findViewById(R.id.initiateContact);
        JobApplication application = (JobApplication) getIntent().getSerializableExtra("jobApplication");
        try {
            if (application.getStatus().equals("Shortlisted"))
                initiateContact.setVisibility(View.VISIBLE);
            else
                initiateContact.setVisibility(View.GONE);
        } catch (Exception e) {
            Log.e("ApplicationDetailsEmployerView", "Error updating initiate contact button", e);
        }
    }

    private void initializeFields(){
        JobApplication application = (JobApplication) getIntent().getSerializableExtra("jobApplication");
        jobTitle = findViewById(R.id.jobTitle);
        jobType = findViewById(R.id.jobType);
        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etEmail = findViewById(R.id.etEmail);
        etContactNumber = findViewById(R.id.etContactNumber);
        etAddress = findViewById(R.id.etAddress);
        etZipcode = findViewById(R.id.etZipcode);
        eligibilityStatus = findViewById(R.id.eligibilityStatus);
        etWorkExperience = findViewById(R.id.etWorkExperience);
        applicationStatus = findViewById(R.id.applicationStatus);
        etLinkedIn = findViewById(R.id.etLinkedIn);
        etCoverLetter = findViewById(R.id.etCoverLetter);
        etAdditionalDetails = findViewById(R.id.etAdditionalDetails);
        assert application != null;
        setUpValues(application);

    }

    private void setUpValues(JobApplication application){
        jobTitle.setText(application.getJobTitle());
        jobType.setText(application.getJobType());
        etFirstName.setText(application.getApplicantFirstName());
        etLastName.setText(application.getApplicantLastName());
        etEmail.setText(application.getInputEmail());
        etContactNumber.setText(application.getApplicantPhone());
        etAddress.setText(application.getApplicantAddress());
        etZipcode.setText(application.getApplicantZipCode());
        etWorkExperience.setText(String.valueOf(application.getYearsOfExperience()));
        applicationStatus.setText(application.getStatus());
        etLinkedIn.setText(application.getLinkedInUrl());
        etCoverLetter.setText(application.getCoverLetter());
        etAdditionalDetails.setText(application.getAdditionalDetails());
    }

    private void initializeButtons(){
        Button shortListButton = findViewById(R.id.shortListButton);
        Button rejectButton = findViewById(R.id.rejectButton);
        Button goBack = findViewById(R.id.goBack);

        shortListButton.setOnClickListener(v -> {
            JobApplication application = (JobApplication) getIntent().getSerializableExtra("jobApplication");
            assert application != null;
            application.setStatus("Shortlisted");
            crud.updateJobApplication(this, application, application.getApplicationId());
            finish();
            startActivity(getIntent());
        });

        rejectButton.setOnClickListener(v -> {
            JobApplication application = (JobApplication) getIntent().getSerializableExtra("jobApplication");
            assert application != null;
            application.setStatus("Rejected");
            crud.updateJobApplication(this, application, application.getApplicationId());
            finish();
            startActivity(getIntent());
        });

        goBack.setOnClickListener(v -> {
            Intent intent = new Intent(this, ReceivedApplications.class);
            startActivity(intent);
            finish();
        });
    }
}
