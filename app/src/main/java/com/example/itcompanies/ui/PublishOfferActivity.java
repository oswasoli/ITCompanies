package com.example.itcompanies.ui;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.itcompanies.R;
import com.example.itcompanies.dao.CompanyDao;
import com.example.itcompanies.dao.OfferDao;
import com.example.itcompanies.models.Company;
import com.example.itcompanies.models.Offer;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;
/*
public class PublishOfferActivity extends AppCompatActivity {

    private OfferDao offerDao;
    private int companyId;
    private ImageView imgCompanyLogo;
    private AutoCompleteTextView actvContractType, actvExperience;
    private TextInputEditText etTitle, etLocation, etDescription, etSkills,
            etSalaryMin, etSalaryMax, etDeadline;
    private SwitchMaterial switchRemote;
    private MaterialButton btnPublish, btnCancel;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_publish_offer);

        offerDao = new OfferDao(this);
        companyId = getIntent().getIntExtra("company_id", -1);

        if (companyId == -1) {
            Toast.makeText(this, "Entreprise invalide", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupDropdowns();
        setupDatePicker();
        setupButtons();
        loadCompanyLogo();
    }
*/

public class PublishOfferActivity extends AppCompatActivity {

    private OfferDao offerDao;
    private int companyId;
    private int offerId = -1; // nouveau champ pour l'édition
    private ImageView imgCompanyLogo;
    private AutoCompleteTextView actvContractType, actvExperience;
    private TextInputEditText etTitle, etLocation, etDescription, etSkills,
            etSalaryMin, etSalaryMax, etDeadline;
    private SwitchMaterial switchRemote;
    private MaterialButton btnPublish, btnCancel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_publish_offer);

        offerDao = new OfferDao(this);
        companyId = getIntent().getIntExtra("company_id", -1);
        offerId = getIntent().getIntExtra("offerId", -1); // récupérer l'id si modification

        if (companyId == -1) {
            Toast.makeText(this, "Entreprise invalide", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupDropdowns();
        setupDatePicker();
        setupButtons();
        loadCompanyLogo();

        // Si offerId != -1 => modification
        if (offerId != -1) {
            loadOfferData();
        }
    }

    private void loadOfferData() {
        Offer offer = offerDao.getOfferById(offerId);
        if (offer != null) {
            etTitle.setText(offer.getTitle());
            etLocation.setText(offer.getLocation());
            etDescription.setText(offer.getDescription());
            etSkills.setText(offer.getSkills());
            etSalaryMin.setText(String.valueOf(offer.getSalaryMin()));
            etSalaryMax.setText(String.valueOf(offer.getSalaryMax()));
            etDeadline.setText(offer.getDeadline());
            actvContractType.setText(offer.getContractType(), false);
            actvExperience.setText(offer.getExperience(), false);
            switchRemote.setChecked(offer.isRemote());
            btnPublish.setText("Modifier l'offre"); // changer texte du bouton
        }
    }

    private void saveOffer() {
        Offer offer = (offerId != -1) ? offerDao.getOfferById(offerId) : new Offer();
        if (offer == null) offer = new Offer();

        offer.setCompanyId(companyId);
        offer.setTitle(etTitle.getText().toString());
        offer.setContractType(actvContractType.getText().toString());
        offer.setLocation(etLocation.getText().toString());
        offer.setDescription(etDescription.getText().toString());
        offer.setSkills(etSkills.getText().toString());
        offer.setSalaryMin(parseInt(etSalaryMin));
        offer.setSalaryMax(parseInt(etSalaryMax));
        offer.setExperience(actvExperience.getText().toString());
        offer.setDeadline(etDeadline.getText().toString());
        offer.setRemote(switchRemote.isChecked());
        offer.setStatus("ACTIVE");

        boolean result;
        if (offerId != -1) {
            result = offerDao.updateOffer(offer); // update si modification
        } else {
            long id = offerDao.insert(offer); // insert si nouvelle offre
            result = id != -1;
        }

        Toast.makeText(this,
                result ? "Offre enregistrée avec succès" : "Erreur lors de l'enregistrement",
                Toast.LENGTH_SHORT).show();

        if (result) {
            // Indiquer à l'activité parente que l'offre a été modifiée/ajoutée
            setResult(RESULT_OK);
            finish(); // fermer l'activité
        }
    }

    private void initViews() {
        imgCompanyLogo = findViewById(R.id.imgCompanyLogo);

        etTitle = findViewById(R.id.etJobTitle);
        etLocation = findViewById(R.id.etJobLocation);
        etDescription = findViewById(R.id.etDescription);
        etSkills = findViewById(R.id.etSkills);
        etSalaryMin = findViewById(R.id.etSalaryMin);
        etSalaryMax = findViewById(R.id.etSalaryMax);
        etDeadline = findViewById(R.id.etDeadline);

        actvContractType = findViewById(R.id.actvContractType);
        actvExperience = findViewById(R.id.actvExperience);

        switchRemote = findViewById(R.id.switchRemoteWork);

        btnPublish = findViewById(R.id.btnPublish);
        btnCancel = findViewById(R.id.btnCancel);
    }

    private void setupDropdowns() {
        String[] contracts = {"CDI", "CDD", "Stage", "Freelance"};
        actvContractType.setAdapter(
                new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, contracts)
        );

        String[] experiences = {"Débutant", "1-2 ans", "3-5 ans", "+5 ans"};
        actvExperience.setAdapter(
                new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, experiences)
        );
    }

    private void setupDatePicker() {
        etDeadline.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();

            new DatePickerDialog(this,
                    (view, year, month, day) -> {
                        String date = year + "-" + (month + 1) + "-" + day;
                        etDeadline.setText(date);
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            ).show();
        });
    }

    private void setupButtons() {

        btnCancel.setOnClickListener(v -> finish());

        btnPublish.setOnClickListener(v -> saveOffer());
    }



  /*  private void saveOffer() {

        Offer offer = new Offer();
        offer.setCompanyId(companyId);
        offer.setTitle(etTitle.getText().toString());
        offer.setContractType(actvContractType.getText().toString());
        offer.setLocation(etLocation.getText().toString());
        offer.setDescription(etDescription.getText().toString());
        offer.setSkills(etSkills.getText().toString());
        offer.setSalaryMin(parseInt(etSalaryMin));
        offer.setSalaryMax(parseInt(etSalaryMax));
        offer.setExperience(actvExperience.getText().toString());
        offer.setDeadline(etDeadline.getText().toString());
        offer.setRemote(switchRemote.isChecked());
        offer.setStatus("ACTIVE");

        long result = offerDao.insert(offer);

        Toast.makeText(this,
                result != -1 ? "Offre publiée avec succès" : "Erreur lors de la publication",
                Toast.LENGTH_SHORT).show();

        if (result != -1) finish();
    }*/

    private int parseInt(TextInputEditText et) {
        try {
            return Integer.parseInt(et.getText().toString());
        } catch (Exception e) {
            return 0;
        }
    }


    private void loadCompanyLogo() {
        CompanyDao dao = new CompanyDao(this);
        Company company = dao.getCompanyById(companyId);

        if (company != null && company.getLogo() != null) {
            Glide.with(this)
                    .load(company.getLogo())
                    .placeholder(R.drawable.placeholder)
                    .into(imgCompanyLogo);
        }
    }

}
