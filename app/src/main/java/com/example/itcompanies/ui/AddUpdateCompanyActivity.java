package com.example.itcompanies.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.itcompanies.R;
import com.example.itcompanies.dao.CompanyDao;
import com.example.itcompanies.dao.UserDao;
import com.example.itcompanies.models.Company;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class AddUpdateCompanyActivity extends AppCompatActivity {

    private TextInputEditText edtName, edtServices, edtPhone, edtWebsite, edtEmail, edtLocation;
    private MaterialButton btnSave, btnPickLogo;
    private ImageView imgLogo;
    private TextView txtTitle;

    private CompanyDao companyDao;
    private UserDao userDao;

    private int id = -1;
    private String logoUri;
    private int ownerId = -1; // id de l'utilisateur
    private String status = "en attente"; // statut par défaut

    private ActivityResultLauncher<Intent> pickImageLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_update_company);

        initializeViews();

        companyDao = new CompanyDao(this);
        userDao = new UserDao(this);

        handleIntentData();
        setupImagePicker();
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

        // Récupérer l'utilisateur propriétaire si passé depuis login/register
        String userEmail = intent.getStringExtra("userEmail");
        if (userEmail != null && !userEmail.isEmpty()) {
            ownerId = userDao.getUserId(userEmail); // doit renvoyer le bon id
        }


        if (intent.hasExtra("id")) {
            id = intent.getIntExtra("id", -1);

            edtName.setText(intent.getStringExtra("name"));
            edtServices.setText(intent.getStringExtra("services"));
            edtPhone.setText(intent.getStringExtra("phone"));
            edtWebsite.setText(intent.getStringExtra("website"));
            edtEmail.setText(intent.getStringExtra("email"));
            edtLocation.setText(intent.getStringExtra("location"));

            logoUri = intent.getStringExtra("logo");
            status = intent.getStringExtra("status");

            if (logoUri != null && !logoUri.isEmpty()) {
                Uri uri = Uri.parse(logoUri);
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
            pickIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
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

            Company company = new Company();
            company.setName(name);
            company.setLogo(logoUri);
            company.setServices(services);
            company.setPhone(phone);
            company.setWebsite(website);
            company.setEmail(email);
            company.setLocation(location);

            // Si c'est une nouvelle entreprise, utiliser ownerId
            // Sinon, récupérer ownerId depuis la DB pour ne pas écraser
            if (id == -1) {
                company.setOwnerId(ownerId);
                company.setStatus(status); // "en attente"
                companyDao.insert(company);
                Toast.makeText(this, "Company added successfully. Waiting for admin approval.", Toast.LENGTH_LONG).show();
            } else {
                company.setId(id);

                // Récupérer l'entreprise actuelle pour conserver ownerId
                Company existingCompany = companyDao.getCompanyById(id);
                if (existingCompany != null) {
                    company.setOwnerId(existingCompany.getOwnerId());
                    company.setStatus(existingCompany.getStatus()); // garder le statut existant
                }

                companyDao.update(company);
                Toast.makeText(this, "Company updated successfully", Toast.LENGTH_SHORT).show();
            }

            finish();
        });
    }

}
