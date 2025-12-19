package com.example.itcompanies.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.itcompanies.R;
import com.example.itcompanies.dao.CandidatureDao;
import com.example.itcompanies.models.Candidature;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class ApplyOfferActivity extends AppCompatActivity {

    private TextInputEditText edtFullName, edtEmail, edtPhone, edtMotivation;
    private MaterialButton btnSubmit;

    private int userId;
    private int offerId;

    private MaterialButton btnUploadCV;
    private String cvPath = null; // chemin du CV sélectionné

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_apply_offer);

        userId = getIntent().getIntExtra("USER_ID", -1);
        offerId = getIntent().getIntExtra("OFFER_ID", -1);

        if (userId == -1 || offerId == -1) {
            Toast.makeText(this, "Erreur utilisateur ou offre", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }


        // Init views
        edtFullName = findViewById(R.id.edtFullName);
        edtEmail = findViewById(R.id.edtEmail);
        edtPhone = findViewById(R.id.edtPhone);
        edtMotivation = findViewById(R.id.edtMotivation);
        btnSubmit = findViewById(R.id.btnSubmitApplication);
        btnUploadCV = findViewById(R.id.btnUploadCV);

        // Clic pour sélectionner un CV
        btnUploadCV.setOnClickListener(v -> openFilePicker());

        btnSubmit.setOnClickListener(v -> submitApplication());
    }

    // Ouvrir le sélecteur de fichiers
    private void openFilePicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("application/pdf"); // uniquement PDF
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(Intent.createChooser(intent, "Sélectionner votre CV"), 1001);
    }

    // Récupérer le fichier sélectionné
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1001 && resultCode == RESULT_OK && data != null) {
            cvPath = data.getData().toString(); // URI du fichier
            Toast.makeText(this, "CV sélectionné", Toast.LENGTH_SHORT).show();
        }
    }

    private void submitApplication() {
        String fullName = edtFullName.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String phone = edtPhone.getText().toString().trim();
        String motivation = edtMotivation.getText().toString().trim();

        if (fullName.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir les champs obligatoires", Toast.LENGTH_SHORT).show();
            return;
        }

        Candidature application = new Candidature();
        application.setUserId(userId);
        application.setOfferId(offerId);
        application.setFullName(fullName);
        application.setEmail(email);
        application.setPhone(phone);
        application.setMotivation(motivation);

        // CV réel
        application.setCvPath(cvPath != null ? cvPath : "cv_non_defini.pdf");

        CandidatureDao applicationDao = new CandidatureDao(this);
        long id = applicationDao.insert(application);
        boolean success = id != -1;

        if (success) {
            Toast.makeText(this, "Candidature envoyée avec succès", Toast.LENGTH_LONG).show();
            finish();
        } else {
            Toast.makeText(this, "Erreur lors de l'envoi", Toast.LENGTH_SHORT).show();
        }
    }
}