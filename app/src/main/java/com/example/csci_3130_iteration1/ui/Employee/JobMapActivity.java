package com.example.csci_3130_iteration1.ui.Employee;

import androidx.fragment.app.FragmentActivity;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;
import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.models.JobPost;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class JobMapActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private ArrayList<JobPost> jobPostList;
    private static final String TAG = "JobMapActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        // Set up back button
        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        // Retrieve the JSON string extra
        String jobPostListJson = getIntent().getStringExtra("job_list_json");
        if (jobPostListJson != null && !jobPostListJson.isEmpty()) {
            Gson gson = new Gson();
            Type jobListType = new TypeToken<ArrayList<JobPost>>() {}.getType();
            jobPostList = gson.fromJson(jobPostListJson, jobListType);
            Log.d(TAG, "Job list size: " + jobPostList.size());
        } else {
            jobPostList = new ArrayList<>();
            Log.d(TAG, "No job posts received.");
        }

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map_view);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        } else {
            Log.e(TAG, "Map fragment is null!");
        }
    }


    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mMap.getUiSettings().setZoomControlsEnabled(true);


        if (jobPostList.isEmpty()) {
            Toast.makeText(this, "No job posts available", Toast.LENGTH_SHORT).show();
            return;
        }

        Geocoder geocoder = new Geocoder(this);
        LatLng firstMarkerLocation = null;

        for (JobPost job : jobPostList) {
            LatLng position = null;
            try {
                List<Address> addresses = geocoder.getFromLocationName(job.getJobLocation(), 1);
                if (addresses != null && !addresses.isEmpty()) {
                    Address address = addresses.get(0);
                    position = new LatLng(address.getLatitude(), address.getLongitude());
                    Log.d(TAG, "Geocoded " + job.getJobLocation() + " to: "
                            + address.getLatitude() + ", " + address.getLongitude());
                } else {
                    position = getDefaultCoordinates(job.getJobLocation());
                    Log.w(TAG, "No geocoding results for " + job.getJobLocation()
                            + ". Using default: " + position.latitude + ", " + position.longitude);
                }
            } catch (IOException e) {
                Log.e(TAG, "Geocoding error for " + job.getJobLocation(), e);
                position = getDefaultCoordinates(job.getJobLocation());
            }

            if (position != null) {
                if (firstMarkerLocation == null) {
                    firstMarkerLocation = position;
                }
                MarkerOptions markerOptions = new MarkerOptions()
                        .position(position)
                        .title("Job: " + job.getJobTitle())
                        .snippet(job.getJobLocation());
                mMap.addMarker(markerOptions);
            }
        }

        if (firstMarkerLocation != null) {
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(firstMarkerLocation, 10f));
        }
    }

    // if geocoder can't locate the location, it uses hard-coded location
    private LatLng getDefaultCoordinates(String location) {
        if (location.equalsIgnoreCase("Vancouver")) {
            return new LatLng(49.2827, -123.1207);
        } else if (location.equalsIgnoreCase("Toronto")) {
            return new LatLng(43.6532, -79.3832);
        } else if (location.equalsIgnoreCase("Halifax")) {
            return new LatLng(44.6488, -63.5752);
        } else {
            // Default: center of Canada (or any other default)
            return new LatLng(56.1304, -106.3468);
        }
    }
}
