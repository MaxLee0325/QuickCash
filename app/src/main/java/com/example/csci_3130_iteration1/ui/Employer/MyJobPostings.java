package com.example.csci_3130_iteration1.ui.Employer;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.models.JobPost;
import com.example.csci_3130_iteration1.firebase.JobPostsCRUD;
import com.example.csci_3130_iteration1.ui.RecyclerAdapters.JobPostAdapter;

import java.util.ArrayList;
import java.util.List;

public class MyJobPostings extends AppCompatActivity implements JobPostAdapter.ItemClickListener {

    private JobPostAdapter adapter;
    TextView title;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_my_job_postings);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        title = findViewById(R.id.title);
        retrieveJobPosts();
        Button backToDashboardButton = findViewById(R.id.backToEmployerDashboardButton);
        backToDashboardButton.setOnClickListener(view -> {
            Intent intent = new Intent(MyJobPostings.this, EmployerDashboard.class);
            startActivity(intent);
            finish();
        });
        Button addJobPostButton = findViewById(R.id.addJobPostButton);
        addJobPostButton.setOnClickListener(view -> {
            Intent intent = new Intent(MyJobPostings.this, JobPosting.class);
            startActivity(intent);
            finish();
        });
    }

    private void updateTitle(List<JobPost> jobPosts){
        String text = jobPosts.isEmpty()? "No Job Posts Yet" : "My Job Posts";
        title.setText(text);
    }

    private void retrieveJobPosts() {
        new JobPostsCRUD().getJobPosts(new JobPostsCRUD.OnDataRetrievedListener() {
            @Override
            public void onSuccess(List<JobPost> jobPosts) {
                updateTitle(jobPosts);
                setUpRecyclerView(jobPosts);
            }

            @Override
            public void onFailure(String errorMessage) {
                System.out.println("Error: " + errorMessage);
            }
        });

    }

    private void setUpRecyclerView(List<JobPost> jobPosts) {
        RecyclerView recyclerView = findViewById(R.id.myJobPostsRecyclerView);
        recyclerView.addItemDecoration(new DividerItemDecoration(this, LinearLayoutManager.VERTICAL));
        ArrayList<JobPost> filtered = filterJobPosts(jobPosts);
        adapter = new JobPostAdapter(this, filtered);
        adapter.setItemClickListener(this);
        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
    }

    private ArrayList<JobPost> filterJobPosts(List<JobPost> jobPosts) {
        SharedPreferences sharedPreferences = getSharedPreferences("UserInfo", MODE_PRIVATE);
        String email = sharedPreferences.getString("email", null);
        ArrayList<JobPost> filtered = new ArrayList<>();

        for (JobPost job : jobPosts) {
            try {
                if (job.getAuthorEmail() != null && job.getAuthorEmail().equals(email))
                    filtered.add(job);
            } catch (Exception e){
                Log.e("MyJobPostings", "Error filtering job posts", e);
            }
        }
        return filtered;
    }

    @Override
    public void onItemClick(View view, int position) {
        showItemDetails(adapter.getItem(position));
    }

    private void showItemDetails(JobPost item) {
        Intent intent = new Intent(MyJobPostings.this, JobPostDetails.class);
        intent.putExtra("jobPost", item);
        startActivity(intent);
        finish();
    }
}