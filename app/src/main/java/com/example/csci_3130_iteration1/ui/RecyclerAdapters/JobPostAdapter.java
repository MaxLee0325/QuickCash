package com.example.csci_3130_iteration1.ui.RecyclerAdapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.models.JobPost;

import java.util.List;

public class JobPostAdapter extends RecyclerView.Adapter<JobPostAdapter.JobPostViewHolder> {
    private Context context;
    private List<JobPost> jobPosts;
    static ItemClickListener listener;

    public JobPostAdapter(Context context, List<JobPost> jobPosts) {
        this.context = context;
        this.jobPosts = jobPosts;
    }

    @NonNull
    @Override
    public JobPostAdapter.JobPostViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.job_posting_row, parent, false);
        return new JobPostViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull JobPostAdapter.JobPostViewHolder holder, int position) {
        holder.jobTitle.setText(jobPosts.get(position).getJobTitle());
        holder.jobType.setText(jobPosts.get(position).getJobType());
    }

    @Override
    public int getItemCount() {
        return jobPosts.size();
    }

    public JobPost getItem(int position) {
        return this.jobPosts.get(position);
    }


    public static class JobPostViewHolder extends RecyclerView.ViewHolder {

        TextView jobTitle, jobType;

        public JobPostViewHolder(@NonNull View itemView) {
            super(itemView);

            jobTitle = itemView.findViewById(R.id.job_title_row);
            jobType = itemView.findViewById(R.id.job_type_row);
            itemView.setOnClickListener(view -> listener.onItemClick(view, getAdapterPosition()));
        }
    }

    public void setItemClickListener(ItemClickListener listener) {
        this.listener = listener;
    }

    public interface ItemClickListener {
        public void onItemClick(View view, int position);
    }
}
