package com.example.csci_3130_iteration1.firebase;

import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import com.example.csci_3130_iteration1.models.JobOffer;
import com.example.csci_3130_iteration1.ui.Employer.ReceivedApplications;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class JobOffersCRUD {

    private final DatabaseReference databaseReference;

    public JobOffersCRUD() {
        // Get database reference
        databaseReference = FirebaseDatabase.getInstance().getReference("JobOffers");
    }
    public void addJobOffer(Context context, JobOffer jobOffer) {
        //String applicationId = UUID.randomUUID().toString();
        // Store it in Firebase
        databaseReference.child(jobOffer.getJobOfferId()).setValue(jobOffer)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "Job offer sent successfully.", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(context, ReceivedApplications.class);
                    context.startActivity(intent);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Failed to send the job offer!", Toast.LENGTH_SHORT).show();
                });
    }

    public void getJobOffers(final JobOffersCRUD.OnDataRetrievedListener listener) {
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<JobOffer> offerList = new ArrayList<>();
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    JobOffer offer = postSnapshot.getValue(JobOffer.class);
                    if (offer != null) {
                        offerList.add(offer);
                    }
                }
                listener.onSuccess(offerList);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                listener.onFailure(error.getMessage());
            }
        });
    }

    public interface OnDataRetrievedListener {
        void onSuccess(List<JobOffer> jobOffers);
        void onFailure(String errorMessage);
    }

    public void deleteJobOffer(Context context, String id) {
        databaseReference.child(id).removeValue()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "Job offer deleted successfully.", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Failed to delete the job offer!", Toast.LENGTH_SHORT).show();
                });

    }

    public void updateJobOffer(Context context, JobOffer offer, String id) {
        databaseReference.child(id).setValue(offer)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "Job offer updated successfully", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Failed to update job offer: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

}
