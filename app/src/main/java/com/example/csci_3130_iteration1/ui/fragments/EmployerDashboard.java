package com.example.csci_3130_iteration1.ui.fragments;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.ui.Employer.EmployerSelfProfile;
import com.example.csci_3130_iteration1.ui.Employer.EmployerViewOffers;
import com.example.csci_3130_iteration1.ui.Employer.JobPosting;
import com.example.csci_3130_iteration1.ui.Employer.MyJobPostings;
import com.example.csci_3130_iteration1.ui.Employer.ReceivedApplications;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link EmployerDashboard#newInstance} factory method to
 * create an instance of this fragment.
 */
public class EmployerDashboard extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public EmployerDashboard() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment EmployerDashboard.
     */
    // TODO: Rename and change types and number of parameters
    public static EmployerDashboard newInstance(String param1, String param2) {
        EmployerDashboard fragment = new EmployerDashboard();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_employer_dashboard, container, false);

        Button jobPostButton = view.findViewById(R.id.jumpToJobPosting);
        jobPostButton.setOnClickListener(view1 -> move2JobPosting());

        Button myJobPostsButton = view.findViewById(R.id.jumpToMyJobPosts);
        myJobPostsButton.setOnClickListener(view1 -> move2MyJobPosts());

        Button receivedApplicationsButton = view.findViewById(R.id.jumpToApplications);
        receivedApplicationsButton.setOnClickListener(view1 -> move2ReceivedApplications());

        Button viewOffers = view.findViewById(R.id.jumpToMyOffers);
        viewOffers.setOnClickListener(view1 -> move2MyOffers());

        Button myProfileButton = view.findViewById(R.id.jumpToMyProfile);
        myProfileButton.setOnClickListener(view1 -> move2MyProfile());

        return view;
    }

    private void move2MyProfile() {
        Intent intent = new Intent(getActivity(), EmployerSelfProfile.class);
        startActivity(intent);
    }

    private void move2MyOffers() {
        Intent intent = new Intent(getActivity(), EmployerViewOffers.class);
        startActivity(intent);
    }

    private void move2ReceivedApplications() {
        Intent intent = new Intent(getActivity(), ReceivedApplications.class);
        startActivity(intent);
    }


    protected void move2JobPosting(){
        Intent intent = new Intent(getActivity(), JobPosting.class);
        startActivity(intent);
    }

    protected void move2MyJobPosts(){
        Intent intent = new Intent(getActivity(), MyJobPostings.class);
        startActivity(intent);
    }

}