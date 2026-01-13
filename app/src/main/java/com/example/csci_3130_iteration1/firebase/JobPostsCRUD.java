package com.example.csci_3130_iteration1.firebase;

import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import com.example.csci_3130_iteration1.models.JobPost;
import com.example.csci_3130_iteration1.ui.Employer.MyJobPostings;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class JobPostsCRUD {

    private final DatabaseReference databaseReference;

    public JobPostsCRUD() {
        // Get database reference
        databaseReference = FirebaseDatabase.getInstance().getReference("JobPosts");
    }
    public void addJobPost(Context context, JobPost jobPost) {
        String id = jobPost.getJobId();
        // Store it in Firebase
        databaseReference.child(id).setValue(jobPost)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "Job post added successfully.", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(context, MyJobPostings.class);
                    context.startActivity(intent);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Failed to post the job!", Toast.LENGTH_SHORT).show();
                });
    }

    public void getJobPosts(final OnDataRetrievedListener listener) {
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<JobPost> jobList = new ArrayList<>();
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    JobPost job = postSnapshot.getValue(JobPost.class);
                    if (job != null) {
                        jobList.add(job);
                    }
                }
                listener.onSuccess(jobList);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                listener.onFailure(error.getMessage());
            }
        });
    }

    public interface OnDataRetrievedListener {
        void onSuccess(List<JobPost> jobPosts);
        void onFailure(String errorMessage);
    }

    public void deleteJobPost(Context context, String id) {
        databaseReference.child(id).removeValue()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "Job post deleted successfully.", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Failed to delete the job!", Toast.LENGTH_SHORT).show();
                });

    }

    public void updateJobPost(Context context, JobPost jobPost, String id) {
        databaseReference.child(id).setValue(jobPost)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "Job updated successfully", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Failed to update job: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}

