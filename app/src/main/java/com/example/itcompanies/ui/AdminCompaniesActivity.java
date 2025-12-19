package com.example.itcompanies.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.viewpager2.widget.ViewPager2;

import com.example.itcompanies.R;
import com.example.itcompanies.adapters.CompaniesPagerAdapter;
import com.example.itcompanies.dao.CompanyDao;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class AdminCompaniesActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private FloatingActionButton fabAddCompany;
    private TextView txtTotalCount, txtAcceptedCount, txtPendingCount;

    private CompanyDao companyDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_companies);

        initializeViews();
        setupToolbar();
        setupViewPager();
        setupStats();
        setupClickListeners();
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        tabLayout = findViewById(R.id.tabLayout);
        viewPager = findViewById(R.id.viewPager);
        fabAddCompany = findViewById(R.id.fabAddCompany);

        txtTotalCount = findViewById(R.id.txtTotalCount);
        txtAcceptedCount = findViewById(R.id.txtAcceptedCount);
        txtPendingCount = findViewById(R.id.txtPendingCount);

        companyDao = new CompanyDao(this);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_back);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupViewPager() {
        CompaniesPagerAdapter adapter = new CompaniesPagerAdapter(this);
        viewPager.setAdapter(adapter);

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case 0:
                    tab.setText("Acceptées");
                    tab.setIcon(R.drawable.ic_check_circle);
                    break;
                case 1:
                    tab.setText("En attente");
                    tab.setIcon(R.drawable.ic_pending);
                    break;
                case 2:
                    tab.setText("Rejetées");
                    tab.setIcon(R.drawable.ic_rejected);
                    break;
            }
        }).attach();
    }

    private void setupStats() {
        try {
            int total = companyDao.getCompaniesCount();
            int accepted = companyDao.getCompaniesByStatus("accepted").size();
            int pending = companyDao.getCompaniesByStatus("en attente").size();
            int rejected = companyDao.getCompaniesByStatus("rejected").size();

            txtTotalCount.setText(String.valueOf(total));
            txtAcceptedCount.setText(String.valueOf(accepted));
            txtPendingCount.setText(String.valueOf(pending));

            // Debug
            System.out.println("Statistiques - Total: " + total +
                    ", Acceptées: " + accepted +
                    ", En attente: " + pending +
                    ", Rejetées: " + rejected);

        } catch (Exception e) {
            Toast.makeText(this, "Erreur de chargement des données", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private void setupClickListeners() {
        fabAddCompany.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddUpdateCompanyActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        setupStats();

        // Rafraîchir les fragments ViewPager
        if (viewPager.getAdapter() != null) {
            viewPager.getAdapter().notifyDataSetChanged();
        }
    }
}
