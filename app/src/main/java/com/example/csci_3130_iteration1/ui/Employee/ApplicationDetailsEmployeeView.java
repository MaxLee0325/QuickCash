package com.example.csci_3130_iteration1.ui.Employee;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.firebase.JobApplicationsCRUD;
import com.example.csci_3130_iteration1.firebase.JobOffersCRUD;
import com.example.csci_3130_iteration1.models.JobApplication;
import com.example.csci_3130_iteration1.models.JobOffer;
import com.example.csci_3130_iteration1.ui.Employer.EmployerViewOfferDetails;
import com.example.csci_3130_iteration1.ui.Employer.EmployerViewOffers;

import java.util.List;

public class ApplicationDetailsEmployeeView extends AppCompatActivity {

    TextView jobTitle, jobType, etFirstName, etLastName, etEmail, etEmployerName, etAddress, etZipcode, etWorkExperience, applicationStatus, etLinkedIn, etCoverLetter, etAdditionalDetails, offerStatus;
    String jobTitleValue, jobTypeValue, etFirstNameValue, etLastNameValue, etEmailValue, employerNameValue, etAddressValue, etZipcodeValue, etWorkExperienceValue, applicationStatusValue, etLinkedInValue, etCoverLetterValue, etAdditionalDetailsValue, offerStatusValue;
    JobApplication application;
    JobOffer jobOffer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_application_details_employee_view);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        checkOfferStatus();
        initializeFields();
        initializeValues();
        initializeBackButton();
        initializeCheckOfferButton();
        initializeRemoveButton();
    }

    private void initializeRemoveButton() {
        findViewById(R.id.removeApplication).setOnClickListener(view -> {
            new AlertDialog.Builder(this)
                    .setTitle("Delete Job Application")
                    .setMessage("Are you sure you want to delete this job application? This action cannot be undone.")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        // Proceed with deletion
                        new JobApplicationsCRUD().deleteJobApplication(this, application.getApplicationId());
                        Intent intent = new Intent(this, MyApplicationsEmployee.class);
                        startActivity(intent);
                        finish();
                    })
                    .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                    .show();        });
    }

    private void initializeCheckOfferButton() {
        findViewById(R.id.check_offer).setOnClickListener(view -> {
            if(jobOffer == null){
                Toast.makeText(this, "There is no offer to this application yet, please wait.", Toast.LENGTH_SHORT).show();
            }
            else {
                Intent intent = new Intent(this, JobOfferDetails.class);
                intent.putExtra("jobOffer", jobOffer);
                startActivity(intent);
                finish();
            }
        });
    }

    private void initializeBackButton() {
        findViewById(R.id.goBack).setOnClickListener(view -> {
            Intent intent = new Intent(this, MyApplicationsEmployee.class);
            startActivity(intent);
            finish();
        });
    }

    private void initializeFields(){
        jobTitle = findViewById(R.id.jobTitle);
        jobType = findViewById(R.id.jobType);
        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etEmail = findViewById(R.id.etEmail);
        etEmployerName = findViewById(R.id.etName);
        etAddress = findViewById(R.id.etAddress);
        etZipcode = findViewById(R.id.etZipcode);
        etWorkExperience = findViewById(R.id.etWorkExperience);
        applicationStatus = findViewById(R.id.applicationStatus);
        etLinkedIn = findViewById(R.id.etLinkedIn);
        etCoverLetter = findViewById(R.id.etCoverLetter);
        etAdditionalDetails = findViewById(R.id.etAdditionalDetails);
        offerStatus = findViewById(R.id.offer_status);
    }

    private void initializeValues(){
        application = (JobApplication) getIntent().getSerializableExtra("jobApplication");
        jobTitleValue = application.getJobTitle();
        jobTitle.setText(jobTitleValue);
        jobTypeValue = application.getJobType();
        jobType.setText(jobTypeValue);
        etFirstNameValue = application.getApplicantFirstName();
        etFirstName.setText(etFirstNameValue);
        etLastNameValue = application.getApplicantLastName();
        etLastName.setText(etLastNameValue);
        etEmailValue = application.getEmployerEmail();
        etEmail.setText(etEmailValue);
        employerNameValue = application.getEmployerName();
        etEmployerName.setText(employerNameValue);
        etAddressValue = application.getApplicantAddress();
        etAddress.setText(etAddressValue);
        etZipcodeValue = application.getApplicantZipCode();
        etZipcode.setText(etZipcodeValue);
        etWorkExperienceValue = String.valueOf(application.getYearsOfExperience());
        etWorkExperience.setText(etWorkExperienceValue);
        applicationStatusValue = application.getStatus();
        applicationStatus.setText(applicationStatusValue);
        etLinkedInValue = application.getLinkedInUrl();
        etLinkedIn.setText(etLinkedInValue);
        etCoverLetterValue = application.getCoverLetter();
        etCoverLetter.setText(etCoverLetterValue);
        etAdditionalDetailsValue = application.getAdditionalDetails();
        etAdditionalDetails.setText(etAdditionalDetailsValue);
    }

    private void checkOfferStatus(){
        new JobOffersCRUD().getJobOffers(new JobOffersCRUD.OnDataRetrievedListener() {
            @Override
            public void onSuccess(List<JobOffer> jobOffers) {
                if(checkJobOffer(jobOffers))
                    offerStatus.setText("Offer Received");
                else
                    offerStatus.setText("No Offer Yet");
            }

            private boolean checkJobOffer(List<JobOffer> jobOffers) {
                for(JobOffer offer : jobOffers){
                    try {
                        if(offer.getApplicationId().equals(application.getApplicationId())){
                            jobOffer = offer;
                            return true;
                        }
                    } catch (Exception e){
                        Log.e("EmployeeViewOffers", "Error retrieving job offers", e);
                    }

                }
                return false;
            }

            @Override
            public void onFailure(String errorMessage) {
                Log.e("EmployeeViewOffers", "Error retrieving job offers", new Exception(errorMessage));
            }
        });
    }

}