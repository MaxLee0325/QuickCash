package com.example.csci_3130_iteration1.ui.Employer;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;


import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.ui.Account.Login;

public class EmployerDashboard extends AppCompatActivity {

    private Button buttonLogout;
    private SharedPreferences sharedPreferences;

    String userType;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_dashboard);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        sharedPreferences = getSharedPreferences("UserInfo",MODE_PRIVATE);
        boolean isLoggedIn = sharedPreferences.getBoolean("isLoggedIn", false);
        if(!sharedPreferences.getBoolean("isLoggedIn",false )){
            Intent intent =new Intent(EmployerDashboard.this, Login.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK|Intent.FLAG_ACTIVITY_NEW_TASK );
            startActivity(intent);
            finish();
        }

        Intent intent = getIntent();
        if(intent.hasExtra("From") && intent.getStringExtra("From").equals("Login"))
            Toast.makeText(EmployerDashboard.this, "Welcome!", Toast.LENGTH_LONG).show();

        buttonLogout =findViewById(R.id.LogoutButton);
        buttonLogout.setOnClickListener(view -> Logout());

        userType = sharedPreferences.getString("role", null);

        manageUserPanel();
    }


    private void Logout(){
        SharedPreferences.Editor editor=sharedPreferences.edit();
        editor.clear();
        editor.apply();
        Intent intent =new Intent(EmployerDashboard.this, Login.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK|Intent.FLAG_ACTIVITY_NEW_TASK );
//        intent.putExtra("showLoginWarning", true);
        startActivity(intent);
        finish();
    }

    private void manageUserPanel(){
        clearOldPanels();
        //display the corresponding panel based on the user role
        if(userType != null) {
            if (userType.equals("Employer")) {
                manageEmployerPanelDisplay();
            }
        }
        else{
            Toast.makeText(this, "User role not found", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearOldPanels(){
        FragmentManager manager = getSupportFragmentManager();
        FragmentTransaction transaction = manager.beginTransaction();
        for (Fragment fragment : manager.getFragments()) {
            transaction.remove(fragment);
        }
        transaction.commit();
    }

    protected void manageEmployerPanelDisplay(){
        FragmentTransaction transaction = getFragmentTransaction();
        com.example.csci_3130_iteration1.ui.fragments.EmployerDashboard employerDashboard = new com.example.csci_3130_iteration1.ui.fragments.EmployerDashboard();
        transaction.replace(R.id.userDashboardContainer, employerDashboard);
        transaction.commit();
    }

    protected FragmentTransaction getFragmentTransaction() {
        FragmentManager manager = getSupportFragmentManager();
        return manager.beginTransaction();
    }


}