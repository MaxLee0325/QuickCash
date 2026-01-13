package com.example.csci_3130_iteration1.ui.Employee;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.ui.RecyclerAdapters.JobAdapter;
import com.example.csci_3130_iteration1.models.JobPost;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;
public class JobSearchActivity extends AppCompatActivity{
    private JobAdapter jobAdapter;
    private List<JobPost> jobList;
    private EditText etLocation, etMinSalary;
    private Spinner spinnerJobType;
    private Button btnSearch;
    private RecyclerView recyclerView;
    private Button btnViewOnMap;
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_job_search);

        etLocation = findViewById(R.id.etLocation);
        etMinSalary = findViewById(R.id.etMinSalary);
        spinnerJobType = findViewById(R.id.spinnerJobType);
        btnSearch = findViewById(R.id.btnSearch);
        recyclerView = findViewById(R.id.recyclerViewJobs);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        jobList = new ArrayList<>();
        jobAdapter = new JobAdapter(this, jobList);
        recyclerView.setAdapter(jobAdapter);

        btnSearch.setOnClickListener(v -> performJobSearch());

        //us 8
        btnViewOnMap = findViewById(R.id.btnViewOnMap);
        btnViewOnMap.setOnClickListener(v -> {
            if (jobList.isEmpty()) {
                Toast.makeText(JobSearchActivity.this, "No jobs to display on map", Toast.LENGTH_SHORT).show();
                Log.d("ToastTest", "Displayed Toast: Job not found");
                return;
            }
            Gson gson = new Gson();
            String jobListJson = gson.toJson(jobList);
            Intent intent = new Intent(JobSearchActivity.this, JobMapActivity.class);
            intent.putExtra("job_list_json", jobListJson);
            startActivity(intent);
        });

        ImageView ivMapIcon = findViewById(R.id.ivTopMapIcon);
        ivMapIcon.setOnClickListener(v -> {
            String location = etLocation.getText().toString().trim();
            if (!location.isEmpty()) {
                String uri = "geo:0,0?q=" + Uri.encode(location);
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
                mapIntent.setPackage("com.google.android.apps.maps");
                startActivity(mapIntent);
            } else {
                Toast.makeText(this, "Please enter a location to view map.", Toast.LENGTH_SHORT).show();
            }
        });

        initializeBackButton();
    }

    private void initializeBackButton(){
        Button back = findViewById(R.id.btnBackToDashboard);
        back.setOnClickListener(v -> {
            Intent intent = new Intent(JobSearchActivity.this, MainActivity.class);
            intent.putExtra("inApp", true);
            startActivity(intent);
            finish();
        });
    }

    private void performJobSearch() {
        String locationFilter = etLocation.getText().toString().trim();
        String minSalaryStr = etMinSalary.getText().toString().trim();
        String jobTypeFilter = spinnerJobType.getSelectedItem().toString();

        double minSalary = 0;
        if (!TextUtils.isEmpty(minSalaryStr)) {
            try {
                minSalary = Double.parseDouble(minSalaryStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid salary input", Toast.LENGTH_SHORT).show();
                return;
            }
        }
        DatabaseReference jobsRef = FirebaseDatabase.getInstance().getReference("JobPosts");
        double finalMinSalary = minSalary;
        jobsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                jobList.clear();
                for (DataSnapshot jobSnapshot :snapshot.getChildren()) {
                    JobPost job = jobSnapshot.getValue(JobPost.class);
                    if (job != null) {
                        boolean matches = true;
                        if (!TextUtils.isEmpty(locationFilter) &&
                                !job.getJobLocation().toLowerCase().contains(locationFilter.toLowerCase())) {
                            matches = false;
                        }
                        if (!jobTypeFilter.equals("All") &&
                                !job.getJobType().equalsIgnoreCase(jobTypeFilter)) {
                            matches = false;
                        }
                        try {
                            double jobSalary = Double.parseDouble(job.getSalary());
                            if (jobSalary < finalMinSalary) {
                                matches = false;
                            }
                        } catch (NumberFormatException e) {
                            matches = false;
                        }
                        if (matches) {
                            jobList.add(job);
                        }
                    }
                }
                jobAdapter.notifyDataSetChanged();
                if (jobList.isEmpty()) {
                    Toast.makeText(JobSearchActivity.this, "No jobs found matching your criteria", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(JobSearchActivity.this, "Database error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
