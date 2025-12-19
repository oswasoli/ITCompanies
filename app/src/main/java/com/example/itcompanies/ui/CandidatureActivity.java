package com.example.itcompanies.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.itcompanies.R;
import com.example.itcompanies.adapters.CandidatureAdapter;
import com.example.itcompanies.models.Candidature;

import java.util.ArrayList;
import java.util.List;

public class CandidatureActivity extends AppCompatActivity {

    private RecyclerView recyclerApplications;
    private CandidatureAdapter adapter;
    private List<Candidature> candidatureList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_candidature);

        recyclerApplications = findViewById(R.id.recyclerApplications);
        recyclerApplications.setLayoutManager(new LinearLayoutManager(this));

        candidatureList = new ArrayList<>();

        // 🔹 DONNÉES DE TEST (remplacer plus tard par DAO)
        candidatureList.add(createCandidature(
                "Jean Dupont",
                "Développeur Android Senior",
                "NOUVELLE",
                "15 décembre 2023"
        ));

        candidatureList.add(createCandidature(
                "Marie Martin",
                "UX/UI Designer",
                "EXAMINÉE",
                "10 décembre 2023"
        ));

        adapter = new CandidatureAdapter(candidatureList);
        recyclerApplications.setAdapter(adapter);
    }

    private Candidature createCandidature(
            String name,
            String offer,
            String status,
            String date
    ) {
        Candidature c = new Candidature();
        c.setFullName(name);
        c.setMotivation(offer);   // 👉 utilisé comme titre d’offre
        c.setStatus(status);
        c.setCreatedAt(date);
        return c;
    }
}
