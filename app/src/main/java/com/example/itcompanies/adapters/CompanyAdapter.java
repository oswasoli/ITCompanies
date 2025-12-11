package com.example.itcompanies.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide; // <<<<<< IMPORTANT
import com.example.itcompanies.AddUpdateCompanyActivity;
import com.example.itcompanies.DatabaseHelper;
import com.example.itcompanies.DetailActivity;
import com.example.itcompanies.R;
import com.example.itcompanies.models.Company;

import java.util.List;

public class CompanyAdapter extends ArrayAdapter<Company> {

    private Context context;
    private List<Company> companies;
    private DatabaseHelper dbHelper;

    public CompanyAdapter(Context context, List<Company> companies, DatabaseHelper dbHelper) {
        super(context, 0, companies);
        this.context = context;
        this.companies = companies;
        this.dbHelper = dbHelper;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_company, parent, false);
        }

        TextView name = convertView.findViewById(R.id.txtName);
       // TextView services = convertView.findViewById(R.id.txtServices);
        TextView phone = convertView.findViewById(R.id.txtPhone);
        TextView email = convertView.findViewById(R.id.txtEmail);
        TextView location = convertView.findViewById(R.id.txtLocation);
        ImageView logo = convertView.findViewById(R.id.imgLogoCompany);
        ImageButton btnDelete = convertView.findViewById(R.id.btnDelete);
        ImageButton btnUpdate = convertView.findViewById(R.id.btnUpdate);

        Company c = companies.get(position);

        name.setText(c.getName());
        //services.setText(c.getServices());
        phone.setText(c.getPhone());
        email.setText(c.getEmail());
        location.setText(c.getLocation());

        // ===============================
        // 🔵 AFFICHAGE DU LOGO AVEC GLIDE
        // ===============================
        if (c.getLogo() != null && !c.getLogo().isEmpty()) {
            Glide.with(context)
                    .load(c.getLogo())
                    .placeholder(R.drawable.placeholder)
                    .into(logo);
        } else {
            logo.setImageResource(R.drawable.placeholder);
        }

        btnDelete.setOnClickListener(v -> {
            dbHelper.deleteCompany(c.getId());
            companies.remove(position);
            notifyDataSetChanged();
            Toast.makeText(context, "Company deleted", Toast.LENGTH_SHORT).show();
        });

        btnUpdate.setOnClickListener(v -> {
            Intent i = new Intent(context, AddUpdateCompanyActivity.class);
            i.putExtra("id", c.getId());
            i.putExtra("name", c.getName());
            i.putExtra("services", c.getServices());
            i.putExtra("phone", c.getPhone());
            i.putExtra("website", c.getWebsite());
            i.putExtra("email", c.getEmail());
            i.putExtra("location", c.getLocation());
            i.putExtra("logo", c.getLogo());
            context.startActivity(i);
        });


        // 🔹 CLIC SUR LA LIGNE => DETAIL
        convertView.setOnClickListener(v -> {
            Intent intent = new Intent(context, DetailActivity.class);
            intent.putExtra("company_id", c.getId());
            context.startActivity(intent);
        });



        return convertView;
    }
}
