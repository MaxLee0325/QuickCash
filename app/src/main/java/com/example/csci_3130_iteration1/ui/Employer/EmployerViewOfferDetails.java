package com.example.csci_3130_iteration1.ui.Employer;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.firebase.FCMNotificationService;
import com.example.csci_3130_iteration1.firebase.JobOffersCRUD;
import com.example.csci_3130_iteration1.firebase.UserProfileCRUD;
import com.example.csci_3130_iteration1.models.JobOffer;
import com.example.csci_3130_iteration1.models.UserProfile;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class EmployerViewOfferDetails extends AppCompatActivity {

    String jobTitle, jobType, firstName, lastName, employeeEmail, offerStatus, workAddress, salary, startDate, endDate, termsAndConditions, ratingContent;
    JobOffer jobOffer;
    TextView jobTitleTextView, jobTypeTextView, firstNameTextView, lastNameTextView, employeeEmailTextView, offerStatusTextView, workAddressTextView, salaryTextView, startDateTextView, endDateTextView, termsAndConditionsTextView;
    TextView paymentIdTextView;

    TextView ratingContentTextView, ratingTitleTextView;
    UserProfileCRUD crud;
    Button markFinishButton;
    Button rateButton;
    Button payButton;

    final String[] options = {"1-poor work", "2-barely done", "3-needs improvement", "4-as expected", "5-satisfied"};


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_employer_view_offer_details);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        jobOffer = (JobOffer) getIntent().getSerializableExtra("jobOffer");
        markFinishButton = findViewById(R.id.mark_finish);
        rateButton = findViewById(R.id.rate_button);
        payButton = findViewById(R.id.initiatePayment);
        crud = new UserProfileCRUD();
        initializeBackButton();
        initializeValues();
        initializeTextViews();
        initializeConfirmHireButton();
        initializeRemoveButton();
        initializePaymentButton();
        initializeRateButton();
        initializeMarkFinishButton();
        initializeRatingViews();
    }

    private void initializeRatingViews() {
        ratingContentTextView = findViewById(R.id.rating_content);
        ratingTitleTextView = findViewById(R.id.rating_title);
        if(offerStatus.equals("Rated by employer") || offerStatus.equals("Rated by both employee and employer")){
            ratingContentTextView.setText(options[Integer.parseInt(jobOffer.getEmployersRating())-1]);
            ratingContentTextView.setVisibility(View.VISIBLE);
            ratingTitleTextView.setVisibility(View.VISIBLE);
        }
        else{
            ratingContentTextView.setVisibility(View.GONE);
            ratingTitleTextView.setVisibility(View.GONE);
        }
    }

    private void initializeMarkFinishButton() {
        try{
            if(offerStatus.equals("Hired")){
                markFinishButton.setVisibility(View.VISIBLE);
            }
            else {
                markFinishButton.setVisibility(View.GONE);
            }
        } catch (Exception e){
            Log.e("EmployerViewOfferDetails", "Error initializing mark finish button", e);
        }
        markFinishButton.setOnClickListener(view -> {
            offerStatus = "Finished";
            jobOffer.setStatus(offerStatus);
            new JobOffersCRUD().updateJobOffer(this, jobOffer, jobOffer.getJobOfferId());
            offerStatusTextView.setText(jobOffer.getStatus());
            markFinishButton.setVisibility(View.GONE);
            payButton.setVisibility(View.VISIBLE);
            Toast.makeText(this, "You can now make the payment!", Toast.LENGTH_SHORT).show();
            initializePaymentButton();
            FCMNotificationService service = new FCMNotificationService();
            service.sendNotification("Job complete!", "Your employer has marked the job as finished!", jobOffer.getEmployeeToken(), this);
        });
    }

    private void initializeRateButton() {
        rateButton.setOnClickListener(view -> {
            showOptions();
        });
        try{
            if(offerStatus.equalsIgnoreCase("Paid") || offerStatus.equals("Rated by employee")){
                rateButton.setVisibility(View.VISIBLE);
            }
            else {
                rateButton.setVisibility(View.GONE);
            }
        } catch (Exception e){
            Log.e("EmployerViewOfferDetails", "Error initializing rate button", e);
        }
    }

    private void showOptions(){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Choose Your Rating");
        builder.setItems(options, (dialog, which) -> {
            switch (which) {
                case 0:
                    submitRating(1);
                    break;
                case 1:
                    submitRating(2);
                    break;
                case 2:
                    submitRating(3);
                    break;
                case 3:
                    submitRating(4);
                    break;
                case 4:
                    submitRating(5);
                    break;
            }
        });
        builder.show();
    }

    private void createUserProfile(int rating){
        //String userEmail, String userRole, int totalRatings, int numberOfRatings, String id
        UUID uuid = UUID.randomUUID();
        UserProfile profile = new UserProfile(employeeEmail, "employee", 0, 0, uuid.toString());
        profile.setTotalRatings(rating);
        profile.setNumberOfRatings(1);
        profile.updateAverageRating();
        crud.createUserProfile(this, profile);
    }

    private void submitRating(int rating){
        crud.getUserProfile(new UserProfileCRUD.OnDataRetrievedListener(){
            @Override
            public void onSuccess(List<UserProfile> profiles) {
                //no profile exists
                if(profiles == null){
                    createUserProfile(rating);
                }
                else{
                    Optional<UserProfile> result = profiles.stream()
                            .filter(profile -> employeeEmail.equals(profile.getUserEmail()) && "employee".equals(profile.getUserRole()))
                            .findFirst();
                    if(result.isPresent()){
                        updateRating(result.get(), rating);
                    }
                    else{
                        createUserProfile(rating);
                    }
                }
                rateButton.setVisibility(View.GONE);
                String status = offerStatus.equals("Rated by employee") ? "Rated by both employee and employer" : "Rated by employer";
                offerStatusTextView.setText(status);
                offerStatus = status;
                jobOffer.setStatus(offerStatus);
                jobOffer.setEmployersRating(String.valueOf(rating));
                new JobOffersCRUD().updateJobOffer(EmployerViewOfferDetails.this, jobOffer, jobOffer.getJobOfferId());
                ratingContentTextView.setText(options[rating-1]);
                initializeRatingViews();
            }
            @Override
            public void onFailure(String errorMessage) {
                Log.e("EmployeeProfile", "Error retrieving user profile: " + errorMessage);
            }
        });

    }

    private void updateRating(UserProfile profile, int rating) {
        profile.addRating(rating);
        jobOffer.setEmployersRating(String.valueOf(rating));
        new JobOffersCRUD().updateJobOffer(this, jobOffer, jobOffer.getJobOfferId());
        crud.updateUserProfile(this, profile, profile.getProfileId());
    }


    private void initializeRemoveButton() {
        findViewById(R.id.removeOffer).setOnClickListener(view -> {
            new AlertDialog.Builder(this)
                    .setTitle("Delete Job Offer")
                    .setMessage("Are you sure you want to delete this job offer? This action cannot be undone.")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        // Proceed with deletion
                        new JobOffersCRUD().deleteJobOffer(this, jobOffer.getJobOfferId());
                        Intent intent = new Intent(EmployerViewOfferDetails.this, EmployerViewOffers.class);
                        startActivity(intent);
                        finish();
                    })
                    .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                    .show();        });
    }

    private void initializeConfirmHireButton() {
        Button confirmHireButton = findViewById(R.id.Confirm_hire);

        try{
            if(offerStatus.equals("Hired") || offerStatus.equals("Finished") || offerStatus.contains("Rated") || offerStatus.equalsIgnoreCase("Paid")){
                confirmHireButton.setVisibility(View.GONE);
            }
            else {
                confirmHireButton.setVisibility(View.VISIBLE);
            }
        } catch (Exception e){
            Log.e("EmployerViewOfferDetails", "Error initializing confirm hire button", e);
        }
        confirmHireButton.setOnClickListener(view -> {
            if(!offerStatus.equals("Accepted")) {
                Toast.makeText(this, "You can only confirm a hire if the offer is accepted!", Toast.LENGTH_SHORT).show();
            }
            else{
                jobOffer.setStatus("Hired");
                new JobOffersCRUD().updateJobOffer(this, jobOffer, jobOffer.getJobOfferId());
                offerStatusTextView.setText("Hired");
                confirmHireButton.setVisibility(View.GONE);
                markFinishButton.setVisibility(View.VISIBLE);
            }
        });
    }

    private void initializeBackButton() {
        findViewById(R.id.goBack).setOnClickListener(view -> {
            Intent intent = new Intent(EmployerViewOfferDetails.this, EmployerViewOffers.class);
            startActivity(intent);
            finish();
        });
    }
    private void initializePaymentButton() {
        // If the offer status is not "finished", hide the payment button.
        if (!offerStatus.equalsIgnoreCase("Finished")) {
            payButton.setVisibility(View.GONE);
        } else {
            payButton.setVisibility(View.VISIBLE);
            payButton.setOnClickListener(view -> {
                Intent intent = new Intent(EmployerViewOfferDetails.this, EmployerPaymentActivity.class);
                intent.putExtra("jobOffer", jobOffer);
                startActivity(intent);
                finish();
            });
        }
    }
    private void initializeValues() {
        jobTitle = jobOffer.getJobTitle();
        jobType = jobOffer.getJobType();
        firstName = jobOffer.getCandidate_firstName();
        lastName = jobOffer.getCandidate_lastName();
        employeeEmail = jobOffer.getCandidateEmail();
        offerStatus = jobOffer.getStatus();
        workAddress = jobOffer.getWorkAddress();
        salary = jobOffer.getSalary();
        startDate = jobOffer.getStartDate();
        endDate = jobOffer.getEndDate();
        termsAndConditions = jobOffer.getTerms();
    }

    private void initializeTextViews() {
        jobTitleTextView = findViewById(R.id.jobTitle);
        jobTypeTextView = findViewById(R.id.jobType);
        firstNameTextView = findViewById(R.id.etFirstName);
        lastNameTextView = findViewById(R.id.etLastName);
        employeeEmailTextView = findViewById(R.id.employee_email);
        offerStatusTextView = findViewById(R.id.offer_Status);
        workAddressTextView = findViewById(R.id.etAddress);
        salaryTextView = findViewById(R.id.salary);
        startDateTextView = findViewById(R.id.start_date);
        endDateTextView = findViewById(R.id.end_date);
        termsAndConditionsTextView = findViewById(R.id.other_terms);
        paymentIdTextView = findViewById(R.id.payment_id);
        jobTitleTextView.setText(jobTitle);
        jobTypeTextView.setText(jobType);
        firstNameTextView.setText(firstName);
        lastNameTextView.setText(lastName);
        employeeEmailTextView.setText(employeeEmail);
        offerStatusTextView.setText(offerStatus);
        workAddressTextView.setText(workAddress);
        salaryTextView.setText(salary);
        startDateTextView.setText(startDate);
        endDateTextView.setText(endDate);
        termsAndConditionsTextView.setText(termsAndConditions);


        if (offerStatus.equalsIgnoreCase("Paid") && jobOffer.getPaymentId() != null && !jobOffer.getPaymentId().isEmpty()) {
            paymentIdTextView.setText(jobOffer.getPaymentId());
        } else {
            paymentIdTextView.setText("None");
        }
    }

}