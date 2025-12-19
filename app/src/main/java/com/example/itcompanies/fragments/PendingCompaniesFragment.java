package com.example.itcompanies.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.itcompanies.R;
import com.example.itcompanies.adapters.CompanyTableAdapter;
import com.example.itcompanies.dao.CompanyDao;
import com.example.itcompanies.models.Company;

import java.util.ArrayList;
import java.util.List;

public class PendingCompaniesFragment extends Fragment implements CompanyTableAdapter.OnCompanyClickListener {

    private RecyclerView recyclerView;
    private CompanyTableAdapter adapter;
    private CompanyDao companyDao;
    private TextView txtEmpty;
    private List<Company> companies = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_companies_list, container, false);

        recyclerView = view.findViewById(R.id.recyclerCompanies);
        txtEmpty = view.findViewById(R.id.txtEmpty);

        // Configuration du RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setHasFixedSize(true);

        // Initialisation
        adapter = new CompanyTableAdapter(getContext(), companies);
        adapter.setOnCompanyClickListener(this);
        recyclerView.setAdapter(adapter);

        companyDao = new CompanyDao(getContext());
        loadCompanies();

        return view;
    }

    private void loadCompanies() {
        // Charger les entreprises en attente
        List<Company> pendingCompanies = companyDao.getCompaniesByStatus("en attente");

        if (pendingCompanies.isEmpty()) {
            txtEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
            txtEmpty.setText("Aucune entreprise en attente");
        } else {
            txtEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            companies.clear();
            companies.addAll(pendingCompanies);
            adapter.notifyDataSetChanged();
        }
    }

    // Gestion des clics
    @Override
    public void onCompanyClick(Company company) {
        // Dialog avec tous les détails
        showCompanyDetailsDialog(company);
    }

    @Override
    public void onApproveClick(Company company) {
        // Accepter l'entreprise
        company.setStatus("accepted");
        companyDao.update(company);
        Toast.makeText(getContext(), company.getName() + " acceptée", Toast.LENGTH_SHORT).show();
        loadCompanies(); // Recharger la liste
    }

    @Override
    public void onRejectClick(Company company) {
        // Rejeter l'entreprise
        company.setStatus("rejected");
        companyDao.update(company);
        Toast.makeText(getContext(), company.getName() + " rejetée", Toast.LENGTH_SHORT).show();
        loadCompanies(); // Recharger la liste
    }

    private void showCompanyDetailsDialog(Company company) {
        new android.app.AlertDialog.Builder(getContext())
                .setTitle("📋 " + company.getName())
                .setMessage(
                        "📧 Email : " + company.getEmail() + "\n\n" +
                                "📱 Téléphone : " + company.getPhone() + "\n\n" +
                                "🌐 Site web : " + (company.getWebsite() != null ? company.getWebsite() : "Non renseigné") + "\n\n" +
                                "📍 Localisation : " + company.getLocation() + "\n\n" +
                                "🛠 Services : " + company.getServices() + "\n\n" +
                                "📊 Statut : " + company.getStatus()
                )
                .setPositiveButton("Fermer", null)

                .show();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadCompanies();
    }
}