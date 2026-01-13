package com.example.csci_3130_iteration1.ui.Employee;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.models.PreferredEmployerAdapter;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class EmployeePreferredEmployersActivity extends AppCompatActivity {
    private RecyclerView rvPreferredEmployers;
    private PreferredEmployerAdapter adapter;
    private List<String> preferredEmployerList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employee_preferred);

        rvPreferredEmployers = findViewById(R.id.rvPreferredEmployers);
        rvPreferredEmployers.setLayoutManager(new LinearLayoutManager(this));

        adapter = new PreferredEmployerAdapter(preferredEmployerList, this);
        rvPreferredEmployers.setAdapter(adapter);

        loadPreferredEmployers();
        Button backToMainButton = findViewById(R.id.BackToMain);
        backToMainButton.setOnClickListener(v -> {
            Intent intent = new Intent(EmployeePreferredEmployersActivity.this, MainActivity.class);
            intent.putExtra("inApp", true);
            startActivity(intent);
        });

    }

    private void loadPreferredEmployers() {
        SharedPreferences sp = getSharedPreferences("UserInfo", MODE_PRIVATE);
        String employeeEmail = sp.getString("email", null);
        if (employeeEmail == null) return;

        DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("users");
        usersRef.orderByChild("email").equalTo(employeeEmail)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        preferredEmployerList.clear();
                        for (DataSnapshot userSnap : snapshot.getChildren()) {
                            if (userSnap.hasChild("preferredEmployers")) {
                                for (DataSnapshot empSnap : userSnap.child("preferredEmployers").getChildren()) {
                                    String e = empSnap.getValue(String.class);
                                    if (e != null) {
                                        preferredEmployerList.add(e);
                                    }
                                }
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }
                    @Override public void onCancelled(@NonNull DatabaseError error) {}
                });
    }
}
