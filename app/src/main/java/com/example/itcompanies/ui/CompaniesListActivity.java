package com.example.itcompanies.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.itcompanies.R;
import com.example.itcompanies.adapters.CompanyAdapter;
import com.example.itcompanies.dao.CompanyDao;
import com.example.itcompanies.dao.UserDao;
import com.example.itcompanies.models.Company;
import com.example.itcompanies.models.User;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
public class CompaniesListActivity extends AppCompatActivity {

    private RecyclerView rvCompanies;
    private CompanyAdapter companyAdapter;
    private CompanyDao companyDao;

    private UserDao userDao;
    private int userId;
    private User currentUser;

    private TextView txtUserEmail;
    private TextInputEditText etFilterName, etFilterLocation;
    private MaterialButton btnApplyFilter, btnResetFilter;

    private List<Company> allCompanies;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_companies_list);

        // ===== Header =====
        txtUserEmail = findViewById(R.id.txtUserEmail);

        userDao = new UserDao(this);
        userId = getIntent().getIntExtra("USER_ID", -1);

        if (userId == -1) {
            Toast.makeText(this, "Utilisateur non trouvé", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        currentUser = userDao.getUserById(userId);
        if (currentUser != null) {
            txtUserEmail.setText(currentUser.getEmail());
        }

        // ===== Filtres =====
        etFilterName = findViewById(R.id.etFilterName);
        etFilterLocation = findViewById(R.id.etFilterLocation);
        btnApplyFilter = findViewById(R.id.btnApplyFilter);
        btnResetFilter = findViewById(R.id.btnResetFilter);

        // ===== RecyclerView =====
        rvCompanies = findViewById(R.id.rvCompanies);
        rvCompanies.setLayoutManager(new LinearLayoutManager(this));

        companyDao = new CompanyDao(this);

        // 🔹 Charger les entreprises AVANT l’adapter
        allCompanies = companyDao.getActiveCompanies();

        if (allCompanies == null || allCompanies.isEmpty()) {
            Toast.makeText(this, "Aucune entreprise trouvée", Toast.LENGTH_SHORT).show();
            return;
        }

        // 🔹 Créer l’adapter UNE SEULE FOIS
        companyAdapter = new CompanyAdapter(allCompanies, this, company -> {
            Intent intent = new Intent(this, DetailActivity.class);
            intent.putExtra("COMPANY_ID", company.getId());
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });

        rvCompanies.setAdapter(companyAdapter);

        setupFilterActions();
    }

    // ================= FILTRAGE =================
    private void setupFilterActions() {

        btnApplyFilter.setOnClickListener(v -> {
            String name = etFilterName.getText().toString().trim().toLowerCase();
            String location = etFilterLocation.getText().toString().trim().toLowerCase();

            List<Company> filteredList = new ArrayList<>();

            for (Company company : allCompanies) {
                boolean matchName = name.isEmpty()
                        || company.getName().toLowerCase().contains(name);

                boolean matchLocation = location.isEmpty()
                        || company.getLocation().toLowerCase().contains(location);

                if (matchName && matchLocation) {
                    filteredList.add(company);
                }
            }

            if (filteredList.isEmpty()) {
                Toast.makeText(this, "Aucun résultat trouvé", Toast.LENGTH_SHORT).show();
            }

            companyAdapter.updateList(filteredList);
        });

        btnResetFilter.setOnClickListener(v -> {
            etFilterName.setText("");
            etFilterLocation.setText("");
            companyAdapter.updateList(allCompanies); // ✅ correct
        });
    }
}
