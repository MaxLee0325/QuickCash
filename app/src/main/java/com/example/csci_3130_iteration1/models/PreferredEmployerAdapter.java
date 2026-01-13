package com.example.csci_3130_iteration1.models;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class PreferredEmployerAdapter extends RecyclerView.Adapter<PreferredEmployerAdapter.ViewHolder>{
    private List<String> employerList;
    private Context context;

    public PreferredEmployerAdapter(List<String> employerList, Context context) {
        this.employerList = employerList;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_1, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String employerEmail = employerList.get(position);
        holder.textView.setText(employerEmail);
    }

    @Override
    public int getItemCount() {
        return employerList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textView;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textView = itemView.findViewById(android.R.id.text1);
        }
    }
}
