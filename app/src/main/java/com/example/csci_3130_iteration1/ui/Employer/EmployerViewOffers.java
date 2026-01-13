package com.example.csci_3130_iteration1.ui.Employer;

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
import com.example.csci_3130_iteration1.ui.RecyclerAdapters.EmployerJobOfferAdapter;

import java.util.ArrayList;
import java.util.List;

public class EmployerViewOffers extends AppCompatActivity implements EmployerJobOfferAdapter.ItemClickListener {
    private EmployerJobOfferAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_employer_view_offers);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        retrieveJobOffers();
        initializeBackButton();
    }

    private void initializeBackButton() {
        findViewById(R.id.backToEmployerDashboardButton).setOnClickListener(view -> {
            Intent intent = new Intent(EmployerViewOffers.this, EmployerDashboard.class);
            startActivity(intent);
            finish();
        });
    }
    private void retrieveJobOffers() {
        new JobOffersCRUD().getJobOffers(new JobOffersCRUD.OnDataRetrievedListener() {
            @Override
            public void onSuccess(List<JobOffer> jobOffers) {
                setUpRecyclerView(jobOffers);
            }

            @Override
            public void onFailure(String errorMessage) {
                Log.e("EmployerViewOffers", "Error retrieving job offers", new Exception(errorMessage));
            }
        });
    }

    private void setUpRecyclerView(List<JobOffer> jobOffers) {
        RecyclerView recyclerView = findViewById(R.id.sentOffersRecyclerView);
        recyclerView.addItemDecoration(new DividerItemDecoration(this, LinearLayoutManager.VERTICAL));
        ArrayList<JobOffer> filtered = filterJobOffers(jobOffers);
        adapter = new EmployerJobOfferAdapter(this, filtered);
        adapter.setItemClickListener(this);
        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
    }

    private ArrayList<JobOffer> filterJobOffers(List<JobOffer> jobOffers) {
        SharedPreferences sharedPreferences = getSharedPreferences("UserInfo", MODE_PRIVATE);
        String employerEmail = sharedPreferences.getString("email", null);
        ArrayList<JobOffer> filtered = new ArrayList<>();

        for(JobOffer offer : jobOffers) {
            try {
                if (offer.getEmployerEmail().equals(employerEmail))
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
        Intent intent = new Intent(EmployerViewOffers.this, EmployerViewOfferDetails.class);
        intent.putExtra("jobOffer", item);
        startActivity(intent);
        finish();
    }
}

