package com.example.itcompanies.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.example.itcompanies.R;
import com.example.itcompanies.dao.OfferDao;
import com.example.itcompanies.dao.UserDao;
import com.example.itcompanies.models.Offer;
import com.google.android.material.button.MaterialButton;

import com.google.android.flexbox.FlexboxLayout;



public class OfferDetailActivity extends AppCompatActivity {


    private TextView txtOfferTitle, txtCompanyName, txtOfferDescription;
    private TextView txtContractType, txtJobLocation, txtExperience;
    private TextView txtSalary, txtDeadline, txtRemoteWork;
    private FlexboxLayout layoutSkills;
    private MaterialButton btnApply;

    private Offer offer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_offer_detail);




        // Initialiser les vues
        btnApply = findViewById(R.id.btnApply);

// Ajouter le listener après avoir initialisé la vue
        btnApply.setOnClickListener(v -> {
            UserDao userDao = new UserDao(this);

            // Récupérer l'utilisateur connecté
            int userId = getIntent().getIntExtra("USER_ID", -1); // ou depuis SharedPreferences si tu les stockes
            int offerId = offer != null ? offer.getId() : -1;   // l'offre affichée

            if (userId == -1 || offerId == -1) {
                Toast.makeText(this, "Erreur utilisateur ou offre", Toast.LENGTH_SHORT).show();
                return;
            }

            // Vérifier si l'utilisateur existe via le DAO
            if (userDao.getUserById(userId) == null) {
                Toast.makeText(this, "Utilisateur non trouvé", Toast.LENGTH_SHORT).show();
                return;
            }

            // Ouvrir ApplyOfferActivity
            Intent intent = new Intent(this, ApplyOfferActivity.class);
            intent.putExtra("USER_ID", userId);
            intent.putExtra("OFFER_ID", offerId);
            startActivity(intent);
        });


        // ===== Récupérer l'objet Offer passé depuis AllOffersActivity =====
        offer = (Offer) getIntent().getSerializableExtra("offer");
        int offerId = getIntent().getIntExtra("OFFER_ID", -1);
        if (offerId == -1) {
            Toast.makeText(this, "Aucune offre à afficher", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

// récupérer l'objet depuis la base de données
        OfferDao offerDao = new OfferDao(this);
        offer = offerDao.getOfferById(offerId);

        if (offer == null) {
            Toast.makeText(this, "Aucune offre à afficher", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }


        // ===== Initialiser les vues =====

        txtOfferTitle = findViewById(R.id.txtOfferTitle);
        txtCompanyName = findViewById(R.id.txtCompanyName);
        txtOfferDescription = findViewById(R.id.txtOfferDescription);

        txtContractType = findViewById(R.id.txtContractType);
        txtJobLocation = findViewById(R.id.txtJobLocation);
        txtExperience = findViewById(R.id.txtExperience);

        txtSalary = findViewById(R.id.txtSalary);
        txtDeadline = findViewById(R.id.txtDeadline);
        txtRemoteWork = findViewById(R.id.txtRemoteWork);


        layoutSkills = findViewById(R.id.layoutSkills);
        btnApply = findViewById(R.id.btnApply);

        // ===== Remplir les données =====
        txtOfferTitle.setText(offer.getTitle());
        txtCompanyName.setText(offer.getCompanyName());
        txtOfferDescription.setText(offer.getDescription());
        txtContractType.setText(offer.getContractType());
        txtJobLocation.setText(offer.getLocation());
        txtExperience.setText(offer.getExperience());

        txtSalary.setText(offer.getSalaryMin() + " - " + offer.getSalaryMax() + " DTN / an");
        txtDeadline.setText(offer.getDeadline());
        txtRemoteWork.setText(offer.isRemote() ? "Télétravail possible" : "Télétravail non disponible");




        // ===== Ajouter les compétences dynamiquement =====
        layoutSkills.removeAllViews();
        if (offer.getSkills() != null && !offer.getSkills().isEmpty()) {
            String[] skills = offer.getSkills().split(","); // si les compétences sont séparées par des virgules
            for (String skill : skills) {
                TextView skillView = new TextView(this);
                skillView.setText(skill.trim());
                skillView.setTextColor(getResources().getColor(R.color.primary_text));
                skillView.setBackgroundResource(R.drawable.stats_card_blue);
                skillView.setPadding(16, 8, 16, 8);

                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                params.setMargins(0, 0, 16, 16);
                skillView.setLayoutParams(params);

                layoutSkills.addView(skillView);
            }
        }



        // ===== Gestion EdgeToEdge si nécessaire =====
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content),
                (v, insets) -> {
                    WindowInsetsCompat systemBars = insets;
                    v.setPadding(
                            systemBars.getInsets(WindowInsetsCompat.Type.systemBars()).left,
                            systemBars.getInsets(WindowInsetsCompat.Type.systemBars()).top,
                            systemBars.getInsets(WindowInsetsCompat.Type.systemBars()).right,
                            systemBars.getInsets(WindowInsetsCompat.Type.systemBars()).bottom
                    );
                    return insets;
                });
    }
}
