package com.example.csci_3130_iteration1.ui.Employer;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.models.JobPost;
import com.example.csci_3130_iteration1.firebase.JobPostsCRUD;
import com.example.csci_3130_iteration1.validator.JobPostValidator;

public class JobPostDetails extends AppCompatActivity {

    EditText title, description, location, otherInfo, salary, instructions;
    Spinner jobTypeSpinner;
    String[] roles = {"Select a job type", "Part-time", "Full-time", "Contract", "Seasonal", "Co-op", "Freelance"};
    Button back, update, delete;
    JobPost job;
    JobPostsCRUD crud = new JobPostsCRUD();
    String newTitle, newDescription, newLocation, newOtherInfo, newJobType, newSalary, newInstruction;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_job_post_details);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        initializeSpinner();
        setUpContents();
        initializeBackButton();
        initializeDeleteButton();
        initializeUpdateButton();
    }

    private void initializeUpdateButton() {
        update = findViewById(R.id.UpdateJobPostButton);
        update.setOnClickListener(view -> {
            if(validateFields()) {
                updateJobPost();
                backToMyJobPosts();
            }
        });
    }

    private boolean validateFields() {
        newTitle = title.getText().toString();
        newDescription = description.getText().toString();
        newLocation = location.getText().toString();
        newOtherInfo = otherInfo.getText().toString();
        newJobType = jobTypeSpinner.getSelectedItem().toString();
        newSalary = salary.getText().toString();
        newInstruction = instructions.getText().toString();
        JobPostValidator validator = new JobPostValidator();
        TextView statusLabel = findViewById(R.id.jobPostStatusLabel);
        statusLabel.setText("");
        String status = validator.validateJobPost(newTitle, newDescription, newJobType, newSalary, newLocation);
        if(status.equals("")){
            return true;
        }
        else statusLabel.setText(status);
        return false;
    }

    private void updateJobPost() {
        JobPost jobPost = getUpdatedJobPost();
        crud.updateJobPost(this, jobPost, job.getJobId());
    }

    private JobPost getUpdatedJobPost() {
        newTitle = title.getText().toString();
        newDescription = description.getText().toString();
        newLocation = location.getText().toString();
        newOtherInfo = otherInfo.getText().toString();
        newJobType = jobTypeSpinner.getSelectedItem().toString();
        newSalary = salary.getText().toString();
        newInstruction = instructions.getText().toString();

        SharedPreferences p = getSharedPreferences("UserInfo", MODE_PRIVATE);
        String email = p.getString("email", "");
        String author = p.getString("userName", "");
        return new JobPost(newTitle, newDescription, newJobType, newSalary, newLocation, newOtherInfo, author, email, job.getJobId(), newInstruction);
    }

    private void initializeBackButton() {
        back = findViewById(R.id.BackToMyPostsButton);
        back.setOnClickListener(view -> {
            backToMyJobPosts();
        });
    }

    private void initializeDeleteButton(){
        delete = findViewById(R.id.DeleteJobPostButton);
        delete.setOnClickListener(view -> {
            deleteJobPost();
            backToMyJobPosts();
        });
    }

    private void deleteJobPost(){
        crud.deleteJobPost(this, job.getJobId());
        backToMyJobPosts();
    }

    private void backToMyJobPosts(){
        Intent intent = new Intent(JobPostDetails.this, MyJobPostings.class);
        startActivity(intent);
        finish();
    }

    public void initializeSpinner() {
        //job types include Part-time, Full-time, Contract, Seasonal, Co-op, and Freelance
        jobTypeSpinner = findViewById(R.id.jobTypeSpinnerInDetails);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, roles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        jobTypeSpinner.setAdapter(adapter);
    }

    private void setUpContents(){
        Intent intent = getIntent();
        job = (JobPost) intent.getSerializableExtra("jobPost");
        assert job != null;
        title = findViewById(R.id.jobTitleInDetails);
        title.setText(job.getJobTitle());
        description = findViewById(R.id.jobDescriptionInDetails);
        description.setText(job.getJobDescription());
        location = findViewById(R.id.jobLocationInDetails);
        location.setText(job.getJobLocation());
        otherInfo = findViewById(R.id.jobOtherInfoInDetails);
        otherInfo.setText(job.getRelevantInfo());
        jobTypeSpinner.setSelection(findIndexOfJobType(job.getJobType()));
        salary = findViewById(R.id.jobSalaryInDetails);
        salary.setText(job.getSalary());
        instructions = findViewById(R.id.jobInstructionsInDetails);
        instructions.setText(job.getInstructions());
    }

    private int findIndexOfJobType(String s){
        for(int i = 0; i < roles.length; i++){
            if(roles[i].equals(s))
                return i;
        }
        return 0;
    }
}