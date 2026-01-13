package com.example.csci_3130_iteration1.ui.Employee;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;


import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.models.JobPost;
import com.example.csci_3130_iteration1.ui.Account.Login;
import com.example.csci_3130_iteration1.ui.Employee.EmployeeViewOffers;
import com.example.csci_3130_iteration1.ui.Employee.JobDetailActivity;
import com.example.csci_3130_iteration1.ui.Employee.JobSearchActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;


public class MainActivity extends AppCompatActivity {

    private Button buttonLogout,buttonSearchJobs;

    private SharedPreferences sharedPreferences;

    DatabaseReference userRef;
    String currentUserId;

    private DatabaseReference jobPostsRef;
    private ChildEventListener jobPostsListener;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        createNotificationChannelIfNeeded();

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Intent intent = new Intent(MainActivity.this, Login.class);
            startActivity(intent);
            finish();
            return;
        } else {
            currentUserId = user.getUid();
            userRef = FirebaseDatabase.getInstance().getReference("users").child(currentUserId);
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 999);
            }
        }

        sharedPreferences=getSharedPreferences("UserInfo",MODE_PRIVATE);
        boolean isLoggedIn = sharedPreferences.getBoolean("isLoggedIn", false);
        if(!sharedPreferences.getBoolean("isLoggedIn",false )){
            Intent intent =new Intent(MainActivity.this, Login.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK|Intent.FLAG_ACTIVITY_NEW_TASK );
            startActivity(intent);
            finish();
        }

        if(!getIntent().getBooleanExtra("inApp", false))
            Toast.makeText(MainActivity.this, "Welcome!", Toast.LENGTH_LONG).show();

        buttonLogout =findViewById(R.id.LogoutButton);
        buttonLogout.setOnClickListener(view -> Logout());
        buttonSearchJobs = findViewById(R.id.buttonSearchJobs);
        //buttonSearchJobs.setEnabled(false);
        checkUserRole();
        startListeningForNewJobs();
        initializeMyOffersButton();
        initializeMyApplicationsButton();
        Button btnPreferredEmployers = findViewById(R.id.buttonViewPreferredEmployers);
        btnPreferredEmployers.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, EmployeePreferredEmployersActivity.class);
            startActivity(intent);
        });
        initializeCheckProfileButton();
    }

    private void initializeCheckProfileButton() {
        Button checkProfileButton = findViewById(R.id.check_profile);
        checkProfileButton.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, EmployeeProfile.class));
        });
    }

    private void initializeMyApplicationsButton() {
        Button myApplicationsButton = findViewById(R.id.application_status);
        myApplicationsButton.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, MyApplicationsEmployee.class));
        });
    }
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 999) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Notification permission granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Notification permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
    private void startListeningForNewJobs() {
        jobPostsRef = FirebaseDatabase.getInstance().getReference("JobPosts");
        if (jobPostsListener != null) {
            jobPostsRef.removeEventListener(jobPostsListener);
        }

        jobPostsListener = new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot snapshot, String previousChildName) {
                JobPost newJob = snapshot.getValue(JobPost.class);
                if (newJob != null) {
                    checkIfPreferredAndNotify(newJob);
                }
            }
            @Override public void onChildChanged(@NonNull DataSnapshot snapshot, String previousChildName) {}
            @Override public void onChildRemoved(@NonNull DataSnapshot snapshot) {}
            @Override public void onChildMoved(@NonNull DataSnapshot snapshot, String previousChildName) {}
            @Override public void onCancelled(@NonNull DatabaseError error) {}
        };

        jobPostsRef.addChildEventListener(jobPostsListener);
    }
    private void checkIfPreferredAndNotify(JobPost newJob) {
        // get email
        String userEmail = sharedPreferences.getString("email", null);

        DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("users");
        usersRef.orderByChild("email").equalTo(userEmail)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for (DataSnapshot userSnap : snapshot.getChildren()) {
                            // read preferredJobTitles
                            List<String> preferredTitles = new ArrayList<>();
                            if (userSnap.hasChild("preferredJobTitles")) {
                                DataSnapshot prefSnap = userSnap.child("preferredJobTitles");
                                for (DataSnapshot titleSnap : prefSnap.getChildren()) {
                                    String title = titleSnap.getValue(String.class);
                                    if (title != null) {
                                        preferredTitles.add(title);
                                    }
                                }
                            }

                            if (newJob.getAuthorEmail() == null) {
                                android.util.Log.i("MainActivity", "newJob.getAuthorEmail() is null, skipping employer notification.");
                                return;
                            }

                            boolean notifyByEmployer = false;
                            List<String> preferredEmployers = new ArrayList<>();
                            if (userSnap.hasChild("preferredEmployers")) {
                                for (DataSnapshot empSnap : userSnap.child("preferredEmployers").getChildren()) {
                                    try {
                                        Object value = empSnap.getValue();
                                        if (value != null) {
                                            preferredEmployers.add(value.toString());
                                        }
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                }
                            }
//                            android.util.Log.i("MainActivity", "Preferred Employers: " + preferredEmployers.toString());
//                            android.util.Log.i("MainActivity", "Job's AuthorEmail: " + newJob.getAuthorEmail());
                            notifyByEmployer = (newJob.getAuthorEmail() != null && preferredEmployers.contains(newJob.getAuthorEmail()));

                            if ((preferredTitles.contains(newJob.getJobTitle()) || notifyByEmployer)){
                                if(newJob.getTimeStamp() != null){
                                    if((System.currentTimeMillis() - Long.parseLong(newJob.getTimeStamp())) < 5000L)
                                        showLocalNotification(newJob);
                                }
                            }

                        }
                    }
                    @Override public void onCancelled(@NonNull DatabaseError error) {}
                });
    }
    private void showLocalNotification(JobPost job) {
        Intent intent = new Intent(this, JobDetailActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        intent.putExtra("job", job);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT| PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "preferred_job_channel")
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("New Preferred Job: " + job.getJobTitle())
                .setContentText("Tap to view details and apply.")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        notificationManager.notify(1001, builder.build());
    }
    private void createNotificationChannelIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            String channelId = "preferred_job_channel";
            String channelName = "Preferred Job Notifications";
            String channelDesc = "Notifications for newly posted jobs that match preferred titles";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;

            NotificationChannel channel = new NotificationChannel(channelId, channelName, importance);
            channel.setDescription(channelDesc);

            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }
    }
    private void initializeMyOffersButton() {
        Button myOffersButton = findViewById(R.id.my_offers_button);
        myOffersButton.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, EmployeeViewOffers.class));
        });
    }

    private void checkUserRole() {
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String role = snapshot.child("role").getValue(String.class);
                    if ("Employee".equalsIgnoreCase(role)) {
                        buttonSearchJobs.setEnabled(true);
                        buttonSearchJobs.setOnClickListener(v -> {
                            startActivity(new Intent(MainActivity.this, JobSearchActivity.class));
                        });

                    } else {
                        buttonSearchJobs.setEnabled(false);
                        Toast.makeText(MainActivity.this,
                                "Only employees can search for jobs",
                                Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(MainActivity.this,
                            "User data not found in database",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity.this, "Role check failed: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }
    private void Logout(){
        SharedPreferences.Editor editor=sharedPreferences.edit();
        editor.clear();
        editor.apply();
        Intent intent =new Intent(MainActivity.this, Login.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK|Intent.FLAG_ACTIVITY_NEW_TASK );
//        intent.putExtra("showLoginWarning", true);
        startActivity(intent);
        finish();
    }

}