package com.example.itcompanies.ui;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

import com.example.itcompanies.R;
import com.google.android.material.appbar.CollapsingToolbarLayout;

public class AdminActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private CollapsingToolbarLayout collapsingToolbarLayout;

    private CardView btnManageCompanies, btnStats;
    private View btnLogout;
    private TextView adminEmail; // ✅ EMAIL ADMIN

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        initializeViews();
        setupToolbar();
        checkAdminPermissions();
        setupClickListeners();
        setupBackPressHandler();
    }

    // 🔹 Liaison des vues
    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        collapsingToolbarLayout = findViewById(R.id.collapsingToolbarLayout);

        btnManageCompanies = findViewById(R.id.btnManageCompanies);

        btnStats = findViewById(R.id.btnStats);
        btnLogout = findViewById(R.id.btnLogout);

        adminEmail = findViewById(R.id.adminEmail); // ✅
    }

    // 🔹 Configuration Toolbar
    private void setupToolbar() {
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_menu);
        }

        toolbar.setNavigationOnClickListener(v ->
                Toast.makeText(this, "Menu Admin", Toast.LENGTH_SHORT).show()
        );
    }

    // 🔹 Vérification rôle admin + affichage email
    private void checkAdminPermissions() {
        String role = getIntent().getStringExtra("role");
        String email = getIntent().getStringExtra("email");

        if (!"admin".equals(role)) {
            Toast.makeText(
                    this,
                    "Accès refusé ! Seuls les administrateurs peuvent accéder à cette page.",
                    Toast.LENGTH_LONG
            ).show();
            finish();
            return;
        }

        // ✅ Afficher l'email admin connecté
        if (adminEmail != null && email != null && !email.isEmpty()) {
            adminEmail.setText(email);
        } else {
            adminEmail.setText("admin@itcompanies.com");
        }
    }

    // 🔹 Gestion des clics
    private void setupClickListeners() {

        btnManageCompanies.setOnClickListener(v ->
                startActivity(new Intent(this, AdminCompaniesActivity.class))
        );



        btnStats.setOnClickListener(v ->
                        Toast.makeText(this, "Fonctionnalité à venir", Toast.LENGTH_SHORT).show()
                // startActivity(new Intent(this, StatsActivity.class));
        );

        btnLogout.setOnClickListener(v -> logout());
    }

    // 🔹 Gestion bouton retour
    private void setupBackPressHandler() {
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                showExitDialog();
            }
        };
        getOnBackPressedDispatcher().addCallback(this, callback);
    }

    // 🔹 Déconnexion
    private void logout() {
        Toast.makeText(this, "Déconnexion réussie", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    // 🔹 Boîte de dialogue sortie
    private void showExitDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Confirmation")
                .setMessage("Voulez-vous quitter l'application ?")
                .setPositiveButton("Oui", (dialog, which) -> finish())
                .setNegativeButton("Non", (dialog, which) -> dialog.dismiss())
                .setNeutralButton("Déconnexion", (dialog, which) -> logout())
                .show();
    }

    private void sendEmail(String to, String subject, String message) {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:" + to));
        intent.putExtra(Intent.EXTRA_SUBJECT, subject);
        intent.putExtra(Intent.EXTRA_TEXT, message);

        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Aucune application mail trouvée", Toast.LENGTH_SHORT).show();
        }
    }

}
