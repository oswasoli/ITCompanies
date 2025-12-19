package com.example.itcompanies.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.itcompanies.R;
import com.example.itcompanies.dao.UserDao;
import com.example.itcompanies.models.User;

public class UserDashboardActivity extends AppCompatActivity {

    private TextView txtUserName, txtUserEmail;
  //  private LinearLayout cardCompanies, cardOffers, cardProfile, cardFavorites;
  private CardView cardCompanies, cardOffers, cardProfile, cardFavorites, cardApplications;

    private UserDao userDao;
    private int userId;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_dashboard);

        // Récupération des vues

        txtUserEmail = findViewById(R.id.txtUserEmail);

        cardCompanies = findViewById(R.id.cardCompanies);
        cardOffers = findViewById(R.id.cardOffers);
        cardProfile = findViewById(R.id.cardProfile);
        cardFavorites = findViewById(R.id.cardFavorites);
        cardApplications = findViewById(R.id.cardApplications);

        // DAO utilisateur
        userDao = new UserDao(this);

        // Récupérer l'userId passé depuis LoginActivity
        userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            Toast.makeText(this, "Erreur: utilisateur non trouvé", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadUserInfo();
        setupCardActions();
    }

    // Charger les infos de l'utilisateur connecté
    private void loadUserInfo() {
        currentUser = userDao.getUserById(userId);

        if (currentUser != null) {

            txtUserEmail.setText(currentUser.getEmail());

        } else {
            Toast.makeText(this, "Impossible de charger les informations utilisateur", Toast.LENGTH_SHORT).show();
        }
    }

    // Configurer les clics sur les cartes
    private void setupCardActions() {
        cardCompanies.setOnClickListener(v -> {
            Intent intent = new Intent(UserDashboardActivity.this, CompaniesListActivity.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });

        cardOffers.setOnClickListener(v -> {
            Intent intent = new Intent(UserDashboardActivity.this, AllOffersActivity.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });

        cardProfile.setOnClickListener(v -> {
            Intent intent = new Intent(UserDashboardActivity.this, UserProfileActivity.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });

        cardFavorites.setOnClickListener(v -> {
            Intent intent = new Intent(UserDashboardActivity.this, FavoritesActivity.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });

        cardApplications.setOnClickListener(v -> {
            Intent intent = new Intent(UserDashboardActivity.this, FavoritesActivity.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });
    }
}
