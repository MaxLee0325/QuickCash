package com.example.csci_3130_iteration1.ui.RecyclerAdapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.models.JobApplication;

import java.util.List;

public class EmployeeApplicationsAdapter extends RecyclerView.Adapter<EmployeeApplicationsAdapter.applicationViewHolder> {
    private Context context;
    private List<JobApplication> applications;
    static ItemClickListener listener;

    public EmployeeApplicationsAdapter(Context context, List<JobApplication> applications) {
        this.context = context;
        this.applications = applications;
    }

    @NonNull
    @Override
    public EmployeeApplicationsAdapter.applicationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.employee_application_row, parent, false);
        return new applicationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EmployeeApplicationsAdapter.applicationViewHolder holder, int position) {
        holder.jobTitle.setText(applications.get(position).getJobTitle());
        holder.jobType.setText(applications.get(position).getJobType());
        holder.name.setText(applications.get(position).getApplicantFirstName());
        holder.applicationStatus.setText(applications.get(position).getStatus());
    }

    @Override
    public int getItemCount() {
        return applications.size();
    }

    public JobApplication getItem(int position) {
        return this.applications.get(position);
    }


    public static class applicationViewHolder extends RecyclerView.ViewHolder {

        TextView jobTitle, jobType, name, applicationStatus;

        public applicationViewHolder(@NonNull View itemView) {
            super(itemView);

            jobTitle = itemView.findViewById(R.id.job_title_in_application_employee);
            jobType = itemView.findViewById(R.id.job_type_in_application_employee);
            name = itemView.findViewById(R.id.name_employee);
            applicationStatus = itemView.findViewById(R.id.application_status_in_application_employee);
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
