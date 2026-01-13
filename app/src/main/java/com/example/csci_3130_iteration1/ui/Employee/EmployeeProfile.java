package com.example.csci_3130_iteration1.ui.Employee;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.firebase.UserProfileCRUD;
import com.example.csci_3130_iteration1.models.UserProfile;

import java.util.List;
import java.util.Optional;

public class EmployeeProfile extends AppCompatActivity {

    private String rating;
    private TextView rating_text;
    private UserProfileCRUD crud;
    private String employeeEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_employee_profile);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        rating_text = findViewById(R.id.rating);
        crud = new UserProfileCRUD();
        SharedPreferences p = getSharedPreferences("UserInfo", MODE_PRIVATE);
        employeeEmail = p.getString("email", "");
        initializeBackButton();
        initializeRating();
    }

    private void initializeBackButton() {
        Button backButton;
        backButton = findViewById(R.id.goBack);
        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(EmployeeProfile.this, MainActivity.class);
            intent.putExtra("inApp", true);
            startActivity(intent);
            finish();
        });
    }

    private void initializeRating() {
        crud.getUserProfile(new UserProfileCRUD.OnDataRetrievedListener() {

            @Override
            public void onSuccess(List<UserProfile> profiles) {
                if(profiles == null){
                    rating = "You have not received any ratings yet";
                    rating_text.setText(rating);
                }
                else{
                    Optional<UserProfile> result = profiles.stream()
                            .filter(profile -> employeeEmail.equals(profile.getUserEmail()) && "employee".equals(profile.getUserRole()))
                            .findFirst();
                    if(result.isPresent()){
                        updateRating(result.get());
                    }
                    else{
                        rating = "You have not received any ratings yet";
                        rating_text.setText(rating);                    }
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                Log.e("EmployeeProfile", "Error retrieving user profile: " + errorMessage);
            }
        });
    }

    private void updateRating(UserProfile profile) {
        String content = String.format("Your rating is: %.2f", profile.getAverageRating());
        rating_text.setText(content);
    }
}