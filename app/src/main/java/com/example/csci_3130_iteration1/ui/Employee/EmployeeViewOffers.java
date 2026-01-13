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
import com.example.csci_3130_iteration1.firebase.JobOffersCRUD;
import com.example.csci_3130_iteration1.models.JobOffer;
import com.example.csci_3130_iteration1.ui.RecyclerAdapters.JobOfferAdapter;

import java.util.ArrayList;
import java.util.List;

public class EmployeeViewOffers extends AppCompatActivity implements JobOfferAdapter.ItemClickListener {

    private JobOfferAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_employee_view_offers);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        retrieveJobOffers();
        initializeBackButton();
    }

    private void retrieveJobOffers() {
        new JobOffersCRUD().getJobOffers(new JobOffersCRUD.OnDataRetrievedListener() {
            @Override
            public void onSuccess(List<JobOffer> jobOffers) {
                setUpRecyclerView(jobOffers);
            }

            @Override
            public void onFailure(String errorMessage) {
                Log.e("EmployeeViewOffers", "Error retrieving job offers", new Exception(errorMessage));
            }
        });
    }

    private void setUpRecyclerView(List<JobOffer> jobOffers) {
        RecyclerView recyclerView = findViewById(R.id.receivedOffersRecyclerView);
        recyclerView.addItemDecoration(new DividerItemDecoration(this, LinearLayoutManager.VERTICAL));
        ArrayList<JobOffer> filtered = filterJobOffers(jobOffers);
        adapter = new JobOfferAdapter(this, filtered);
        adapter.setItemClickListener(this);
        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
    }

    private ArrayList<JobOffer> filterJobOffers(List<JobOffer> jobOffers) {
        SharedPreferences sharedPreferences = getSharedPreferences("UserInfo", MODE_PRIVATE);
        String employeeEmail = sharedPreferences.getString("email", null);
        ArrayList<JobOffer> filtered = new ArrayList<>();

        for(JobOffer offer : jobOffers) {
            try {
                if (offer.getCandidateEmail().equals(employeeEmail))
                    filtered.add(offer);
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

    private void showItemDetails(JobOffer item) {
        Intent intent = new Intent(this, JobOfferDetails.class);
        intent.putExtra("jobOffer", item);
        startActivity(intent);
    }

    private void initializeBackButton() {
        findViewById(R.id.backToEmployeeDashboardButton).setOnClickListener(view -> {
            Intent intent = new Intent(EmployeeViewOffers.this, MainActivity.class);
            intent.putExtra("inApp", true);
            startActivity(intent);
            finish();
        });
    }
}