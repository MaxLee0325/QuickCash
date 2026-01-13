package com.example.csci_3130_iteration1.ui.RecyclerAdapters;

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

public class JobOfferAdapter extends RecyclerView.Adapter<JobOfferAdapter.JobOfferViewHolder>{
    private Context context;
    private List<JobOffer> jobOffers;
    static JobOfferAdapter.ItemClickListener listener;

    public JobOfferAdapter(Context context, List<JobOffer> jobOffers) {
        this.context = context;
        this.jobOffers = jobOffers;
    }

    @NonNull
    @Override
    public JobOfferAdapter.JobOfferViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.job_offer_row, parent, false);
        return new JobOfferAdapter.JobOfferViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull JobOfferAdapter.JobOfferViewHolder holder, int position) {
        holder.jobTitle.setText(jobOffers.get(position).getJobTitle());
        holder.jobType.setText(jobOffers.get(position).getJobType());
        holder.offerStatus.setText(jobOffers.get(position).getStatus());
    }

    @Override
    public int getItemCount() {
        return jobOffers.size();
    }

    public JobOffer getItem(int position) {
        return this.jobOffers.get(position);
    }


    public static class JobOfferViewHolder extends RecyclerView.ViewHolder {

        TextView jobTitle, jobType, offerStatus;

        public JobOfferViewHolder(@NonNull View itemView) {
            super(itemView);

            jobTitle = itemView.findViewById(R.id.job_title_in_offer);
            jobType = itemView.findViewById(R.id.job_type_in_offer);
            offerStatus = itemView.findViewById(R.id.offer_status_in_offer);
            itemView.setOnClickListener(view -> listener.onItemClick(view, getAdapterPosition()));
        }
    }

    public void setItemClickListener(JobOfferAdapter.ItemClickListener listener) {
        this.listener = listener;
    }

    public interface ItemClickListener {
        public void onItemClick(View view, int position);
    }
}
