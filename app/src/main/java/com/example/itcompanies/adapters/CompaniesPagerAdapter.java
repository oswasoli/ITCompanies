package com.example.itcompanies.adapters;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.itcompanies.fragments.AcceptedCompaniesFragment;
import com.example.itcompanies.fragments.PendingCompaniesFragment;
import com.example.itcompanies.fragments.RejectedCompaniesFragment;

public class CompaniesPagerAdapter extends FragmentStateAdapter {

    public CompaniesPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new AcceptedCompaniesFragment();
            case 1:
                return new PendingCompaniesFragment();
            case 2:
                return new RejectedCompaniesFragment();
            default:
                return new AcceptedCompaniesFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 3; // Acceptées, En attente, Rejetées
    }
}