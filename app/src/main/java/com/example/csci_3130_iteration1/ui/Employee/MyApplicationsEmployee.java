package com.example.csci_3130_iteration1.ui.Employee;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.firebase.JobApplicationsCRUD;
import com.example.csci_3130_iteration1.models.JobApplication;
import com.example.csci_3130_iteration1.ui.Employer.ApplicationDetailsEmployerView;
import com.example.csci_3130_iteration1.ui.Employer.EmployerDashboard;
import com.example.csci_3130_iteration1.ui.Employer.ReceivedApplications;
import com.example.csci_3130_iteration1.ui.RecyclerAdapters.EmployeeApplicationsAdapter;
import com.example.csci_3130_iteration1.ui.RecyclerAdapters.ReceivedApplicationAdapter;

import java.util.ArrayList;
import java.util.List;

public class MyApplicationsEmployee extends AppCompatActivity implements EmployeeApplicationsAdapter.ItemClickListener{
    private EmployeeApplicationsAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_my_applications_employee);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        retrieveJobApplications();
        initializeBackButton();
    }

    private void retrieveJobApplications() {
        new JobApplicationsCRUD().getJobApplications(new JobApplicationsCRUD.OnDataRetrievedListener() {
            @Override
            public void onSuccess(List<JobApplication> jobApplications) {
                setUpRecyclerView(jobApplications);
            }

            @Override
            public void onFailure(String errorMessage) {
                System.out.println("Error: " + errorMessage);
            }
        });
    }

    private void setUpRecyclerView(List<JobApplication> jobApplications) {
        RecyclerView recyclerView = findViewById(R.id.EmployeeApplicationsRecyclerView);
        recyclerView.addItemDecoration(new DividerItemDecoration(this, LinearLayoutManager.VERTICAL));
        ArrayList<JobApplication> filtered = filterJobApplications(jobApplications);
        adapter = new EmployeeApplicationsAdapter(this, filtered);
        adapter.setItemClickListener(this);
        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
    }

    private ArrayList<JobApplication> filterJobApplications(List<JobApplication> jobApplications) {
        SharedPreferences sharedPreferences = getSharedPreferences("UserInfo", MODE_PRIVATE);
        String employeeEmail = sharedPreferences.getString("email", null);
        ArrayList<JobApplication> filtered = new ArrayList<>();
        for (JobApplication application : jobApplications) {
            try {
                if (application.getUserEmail().equals(employeeEmail))
                    filtered.add(application);
            } catch (Exception e) {
                Log.e("ReceivedApplications", "Error filtering job applications", e);
            }
        }
        return filtered;
    }


    @Override
    public void onItemClick(View view, int position) {
        showItemDetails(adapter.getItem(position));
    }

    private void showItemDetails(JobApplication item) {
        Intent intent = new Intent(MyApplicationsEmployee.this, ApplicationDetailsEmployeeView.class);
        intent.putExtra("jobApplication", item);
        startActivity(intent);
    }

    private void initializeBackButton() {
        findViewById(R.id.backToEmployeeDashboardButton).setOnClickListener(view -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra("inApp", true);
            startActivity(intent);
            finish();
        });
    }
}