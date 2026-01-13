package com.example.csci_3130_iteration1.ui.Employee;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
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

public class JobOfferDetails extends AppCompatActivity {

    String jobTitle, jobType, firstName, lastName, employerEmail, offerStatus, workAddress, salary, startDate, endDate, termsAndConditions;
    String employerToken, employeeToken;
    JobOffer offer;
    UserProfileCRUD crud;
    Button rateButton;
    TextView ratingContentTextView, ratingTitleTextView, offerStatusTextView ;
    final String[] options = {"1-bad employer", "2-not satisfied", "3-needs improvement", "4-as expected", "5-satisfied"};



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_job_offer_details);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        rateButton = findViewById(R.id.rate_employer);
        crud = new UserProfileCRUD();
        offer = (JobOffer) getIntent().getSerializableExtra("jobOffer");
        getValues();
        setViews();
        setUpAcceptButton();
        setUpRejectButton();
        setUpBackButton();
        setUpRateButton();
        initializeRatingViews();
    }

    private void initializeRatingViews() {
        ratingContentTextView = findViewById(R.id.employee_rating);
        ratingTitleTextView = findViewById(R.id.employee_rating_title);
        if(offerStatus.equals("Rated by employee") || offerStatus.equals("Rated by both employee and employer")){
            ratingContentTextView.setText(options[Integer.parseInt(offer.getEmployersRating())-1]);
            ratingContentTextView.setVisibility(View.VISIBLE);
            ratingTitleTextView.setVisibility(View.VISIBLE);
        }
        else{
            ratingContentTextView.setVisibility(View.GONE);
            ratingTitleTextView.setVisibility(View.GONE);
        }
    }

    private void setUpRateButton() {
        try{
            if(offerStatus.equalsIgnoreCase("Paid") || offerStatus.equalsIgnoreCase("Rated by employer")){
                rateButton.setVisibility(View.VISIBLE);
            }
            else {
                rateButton.setVisibility(View.GONE);
            }
        } catch (Exception e){
            Log.e("EmployeeViewOfferDetails", "Error initializing rate button", e);
        }
        rateButton.setOnClickListener(view -> {
            showOptions();
        });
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
        UserProfile profile = new UserProfile(employerEmail, "employer", 0, 0, uuid.toString());
        profile.setTotalRatings(rating);
        profile.setNumberOfRatings(1);
        profile.updateAverageRating();
        crud.createUserProfile(this, profile);
    }

    private void updateRating(UserProfile profile, int rating) {
        profile.addRating(rating);
        offer.setEmployeesRating(String.valueOf(rating));
        new JobOffersCRUD().updateJobOffer(this, offer, offer.getJobOfferId());
        crud.updateUserProfile(this, profile, profile.getProfileId());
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
                            .filter(profile -> employerEmail.equals(profile.getUserEmail()) && "employer".equals(profile.getUserRole()))
                            .findFirst();
                    if(result.isPresent()){
                        updateRating(result.get(), rating);
                    }
                    else{
                        createUserProfile(rating);
                    }
                }
                rateButton.setVisibility(View.GONE);
                String status = offerStatus.equals("Rated by employer") ? "Rated by both employee and employer" : "Rated by employee";
                offerStatusTextView.setText(status);
                offerStatus = status;
                offer.setStatus(offerStatus);
                offer.setEmployersRating(String.valueOf(rating));
                new JobOffersCRUD().updateJobOffer(JobOfferDetails.this, offer, offer.getJobOfferId());
                ratingContentTextView.setText(options[rating-1]);
                initializeRatingViews();
            }
            @Override
            public void onFailure(String errorMessage) {
                Log.e("EmployerProfile", "Error retrieving user profile: " + errorMessage);
            }
        });

    }
    private void setUpBackButton() {
        Button backButton = findViewById(R.id.goBack);
        backButton.setOnClickListener(view -> {
            Intent intent = new Intent(this, EmployeeViewOffers.class);
            startActivity(intent);
            finish();
        });
    }

    private void setUpRejectButton() {
        Button rejectButton = findViewById(R.id.rejectOffer);
        rejectButton.setOnClickListener(view -> {
            rejectOffer();
        });
    }

    private void rejectOffer() {
        if(!offer.getStatus().equalsIgnoreCase("pending")){
            Toast.makeText(this, "Offer has already been confirmed", Toast.LENGTH_SHORT).show();
        }
        else {
            offer.setStatus("rejected");
            JobOffersCRUD crud = new JobOffersCRUD();
            crud.updateJobOffer(this, offer, offer.getJobOfferId());
            getValues();
            setViews();
        }
    }

    private void setUpAcceptButton(){
        Button acceptButton = findViewById(R.id.acceptOffer);
        acceptButton.setOnClickListener(view -> {
            acceptOffer();
        });
    }

    private void acceptOffer() {
        if(!offer.getStatus().equals("pending")){
            Toast.makeText(this, "Offer has already been confirmed", Toast.LENGTH_SHORT).show();
        }
        else {
            offer.setStatus("Accepted");
            offer.setEmployeeToken(employeeToken);
            JobOffersCRUD crud = new JobOffersCRUD();
            crud.updateJobOffer(this, offer, offer.getJobOfferId());
            getValues();
            setViews();
            FCMNotificationService service = new FCMNotificationService();
            service.sendNotification("Offer Accepted!", "Congratulations! Your offer has been accepted, please confirm hiring!", offer.getEmployerToken(), this);
        }
    }

    private void getValues(){
        jobTitle = offer.getJobTitle();
        jobType = offer.getJobType();
        firstName = offer.getCandidate_firstName();
        lastName = offer.getCandidate_lastName();
        employerEmail = offer.getEmployerEmail();
        offerStatus = offer.getStatus();
        workAddress = offer.getWorkAddress();
        salary = offer.getSalary();
        startDate = offer.getStartDate();
        endDate = offer.getEndDate();
        termsAndConditions = offer.getTerms();
        employerToken = offer.getEmployerToken();
        SharedPreferences p = getSharedPreferences("UserInfo", MODE_PRIVATE);
        employeeToken = p.getString("fcmToken", null);
    }

    private void setViews(){
        TextView jobTitleTextView = findViewById(R.id.jobTitle);
        jobTitleTextView.setText(jobTitle);
        TextView jobTypeTextView = findViewById(R.id.jobType);
        jobTypeTextView.setText(jobType);
        TextView firstNameTextView = findViewById(R.id.etFirstName);
        firstNameTextView.setText(firstName);
        TextView lastNameTextView = findViewById(R.id.etLastName);
        lastNameTextView.setText(lastName);
        TextView employerEmailTextView = findViewById(R.id.employer_email);
        employerEmailTextView.setText(employerEmail);
        offerStatusTextView = findViewById(R.id.offer_Status);
        offerStatusTextView.setText(offerStatus);
        TextView workAddressTextView = findViewById(R.id.etAddress);
        workAddressTextView.setText(workAddress);
        TextView salaryTextView = findViewById(R.id.salary);
        salaryTextView.setText(salary);
        TextView startDateTextView = findViewById(R.id.start_date);
        startDateTextView.setText(startDate);
        TextView endDateTextView = findViewById(R.id.end_date);
        endDateTextView.setText(endDate);
        TextView termsAndConditionsTextView = findViewById(R.id.other_terms);
        termsAndConditionsTextView.setText(termsAndConditions);
        TextView paymentIdTextView = findViewById(R.id.payment_id);

        if (offerStatus.equalsIgnoreCase("Paid") && offer.getPaymentId() != null && !offer.getPaymentId().isEmpty()) {
            paymentIdTextView.setText(offer.getPaymentId());
        } else {
            paymentIdTextView.setText("None");
        }
    }
}