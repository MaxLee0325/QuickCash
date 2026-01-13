package com.example.csci_3130_iteration1.ui.RecyclerAdapters;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.models.JobPost;
import com.example.csci_3130_iteration1.ui.Employee.JobDetailActivity;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.List;

public class JobAdapter extends RecyclerView.Adapter<JobAdapter.JobViewHolder>{
    private Context context;
    private List<JobPost> jobList;

    public JobAdapter(Context context, List<JobPost> jobList) {
        this.context=context;
        this.jobList=jobList;
    }

    @NonNull
    public JobViewHolder onCreateViewHolder(ViewGroup parent, int viewType){
        View view = LayoutInflater.from(context).inflate(R.layout.item_job, parent, false);
        return new JobViewHolder(view);
    }
    public int getItemCount() {
        if(jobList != null){
            return jobList.size();
        }
        return 0;
    }
    public void onBindViewHolder(@NonNull JobViewHolder holder, int position) {
        JobPost job = jobList.get(position);
        holder.tvTitle.setText(job.getJobTitle());
        holder.tvLocation.setText(job.getJobLocation());
        holder.tvSalary.setText("Salary: " + job.getSalary());
        holder.tvJobType.setText(job.getJobType());
        holder.tvApplication.setText(job.getInstructions());
//        job.getAuthorEmail();
//        job.getAuthorName();

        String jobId = job.getJobId();
        final String[] authorNameHolder = new String[1];
        final String[] authorEmailHolder = new String[1];
        DatabaseReference jobRef = FirebaseDatabase.getInstance()
                .getReference("JobPosts")
                .child(jobId);
        jobRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String name = snapshot.child("authorName").getValue(String.class);
                String email = snapshot.child("authorEmail").getValue(String.class);

                authorNameHolder[0] = name;
                authorEmailHolder[0] = email;
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, JobDetailActivity.class);
            intent.putExtra("job", job);
//            Log.i("bbb","test");
//            Log.i("bbb",authorNameHolder[0]);
//            Log.i("bbb",authorEmailHolder[0]);
            intent.putExtra("authorName", authorNameHolder[0]);
            intent.putExtra("authorEmail", authorEmailHolder[0]);
            context.startActivity(intent);
        });

        holder.ivMapIcon.setOnClickListener(v -> {
            String uri = "geo:0,0?q=" + Uri.encode(job.getJobLocation()); // Use "0,0" and only the query
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
            mapIntent.setPackage("com.google.android.apps.maps");
            context.startActivity(mapIntent);
        });
    }

    public static class JobViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle,tvLocation, tvSalary, tvJobType, tvApplication;
        ImageView ivMapIcon;
        public JobViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.jobTitle);
            tvLocation = itemView.findViewById(R.id.jobLocation);
            tvSalary = itemView.findViewById(R.id.jobSalary);
            tvJobType =itemView.findViewById(R.id.jobType);
            tvApplication =itemView.findViewById(R.id.jobAppInstructions);
            ivMapIcon = itemView.findViewById(R.id.ivMapIcon);
        }
    }
}
