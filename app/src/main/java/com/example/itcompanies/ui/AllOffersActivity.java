package com.example.itcompanies.ui;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.itcompanies.R;


import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.itcompanies.R;
import com.example.itcompanies.adapters.OfferAdapter;
import com.example.itcompanies.dao.OfferDao;
import com.example.itcompanies.dao.UserDao;
import com.example.itcompanies.models.Offer;
import com.example.itcompanies.models.User;

import java.util.List;

public class AllOffersActivity extends AppCompatActivity {

    private RecyclerView recyclerOffers;
    private TextView txtUserEmail;

    private UserDao userDao;
    private int userId;
    private User currentUser;

    private OfferDao offerDao;
    private List<Offer> offerList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_offers); // ton layout XML avec RecyclerView

        // Header user email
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

        // RecyclerView
        recyclerOffers = findViewById(R.id.recyclerOffers);
        recyclerOffers.setLayoutManager(new LinearLayoutManager(this));

        // Charger les offres
        offerDao = new OfferDao(this);
        offerList = offerDao.getAllOffersWithCompany(this); // ✅ correct// récupère toutes les offres depuis la DB

        if (offerList == null || offerList.isEmpty()) {
            Toast.makeText(this, "Aucune offre disponible", Toast.LENGTH_SHORT).show();
        } else {
            // Adapter simplifié pour consultation seule, sans Edit ni Delete
            OfferAdapter adapter = new OfferAdapter(
                    this,
                    offerList,
                    OfferAdapter.MODE_USER,
                    null, // pas d'édition/suppression
                    offer -> { // clic consulter
                        Intent intent = new Intent(this, OfferDetailActivity.class);
                        intent.putExtra("OFFER_ID", offer.getId());
                        intent.putExtra("USER_ID", userId); // ✅ passer l'ID de l'utilisateur connecté
                           // optionnel si tu passes aussi l'objet offer
                        startActivity(intent);
                    }
            );


            recyclerOffers.setAdapter(adapter);



        }
    }
}
