package com.example.itcompanies.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.itcompanies.R;
import com.example.itcompanies.models.Company;

import java.util.ArrayList;
import java.util.List;

public class CompanyAdapter extends RecyclerView.Adapter<CompanyAdapter.CompanyViewHolder> {

    private List<Company> companies;           // liste affichée
    private List<Company> originalCompanies;   // liste source

    private Context context;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Company company);
    }

    public CompanyAdapter(List<Company> companies, Context context, OnItemClickListener listener) {
        this.companies = new ArrayList<>(companies);          // COPIE
        this.originalCompanies = new ArrayList<>(companies); // COPIE
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CompanyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_company, parent, false);
        return new CompanyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CompanyViewHolder holder, int position) {
        Company company = companies.get(position);

        holder.txtName.setText(company.getName());
        holder.txtEmail.setText(company.getEmail());
        holder.txtPhone.setText(company.getPhone());
        holder.txtLocation.setText(company.getLocation());

        // Charger logo si disponible
        if (company.getLogo() != null && !company.getLogo().isEmpty()) {
            Glide.with(context)
                    .load(company.getLogo())
                    .placeholder(R.drawable.placeholder)
                    .into(holder.imgLogo);
        } else {
            holder.imgLogo.setImageResource(R.drawable.placeholder);
        }

        holder.itemView.setOnClickListener(v -> listener.onItemClick(company));
    }

    @Override
    public int getItemCount() {
        return companies.size();
    }

    static class CompanyViewHolder extends RecyclerView.ViewHolder {
        ImageView imgLogo;
        TextView txtName, txtEmail, txtPhone, txtLocation;

        public CompanyViewHolder(@NonNull View itemView) {
            super(itemView);
            imgLogo = itemView.findViewById(R.id.imgLogoCompany);
            txtName = itemView.findViewById(R.id.txtCompanyName);
            txtEmail = itemView.findViewById(R.id.txtEmail);
            txtPhone = itemView.findViewById(R.id.txtPhone);
            txtLocation = itemView.findViewById(R.id.txtCompanyLocation);
        }
    }

    // 🔍 Met à jour la liste affichée
    public void updateList(List<Company> newList) {
        companies.clear();
        companies.addAll(newList);
        notifyDataSetChanged();
    }

    // 🔄 Réinitialise la liste complète
    public void resetList() {
        companies.clear();
        companies.addAll(originalCompanies);
        notifyDataSetChanged();
    }
}
