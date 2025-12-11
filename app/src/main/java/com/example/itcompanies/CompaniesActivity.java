package com.example.itcompanies;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.itcompanies.adapters.CompanyAdapter;
import com.example.itcompanies.models.Company;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class CompaniesActivity extends AppCompatActivity {

    private ListView listView;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_companies);

        listView = findViewById(R.id.list_companies);
        dbHelper = new DatabaseHelper(this);

        // Utilisation du FloatingActionButton
        FloatingActionButton btnAddCompany = findViewById(R.id.btnAddCompany);
        btnAddCompany.setOnClickListener(v -> {
            startActivity(new Intent(CompaniesActivity.this, AddUpdateCompanyActivity.class));
        });

        loadCompanies();
    }

    private void loadCompanies() {
        List<Company> companies = dbHelper.getAllCompanies();
        CompanyAdapter adapter = new CompanyAdapter(this, companies, dbHelper);
        listView.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCompanies();
    }
}