package com.example.csci_3130_iteration1.firebase;

import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import com.example.csci_3130_iteration1.models.JobApplication;
//import com.example.csci_3130_iteration1.ui.Employer.ReceivedApplications;
import com.example.csci_3130_iteration1.ui.Employee.JobSearchActivity;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class JobApplicationsCRUD {
    private final DatabaseReference databaseReference;

    public JobApplicationsCRUD() {
        // Get database reference
        databaseReference = FirebaseDatabase.getInstance().getReference("JobApplications");
    }
    public void addJobApplication(Context context, JobApplication jobApplication, String applicationId) {

        // Create job application object
        // Store it in Firebase
        databaseReference.child(applicationId).setValue(jobApplication)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "Job application added successfully.", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(context, JobSearchActivity.class);
                    context.startActivity(intent);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Failed to post the job application!", Toast.LENGTH_SHORT).show();
                });
    }

    public void getJobApplications(final JobApplicationsCRUD.OnDataRetrievedListener listener) {
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<JobApplication> applicationList = new ArrayList<>();
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    JobApplication application = postSnapshot.getValue(JobApplication.class);
                    if (application != null) {
                        applicationList.add(application);
                    }
                }
                listener.onSuccess(applicationList);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                listener.onFailure(error.getMessage());
            }
        });
    }

    public interface OnDataRetrievedListener {
        void onSuccess(List<JobApplication> jobApplications);
        void onFailure(String errorMessage);
    }

    public void deleteJobApplication(Context context, String id) {
        databaseReference.child(id).removeValue()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "Job application deleted successfully.", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Failed to delete the job application!", Toast.LENGTH_SHORT).show();
                });

    }

    public void updateJobApplication(Context context, JobApplication jobApplication, String id) {
        databaseReference.child(id).setValue(jobApplication)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "Job application updated successfully", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Failed to update application: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
