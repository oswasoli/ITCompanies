package com.example.itcompanies.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.itcompanies.R;
import com.example.itcompanies.adapters.OfferAdapter;
import com.example.itcompanies.dao.CompanyDao;
import com.example.itcompanies.dao.OfferDao;
import com.example.itcompanies.models.Company;
import com.example.itcompanies.models.Offer;

import java.util.List;

public class ManageOffersActivity extends AppCompatActivity {

    private RecyclerView rvOffersList;
    private OfferAdapter offerAdapter;
    private OfferDao offerDao;
    private List<Offer> offerList;
    private int companyId;
    private String companyLogo;
    private ImageView imgCompanyLogoHeader;

    private final ActivityResultLauncher<Intent> editOfferLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK) {
                            loadOffers();
                        }
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_offers);

        imgCompanyLogoHeader = findViewById(R.id.imgCompanyLogo);
        rvOffersList = findViewById(R.id.rvOffersList);

        offerDao = new OfferDao(this);

        companyId = getIntent().getIntExtra("company_id", -1);
        if (companyId == -1) {
            Toast.makeText(this, "Erreur: entreprise non trouvée", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        rvOffersList.setLayoutManager(new LinearLayoutManager(this));

        loadCompanyLogo();
        loadOffers();
    }

    // ===== Charger le logo entreprise =====
    private void loadCompanyLogo() {
        CompanyDao companyDao = new CompanyDao(this);
        Company company = companyDao.getCompanyById(companyId);

        companyLogo = (company != null && company.getLogo() != null)
                ? company.getLogo()
                : "";

        Glide.with(this)
                .load(!companyLogo.isEmpty() ? companyLogo : R.drawable.placeholder)
                .placeholder(R.drawable.placeholder)
                .into(imgCompanyLogoHeader);
    }

    // ===== Charger les offres =====
    private void loadOffers() {
        List<Offer> updatedOffers = offerDao.getOffersByCompanyId(companyId);

        if (offerAdapter == null) {
            offerList = updatedOffers;

            offerAdapter = new OfferAdapter(
                    this,
                    offerList,
                    OfferAdapter.MODE_COMPANY, // mode
                    new OfferAdapter.OnItemClickListener() {
                        @Override
                        public void onEditClick(Offer offer) {
                            Intent intent = new Intent(
                                    ManageOffersActivity.this,
                                    PublishOfferActivity.class
                            );
                            intent.putExtra("offerId", offer.getId());
                            intent.putExtra("company_id", companyId);
                            editOfferLauncher.launch(intent);
                        }

                        @Override
                        public void onDeleteClick(Offer offer, int position) {
                            boolean deleted = offerDao.deleteOffer(offer.getId());
                            if (deleted) {
                                offerList.remove(position);
                                offerAdapter.notifyItemRemoved(position);
                                Toast.makeText(
                                        ManageOffersActivity.this,
                                        "Offre supprimée",
                                        Toast.LENGTH_SHORT
                                ).show();
                            } else {
                                Toast.makeText(
                                        ManageOffersActivity.this,
                                        "Erreur lors de la suppression",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        }
                    },
                    null // pas d'OnItemClickUserListener pour le mode entreprise
            );


            rvOffersList.setAdapter(offerAdapter);

        } else {
            offerList.clear();
            offerList.addAll(updatedOffers);
            offerAdapter.notifyDataSetChanged();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCompanyLogo();
        loadOffers();
    }
}
