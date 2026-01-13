package com.example.csci_3130_iteration1.ui.RecyclerAdapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.models.JobOffer;

import java.util.List;

public class EmployerJobOfferAdapter extends RecyclerView.Adapter<EmployerJobOfferAdapter.JobOfferViewHolder>{
    private Context context;
    private List<JobOffer> jobOffers;
    static EmployerJobOfferAdapter.ItemClickListener listener;

    public EmployerJobOfferAdapter(Context context, List<JobOffer> jobOffers) {
        this.context = context;
        this.jobOffers = jobOffers;
    }

    @NonNull
    @Override
    public EmployerJobOfferAdapter.JobOfferViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.employer_view_offer_row, parent, false);
        return new EmployerJobOfferAdapter.JobOfferViewHolder(view);
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(@NonNull EmployerJobOfferAdapter.JobOfferViewHolder holder, int position) {
        holder.jobTitle.setText(jobOffers.get(position).getJobTitle());
        holder.jobType.setText(jobOffers.get(position).getJobType());
        holder.offerStatus.setText(jobOffers.get(position).getStatus());
        holder.workAddress.setText(jobOffers.get(position).getWorkAddress());
        holder.applicantName.setText(jobOffers.get(position).getCandidate_firstName() + " " + jobOffers.get(position).getCandidate_lastName());
    }

    @Override
    public int getItemCount() {
        return jobOffers.size();
    }

    public JobOffer getItem(int position) {
        return this.jobOffers.get(position);
    }


    public static class JobOfferViewHolder extends RecyclerView.ViewHolder {

        TextView jobTitle, jobType, offerStatus, workAddress, applicantName;

        public JobOfferViewHolder(@NonNull View itemView) {
            super(itemView);

            jobTitle = itemView.findViewById(R.id.job_title_in_offer_employer);
            jobType = itemView.findViewById(R.id.job_type_in_offer_employer);
            offerStatus = itemView.findViewById(R.id.offer_status_employer);
            workAddress = itemView.findViewById(R.id.work_address_employer);
            applicantName = itemView.findViewById(R.id.applicant_name_employer);
            itemView.setOnClickListener(view -> listener.onItemClick(view, getAdapterPosition()));
        }
    }

    public void setItemClickListener(EmployerJobOfferAdapter.ItemClickListener listener) {
        this.listener = listener;
    }

    public interface ItemClickListener {
        public void onItemClick(View view, int position);
    }
}

