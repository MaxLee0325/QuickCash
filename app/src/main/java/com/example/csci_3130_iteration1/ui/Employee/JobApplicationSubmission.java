package com.example.csci_3130_iteration1.ui.Employee;

import android.annotation.SuppressLint;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.firebase.JobApplicationsCRUD;
import com.example.csci_3130_iteration1.models.JobApplication;
import com.example.csci_3130_iteration1.models.JobPost;

import java.util.UUID;

public class JobApplicationSubmission extends AppCompatActivity {
    private EditText etFirstName, etLastName, etEmail, etContactNumber, etAddress, etZipcode, etWorkExperience, etLinkedIn, etCoverLetter, etAdditionalDetails;
    @SuppressLint("UseSwitchCompatOrMaterialCode")
    private Switch switchEligibility;
    private JobPost jobPost;
    private String firstName, lastName, inputEmail, contactNumber, address, zipcode, workExperience, linkedIn, coverLetter, additionalDetails;
    private boolean isEligible;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_job_application_submission);

        getJobPost();
        initializeFields();
        initializeButtons();
    }

    private void getJobPost() {
        jobPost = (JobPost) getIntent().getSerializableExtra("job");
    }

    private void initializeFields() {
        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etEmail = findViewById(R.id.etEmail);
        etContactNumber = findViewById(R.id.etContactNumber);
        etAddress = findViewById(R.id.etAddress);
        etZipcode = findViewById(R.id.etZipcode);
        switchEligibility = findViewById(R.id.switchEligibility);
        etWorkExperience = findViewById(R.id.etWorkExperience);
        etLinkedIn = findViewById(R.id.etLinkedIn);
        etCoverLetter = findViewById(R.id.etCoverLetter);
        etAdditionalDetails = findViewById(R.id.etAdditionalDetails);
    }

    private void initializeButtons(){
        Button btnSubmit = findViewById(R.id.btnSubmit);
        btnSubmit.setOnClickListener(v -> submitApplication());
    }

    private void submitApplication(){
        getValuesFromFields();
        if(validateFields()){
            addApplicationToDatabase();
        }
    }

    private void addApplicationToDatabase(){
        SharedPreferences p = getSharedPreferences("UserInfo", MODE_PRIVATE);
        String userEmail = p.getString("email", "");

        JobApplicationsCRUD crud = new JobApplicationsCRUD();
        //Generate a unique ID for the job application
        String applicationId = UUID.randomUUID().toString();

        JobApplication jobApplication = new JobApplication(
                jobPost.getJobId(), firstName, inputEmail, coverLetter, "Pending", applicationId,
                jobPost.getJobTitle(), jobPost.getJobType(), jobPost.getAuthorEmail(),
                contactNumber, address, zipcode, isEligible,
                Float.parseFloat(workExperience), linkedIn, additionalDetails, lastName, userEmail,
                p.getString("fcmToken", ""), "", jobPost.getAuthorName()
        );

        crud.addJobApplication(this, jobApplication, applicationId);
    }

    private void getValuesFromFields(){
        firstName = etFirstName.getText().toString().trim();
        lastName = etLastName.getText().toString().trim();
        inputEmail = etEmail.getText().toString().trim();
        contactNumber = etContactNumber.getText().toString().trim();
        address = etAddress.getText().toString().trim();
        zipcode = etZipcode.getText().toString().trim();
        workExperience = etWorkExperience.getText().toString().trim();
        linkedIn = etLinkedIn.getText().toString().trim();
        coverLetter = etCoverLetter.getText().toString().trim();
        additionalDetails = etAdditionalDetails.getText().toString().trim();
        isEligible = switchEligibility.isChecked();
    }

    public boolean validateFields() {
        if (TextUtils.isEmpty(firstName)) {
            etFirstName.setError("First Name is required!");
            return false;
        }

        if (TextUtils.isEmpty(lastName)) {
            etLastName.setError("Last Name is required!");
            return false;
        }

        if (TextUtils.isEmpty(inputEmail) || !android.util.Patterns.EMAIL_ADDRESS.matcher(inputEmail).matches()) {
            etEmail.setError("Enter a valid Email!");
            return false;
        }

        if (TextUtils.isEmpty(contactNumber) || contactNumber.length() != 10) {
            etContactNumber.setError("Enter a valid 10-digit Contact Number!");
            return false;
        }

        if (TextUtils.isEmpty(address)) {
            etAddress.setError("Address is required!");
            return false;
        }

        if (!zipcode.matches("^[A-Za-z]\\d[A-Za-z] \\d[A-Za-z]\\d$")) {
            etZipcode.setError("Enter a valid Canadian Postal Code (e.g., A1A 1A1)!");
            return false;
        }


        if (TextUtils.isEmpty(workExperience)) {
            etWorkExperience.setError("Enter your years of Work Experience!");
            return false;
        }

        if (!isEligible) {
            Toast.makeText(this, "You must be legally eligible to work!", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }
    public boolean validateFieldsPublic() {
        return validateFields();
    }
    public void setFirstNameField(EditText etFirstName) { this.etFirstName = etFirstName; }
    public void setLastNameField(EditText etLastName) { this.etLastName = etLastName; }
    public void setEmailField(EditText etEmail) { this.etEmail = etEmail; }
    public void setContactNumberField(EditText etContactNumber) { this.etContactNumber = etContactNumber; }
    public void setAddressField(EditText etAddress) { this.etAddress = etAddress; }
    public void setZipcodeField(EditText etZipcode) { this.etZipcode = etZipcode; }
    public void setWorkExperienceField(EditText etWorkExperience) { this.etWorkExperience = etWorkExperience; }
    public void setSwitchEligibility(Switch switchEligibility) { this.switchEligibility = switchEligibility; }

}