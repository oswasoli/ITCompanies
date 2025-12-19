package com.example.itcompanies.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

import com.bumptech.glide.Glide;
import com.example.itcompanies.R;
import com.example.itcompanies.dao.CompanyDao;
import com.example.itcompanies.models.Company;
import com.google.android.material.button.MaterialButton;

public class CompanyDashboardActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TextView txtCompanyName, txtCompanyEmail, txtCompanyPhone, txtCompanyLocation;
    private TextView txtOffersCount, txtApplicationsCount, txtMessagesCount, txtRating;
    private CardView cardMyOffers, cardAddOffer, cardProfile;
    private MaterialButton btnLogout;
    private ImageView imgCompanyLogo;

    private CompanyDao companyDao;
    private Company currentCompany;

    private String currentUserEmail;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_company_dashboard);
        currentUserEmail = getIntent().getStringExtra("USER_EMAIL");

        initializeViews();
        setupToolbar();
        loadCompanyData();
        setupClickListeners();
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbarCompany);

        // Informations entreprise
        txtCompanyName = findViewById(R.id.txtCompanyName);
        txtCompanyEmail = findViewById(R.id.txtCompanyEmail);
        txtCompanyPhone = findViewById(R.id.txtCompanyPhone);
        txtCompanyLocation = findViewById(R.id.txtCompanyLocation);
        imgCompanyLogo = findViewById(R.id.imgCompanyLogo);

        // Statistiques
        txtOffersCount = findViewById(R.id.txtOffersCount);
        txtApplicationsCount = findViewById(R.id.txtApplicationsCount);
        txtMessagesCount = findViewById(R.id.txtMessagesCount);
        txtRating = findViewById(R.id.txtRating);

        // Actions
        cardMyOffers = findViewById(R.id.cardMyOffers);
        cardAddOffer = findViewById(R.id.cardAddOffer);
        cardProfile = findViewById(R.id.cardProfile);
        btnLogout = findViewById(R.id.btnLogout);

        companyDao = new CompanyDao(this);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void loadCompanyData() {
        int userId = getIntent().getIntExtra("USER_ID", -1);

        if (userId == -1) {
            Toast.makeText(this, "Erreur session", Toast.LENGTH_SHORT).show();
            return;
        }

        currentCompany = companyDao.getCompanyByOwnerId(userId);

        if (currentCompany == null) {
            Toast.makeText(this, "Aucune entreprise associée", Toast.LENGTH_SHORT).show();
            return;
        }

        txtCompanyName.setText(currentCompany.getName());
        txtCompanyEmail.setText(currentCompany.getEmail());
        txtCompanyPhone.setText(currentCompany.getPhone());
        txtCompanyLocation.setText(currentCompany.getLocation());

        if (currentCompany.getLogo() != null && !currentCompany.getLogo().isEmpty()) {
            Glide.with(this)
                    .load(currentCompany.getLogo())
                    .placeholder(R.drawable.placeholder)
                    .into(imgCompanyLogo);
        }

        loadStatistics();
    }


    private void setupClickListeners() {
        // Déconnexion
        btnLogout.setOnClickListener(v -> logout());

        cardProfile.setOnClickListener(v -> {
            if (currentCompany != null) {
                Intent intent = new Intent(this, AddUpdateCompanyActivity.class);
                // Passer les données actuelles pour pré-remplir le formulaire
                intent.putExtra("id", currentCompany.getId());
                intent.putExtra("name", currentCompany.getName());
                intent.putExtra("services", currentCompany.getServices());
                intent.putExtra("phone", currentCompany.getPhone());
                intent.putExtra("website", currentCompany.getWebsite());
                intent.putExtra("email", currentCompany.getEmail());
                intent.putExtra("location", currentCompany.getLocation());
                intent.putExtra("logo", currentCompany.getLogo());
                intent.putExtra("status", currentCompany.getStatus());
                intent.putExtra("userEmail", currentUserEmail); // email réel connecté

                startActivity(intent);
            }
        });

        // ✅ Publier une offre
        cardAddOffer.setOnClickListener(v -> {
            if (currentCompany != null) {
                Intent intent = new Intent(this, PublishOfferActivity.class);
                intent.putExtra("company_id", currentCompany.getId());
                intent.putExtra("company_name", currentCompany.getName());
                startActivity(intent);
            } else {
                Toast.makeText(this, "Entreprise non chargée", Toast.LENGTH_SHORT).show();
            }
        });

        // ✅ Afficher les offres publiées
        cardMyOffers.setOnClickListener(v -> {
            if (currentCompany != null) {
                Intent intent = new Intent(this, ManageOffersActivity.class);
                intent.putExtra("company_id", currentCompany.getId()); // Pour filtrer les offres par entreprise
                startActivity(intent);
            } else {
                Toast.makeText(this, "Entreprise non chargée", Toast.LENGTH_SHORT).show();
            }
        });

    }



    private int getCompanyIdFromSession() {
        // Exemple: récupérer depuis SharedPreferences
        // return getSharedPreferences("session", MODE_PRIVATE).getInt("company_id", -1);
        return 1; // Temporaire
    }



    private void loadStatistics() {
        if (currentCompany == null) return;

        int companyId = currentCompany.getId();
        int offersCount = companyDao.getOffersCount(companyId);
        int applicationsCount = companyDao.getApplicationsCount(companyId);

        txtOffersCount.setText(String.valueOf(offersCount));
        txtApplicationsCount.setText(String.valueOf(applicationsCount));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            loadCompanyData(); // recharge les infos depuis la DB
        }
    }


    private void logout() {
        Toast.makeText(this, "Déconnexion réussie", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCompanyData();
    }
}
