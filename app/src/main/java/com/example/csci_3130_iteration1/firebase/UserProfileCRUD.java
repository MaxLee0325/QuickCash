package com.example.csci_3130_iteration1.firebase;

import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import com.example.csci_3130_iteration1.access.User;
import com.example.csci_3130_iteration1.models.JobOffer;
import com.example.csci_3130_iteration1.models.UserProfile;
import com.example.csci_3130_iteration1.ui.Employer.ReceivedApplications;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class UserProfileCRUD {

    private final DatabaseReference databaseReference;

    public UserProfileCRUD() {
        // Get database reference
        databaseReference = FirebaseDatabase.getInstance().getReference("UserProfiles");
    }
    public void createUserProfile(Context context, UserProfile profile) {
        // Store it in Firebase
        databaseReference.child(profile.getProfileId()).setValue(profile)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "Rating submitted successfully.", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Failed to create user profile!", Toast.LENGTH_SHORT).show();
                });
    }

    public void getUserProfile(final UserProfileCRUD.OnDataRetrievedListener listener) {
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<UserProfile> profileList = new ArrayList<>();
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    UserProfile profile = postSnapshot.getValue(UserProfile.class);
                    if (profile != null) {
                        profileList.add(profile);
                    }
                }
                listener.onSuccess(profileList);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                listener.onFailure(error.getMessage());
            }
        });
    }

    public interface OnDataRetrievedListener {
        void onSuccess(List<UserProfile> profiles);
        void onFailure(String errorMessage);
    }

    public void updateUserProfile(Context context, UserProfile profile, String id) {
        databaseReference.child(id).setValue(profile)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "Rating submitted successfully.", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Failed to submit the rating: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
