package com.example.csci_3130_iteration1.ui.Employer;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.firebase.FCMNotificationService;
import com.example.csci_3130_iteration1.firebase.JobOffersCRUD;
import com.example.csci_3130_iteration1.models.JobApplication;
import com.example.csci_3130_iteration1.models.JobOffer;

import java.util.UUID;

public class SendJobOfferActivity extends AppCompatActivity {

    private TextView candidateEmail, firstName, lastName, jobTitle, jobType, offerStatus;
    private EditText editTextSalary;
    private EditText editTextStartDate;
    private EditText editTextEndDate;
    private EditText editTextTerms;
    private EditText editTextAddress;
    private String workAddress;
    private Button sendOfferButton;
    private String salary, startDate, endDate, terms;
    JobApplication jobApplication = new JobApplication();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_send_job_offer);

        initializeViews();
        initializeValues();
        initializeButtons();
    }

    private void initializeViews() {
        candidateEmail = findViewById(R.id.employer_email);
        firstName = findViewById(R.id.etFirstName);
        lastName = findViewById(R.id.etLastName);
        jobTitle = findViewById(R.id.jobTitle);
        jobType = findViewById(R.id.jobType);
        offerStatus = findViewById(R.id.offer_Status);

        editTextSalary = findViewById(R.id.salary);
        editTextStartDate = findViewById(R.id.start_date);
        editTextEndDate = findViewById(R.id.end_date);
        editTextTerms = findViewById(R.id.other_terms);
        editTextAddress = findViewById(R.id.etAddress);
    }

    private void initializeValues() {
        Intent intent = getIntent();
        if (intent != null) {
            jobApplication = (JobApplication) intent.getSerializableExtra("jobApplication");
        }

        candidateEmail.setText(jobApplication.getInputEmail());
        firstName.setText(jobApplication.getApplicantFirstName());
        lastName.setText(jobApplication.getApplicantLastName());
        jobTitle.setText(jobApplication.getJobTitle());
        jobType.setText(jobApplication.getJobType());
        offerStatus.setText("Pending");
    }

    private void initializeButtons(){
        sendOfferButton = findViewById(R.id.sendOffer);
        sendOfferButton.setOnClickListener(v -> {
            getValues();
            if(validateValues()){
                JobOffersCRUD crud = new JobOffersCRUD();
                //String employerEmail, String candidateEmail, String salary,
                //String startDate, String terms, String endDate, String jobType,
                // String jobTitle, String candidate_firstName,
                // String candidate_lastName, String workAddress
                String offerId = UUID.randomUUID().toString();
                SharedPreferences p = getSharedPreferences("UserInfo", MODE_PRIVATE);
                String employerToken = p.getString("fcmToken", null);
                JobOffer jobOffer = new JobOffer(offerId, jobApplication.getEmployerEmail(), jobApplication.getUserEmail(), salary, startDate, terms, endDate, jobApplication.getJobType(), jobApplication.getJobTitle(), jobApplication.getApplicantFirstName(), jobApplication.getApplicantLastName(), workAddress, employerToken, "", jobApplication.getApplicationId());
                crud.addJobOffer(this, jobOffer);
                sendNotification();
            }
        });
        Button backButton = findViewById(R.id.goBack);
        backButton.setOnClickListener(v -> goBack());
    }

    private void sendNotification(){
        FCMNotificationService fcm = new FCMNotificationService();
        String title = "New Job Offer";
        String message = "Congratulations! You have a new job offer!";
        fcm.sendNotification(title, message, jobApplication.getEmployeeToken(), this);
    }
    private void goBack(){
        Intent intent = new Intent(this, ApplicationDetailsEmployerView.class);
        intent.putExtra("jobApplication", jobApplication);
        startActivity(intent);
        finish();
    }

    private void getValues(){
        salary = editTextSalary.getText().toString();
        startDate = editTextStartDate.getText().toString();
        endDate = editTextEndDate.getText().toString();
        terms = editTextTerms.getText().toString();
        workAddress = editTextAddress.getText().toString();
    }

    private boolean validateValues(){
        if(TextUtils.isEmpty(salary)){
            Toast.makeText(this, "Please enter a salary", Toast.LENGTH_SHORT).show();
            return false;
        }
        if(TextUtils.isEmpty(startDate)){
            Toast.makeText(this, "Please enter a start date", Toast.LENGTH_SHORT).show();
            return false;
        }
        if(TextUtils.isEmpty(endDate)){
            Toast.makeText(this, "Please enter an end date", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }
}
