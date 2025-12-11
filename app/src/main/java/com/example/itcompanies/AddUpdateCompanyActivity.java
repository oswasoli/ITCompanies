package com.example.itcompanies;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.itcompanies.models.Company;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class AddUpdateCompanyActivity extends AppCompatActivity {

    TextInputEditText edtName, edtServices, edtPhone, edtWebsite, edtEmail, edtLocation;
    MaterialButton btnSave, btnPickLogo;
    ImageView imgLogo;
    TextView txtTitle;

    DatabaseHelper dbHelper;
    int id = -1;
    String logoUri;

    ActivityResultLauncher<Intent> pickImageLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_update_company);

        // Initialisation des vues
        initializeViews();

        dbHelper = new DatabaseHelper(this);

        // 🔵 Récupération des données de l'Intent
        handleIntentData();

        // 🔵 Configuration du sélecteur d'image
        setupImagePicker();

        // 🔵 Configuration du bouton Save
        setupSaveButton();
    }

    private void initializeViews() {
        edtName = findViewById(R.id.edtName);
        edtServices = findViewById(R.id.edtServices);
        edtPhone = findViewById(R.id.edtPhone);
        edtWebsite = findViewById(R.id.edtWebsite);
        edtEmail = findViewById(R.id.edtEmail);
        edtLocation = findViewById(R.id.edtLocation);
        btnPickLogo = findViewById(R.id.btnPickLogo);
        btnSave = findViewById(R.id.btnSave);
        imgLogo = findViewById(R.id.imgLogo);
        txtTitle = findViewById(R.id.txtTitle);
    }

    private void handleIntentData() {
        Intent intent = getIntent();
        if (intent.hasExtra("id")) {
            id = intent.getIntExtra("id", -1);

            edtName.setText(intent.getStringExtra("name"));
            edtServices.setText(intent.getStringExtra("services"));
            edtPhone.setText(intent.getStringExtra("phone"));
            edtWebsite.setText(intent.getStringExtra("website"));
            edtEmail.setText(intent.getStringExtra("email"));
            edtLocation.setText(intent.getStringExtra("location"));

            logoUri = intent.getStringExtra("logo");

            if (logoUri != null) {
                Uri uri = Uri.parse(logoUri);
                try {
                    getContentResolver().takePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                    );
                } catch (Exception e) {
                    e.printStackTrace();
                }
                imgLogo.setImageURI(uri);
            }

            btnSave.setText("Update Company");
            txtTitle.setText("Edit Company");
        }
    }

    private void setupImagePicker() {
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri selectedImage = result.getData().getData();
                        if (selectedImage != null) {
                            try {
                                getContentResolver().takePersistableUriPermission(
                                        selectedImage,
                                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                                );
                            } catch (Exception e) {
                                e.printStackTrace();
                            }

                            imgLogo.setImageURI(selectedImage);
                            logoUri = selectedImage.toString();
                            Toast.makeText(this, "Logo selected", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );

        btnPickLogo.setOnClickListener(v -> {
            Intent pickIntent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            pickIntent.setType("image/*");
            pickIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            pickIntent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            pickImageLauncher.launch(pickIntent);
        });
    }

    private void setupSaveButton() {
        btnSave.setOnClickListener(v -> {
            String name = edtName.getText().toString().trim();
            String services = edtServices.getText().toString().trim();
            String phone = edtPhone.getText().toString().trim();
            String website = edtWebsite.getText().toString().trim();
            String email = edtEmail.getText().toString().trim();
            String location = edtLocation.getText().toString().trim();

            if (name.isEmpty() || services.isEmpty()) {
                Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (id == -1) {
                dbHelper.insertCompany(new Company(name, logoUri, services, phone, website, email, location));
                Toast.makeText(this, "Company added successfully", Toast.LENGTH_SHORT).show();
            } else {
                dbHelper.updateCompany(new Company(id, name, logoUri, services, phone, website, email, location));
                Toast.makeText(this, "Company updated successfully", Toast.LENGTH_SHORT).show();
            }

            finish();
        });
    }
}