package com.example.itcompanies.adapters;



import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.itcompanies.R;
import com.example.itcompanies.models.Candidature;

import java.util.List;

public class CandidatureAdapter extends RecyclerView.Adapter<CandidatureAdapter.ViewHolder> {

    private final List<Candidature> candidatureList;

    public CandidatureAdapter(List<Candidature> candidatureList) {
        this.candidatureList = candidatureList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_candidature , parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position
    ) {
        Candidature c = candidatureList.get(position);

        holder.tvCandidateName.setText(c.getFullName());
        holder.tvApplicationOffer.setText(c.getMotivation());
        holder.tvApplicationDate.setText(c.getCreatedAt());
        holder.tvApplicationStatus.setText(c.getStatus());

        // 🎨 Couleur selon statut
        if ("NOUVELLE".equals(c.getStatus())) {
            holder.tvApplicationStatus.setTextColor(0xFF2196F3);
        } else if ("EXAMINÉE".equals(c.getStatus())) {
            holder.tvApplicationStatus.setTextColor(0xFF4CAF50);
        }
    }

    @Override
    public int getItemCount() {
        return candidatureList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvCandidateName, tvApplicationOffer,
                tvApplicationDate, tvApplicationStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvCandidateName = itemView.findViewById(R.id.tvCandidateName);
            tvApplicationOffer = itemView.findViewById(R.id.tvApplicationOffer);
            tvApplicationDate = itemView.findViewById(R.id.tvApplicationDate);
            tvApplicationStatus = itemView.findViewById(R.id.tvApplicationStatus);
        }
    }
}
