package com.example.itcompanies.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.itcompanies.R;
import com.example.itcompanies.adapters.ServiceAdapter;
import com.example.itcompanies.dao.CompanyDao;
import com.example.itcompanies.dao.UserDao;
import com.example.itcompanies.database.DatabaseHelper;
import com.example.itcompanies.models.Company;
import com.example.itcompanies.models.User;
import com.google.android.material.button.MaterialButton;

import java.util.Arrays;
import java.util.List;

public class DetailActivity extends AppCompatActivity {

    private ImageView imgLogo;
    private TextView txtCompanyName;
    private RecyclerView recyclerServices;
    private ImageView imgWeb, imgPhone, imgMail, imgLocation;
    private MaterialButton  btnSubmitRating;
    private RatingBar ratingBar;

    private Company selectedCompany;
    private DatabaseHelper dbHelper;
    private UserDao userDao;
    private int userId;
    private User currentUser;

    private TextView txtUserEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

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
        initializeViews();
        setupDatabase();
        loadCompanyData();
        setupClickListeners();
        setupRatingBar();
    }

    private void initializeViews() {
        // Logo et nom
        imgLogo = findViewById(R.id.logo);
        txtCompanyName = findViewById(R.id.company_name);

        // Services RecyclerView
        recyclerServices = findViewById(R.id.services_list);
        recyclerServices.setLayoutManager(new LinearLayoutManager(this));
        recyclerServices.setHasFixedSize(true);

        // Contacts
        imgWeb = findViewById(R.id.web);
        imgPhone = findViewById(R.id.phone);
        imgMail = findViewById(R.id.mail);
        imgLocation = findViewById(R.id.location);

        // Boutons

        btnSubmitRating = findViewById(R.id.btnSubmitRating);

        // Rating
        ratingBar = findViewById(R.id.ratingBar);
    }

    private void setupDatabase() {
        dbHelper = new DatabaseHelper(this);
    }

    private void loadCompanyData() {
        int companyId = getIntent().getIntExtra("COMPANY_ID", -1);

        if (companyId == -1) {
            Toast.makeText(this, "Company not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        CompanyDao companyDao = new CompanyDao(this);
        selectedCompany = companyDao.getCompanyById(companyId); // ✅ PAS de variable locale

        if (selectedCompany == null) {
            Toast.makeText(this, "Company not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        displayCompanyData();
    }


    private void displayCompanyData() {

        // Logo
        if (selectedCompany.getLogo() != null && !selectedCompany.getLogo().isEmpty()) {
            Glide.with(this)
                    .load(selectedCompany.getLogo())
                    .placeholder(R.drawable.placeholder)
                    .into(imgLogo);
        } else {
            imgLogo.setImageResource(R.drawable.placeholder);
        }

        // Nom
        txtCompanyName.setText(selectedCompany.getName());

        // Services
        if (selectedCompany.getServices() != null && !selectedCompany.getServices().isEmpty()) {
            List<String> servicesList =
                    Arrays.asList(selectedCompany.getServices().split(","));
            recyclerServices.setAdapter(new ServiceAdapter(servicesList));
        }
    }


    private void setupClickListeners() {
        // Website
        imgWeb.setOnClickListener(v -> {
            String website = selectedCompany.getWebsite();
            if (website != null && !website.isEmpty()) {
                if (!website.startsWith("http")) {
                    website = "https://" + website;
                }
                openUrl(website);
            } else {
                showMessage("Website not available");
            }
        });

        // Phone
        imgPhone.setOnClickListener(v -> {
            String phone = selectedCompany.getPhone();
            if (phone != null && !phone.isEmpty()) {
                dialPhone(phone);
            } else {
                showMessage("Phone number not available");
            }
        });

        // Email
        imgMail.setOnClickListener(v -> {
            String email = selectedCompany.getEmail();
            if (email != null && !email.isEmpty()) {
                openEmailDialog(email);
            } else {
                showMessage("Email not available");
            }
        });

        // Location
        imgLocation.setOnClickListener(v -> {
            String location = selectedCompany.getLocation();
            if (location != null && !location.isEmpty()) {
                openMap(location);
            } else {
                showMessage("Location not available");
            }
        });



        // Submit Rating
        btnSubmitRating.setOnClickListener(v -> {
            float rating = ratingBar.getRating();
            if (rating > 0) {
                saveRating(rating);
                showMessage("Thank you for your " + rating + " star rating!");
            } else {
                showMessage("Please select a rating");
            }
        });
    }

    private void setupRatingBar() {
        ratingBar.setOnRatingBarChangeListener((ratingBar, rating, fromUser) -> {
            if (fromUser) {
                showRatingConfirmation(rating);
            }
        });
    }

    private void openUrl(String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        } catch (Exception e) {
            showMessage("Cannot open website");
        }
    }

    private void dialPhone(String phoneNumber) {
        try {
            Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phoneNumber));
            startActivity(intent);
        } catch (Exception e) {
            showMessage("Cannot make phone call");
        }
    }

    private void openEmailDialog(String email) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Send Email to " + selectedCompany.getName());

        // Create input layout
        androidx.appcompat.widget.LinearLayoutCompat layout =
                new androidx.appcompat.widget.LinearLayoutCompat(this);
        layout.setOrientation(androidx.appcompat.widget.LinearLayoutCompat.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        androidx.appcompat.widget.AppCompatEditText subjectInput =
                new androidx.appcompat.widget.AppCompatEditText(this);
        subjectInput.setHint("Subject");
        subjectInput.setPadding(20, 20, 20, 20);
        layout.addView(subjectInput);

        androidx.appcompat.widget.AppCompatEditText messageInput =
                new androidx.appcompat.widget.AppCompatEditText(this);
        messageInput.setHint("Message");
        messageInput.setPadding(20, 20, 20, 20);
        layout.addView(messageInput);

        builder.setView(layout);

        builder.setPositiveButton("Send", (dialog, which) -> {
            String subject = subjectInput.getText().toString().trim();
            String message = messageInput.getText().toString().trim();

            if (subject.isEmpty() || message.isEmpty()) {
                showMessage("Please fill all fields");
                return;
            }

            sendEmail(email, subject, message);
            ratingBar.setVisibility(RatingBar.VISIBLE);
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void sendEmail(String email, String subject, String message) {
        Intent emailIntent = new Intent(Intent.ACTION_SEND);
        emailIntent.setType("message/rfc822");
        emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{email});
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
        emailIntent.putExtra(Intent.EXTRA_TEXT, message);

        try {
            startActivity(Intent.createChooser(emailIntent, "Choose email app:"));
        } catch (Exception e) {
            showMessage("No email app installed");
        }
    }

    private void openMap(String location) {
        try {
            String query = Uri.encode(location);
            Uri uri = Uri.parse("geo:0,0?q=" + query);
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, uri);
            mapIntent.setPackage("com.google.android.apps.maps");

            if (mapIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(mapIntent);
            } else {
                // Fallback to browser
                String url = "https://www.google.com/maps/search/?api=1&query=" + query;
                openUrl(url);
            }
        } catch (Exception e) {
            showMessage("Cannot open map");
        }
    }

    private void showRatingConfirmation(float rating) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Confirm Rating");
        builder.setMessage("Submit " + rating + " star rating for " + selectedCompany.getName() + "?");

        builder.setPositiveButton("Submit", (dialog, which) -> {
            saveRating(rating);
            showMessage("Rating submitted: " + rating + " stars");
        });

        builder.setNegativeButton("Change", (dialog, which) -> {
            ratingBar.setRating(0);
        });

        builder.setNeutralButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void saveRating(float rating) {
        // Save to SharedPreferences
        android.content.SharedPreferences prefs =
                getSharedPreferences("CompanyRatings", MODE_PRIVATE);
        android.content.SharedPreferences.Editor editor = prefs.edit();
        editor.putFloat(selectedCompany.getName(), rating);
        editor.apply();

        // Save to database if you have a rating column
        // dbHelper.updateCompanyRating(selectedCompany.getId(), rating);
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}