package com.example.itcompanies.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.itcompanies.R;
import com.example.itcompanies.models.Company;

import java.util.List;

public class CompanyAdminAdapter extends RecyclerView.Adapter<CompanyAdminAdapter.ViewHolder> {

    private Context context;
    private List<Company> companies;
    private OnCompanyActionListener listener;

    public interface OnCompanyActionListener {
        void onApproveClick(Company company);
        void onRejectClick(Company company);
        void onEditClick(Company company);
        void onDeleteClick(Company company);
    }

    public CompanyAdminAdapter(Context context, List<Company> companies) {
        this.context = context;
        this.companies = companies;
    }

    public void setOnCompanyActionListener(OnCompanyActionListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_company, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Company company = companies.get(position);

        holder.txtName.setText(company.getName());
        holder.txtServices.setText(company.getServices());
        holder.txtStatus.setText(company.getStatus());

        // Changer la couleur selon le statut
        switch (company.getStatus()) {
            case "accepted":
                holder.txtStatus.setTextColor(context.getColor(R.color.green));
                holder.txtStatus.setBackgroundResource(R.drawable.stats_accepted_bg);
                break;
            case "pending":
                holder.txtStatus.setTextColor(context.getColor(R.color.orange));
                holder.txtStatus.setBackgroundResource(R.drawable.stats_pending_bg);
                break;
            case "rejected":
                holder.txtStatus.setTextColor(context.getColor(R.color.red));
                holder.txtStatus.setBackgroundResource(R.drawable.bg_status_rejected);
                break;
        }

        // Écouteurs de clics
        holder.btnApprove.setOnClickListener(v -> {
            if (listener != null) {
                listener.onApproveClick(company);
            }
        });

        holder.btnReject.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRejectClick(company);
            }
        });

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditClick(company);
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(company);
            }
        });

        // Clic sur la carte pour voir les détails
        holder.cardView.setOnClickListener(v -> {
            Toast.makeText(context, "Détails: " + company.getName(), Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public int getItemCount() {
        return companies.size();
    }

    public void updateData(List<Company> newCompanies) {
        companies.clear();
        companies.addAll(newCompanies);
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView txtName, txtServices, txtStatus;
        ImageView btnApprove, btnReject, btnEdit, btnDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardCompany);
            txtName = itemView.findViewById(R.id.txtCompanyName);
           // txtServices = itemView.findViewById(R.id.txtCompanyServices);
            txtStatus = itemView.findViewById(R.id.txtCompanyStatus);
            btnApprove = itemView.findViewById(R.id.btnApprove);

        }
    }
}