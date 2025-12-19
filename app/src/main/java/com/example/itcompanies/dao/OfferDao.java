package com.example.itcompanies.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.itcompanies.database.DatabaseHelper;
import com.example.itcompanies.models.Company;
import com.example.itcompanies.models.Offer;

import java.util.ArrayList;
import java.util.List;

public class OfferDao {

    private DatabaseHelper dbHelper;

    public OfferDao(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    // Insérer une offre
    public long insert(Offer offer) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("companyId", offer.getCompanyId());
        values.put("title", offer.getTitle());
        values.put("contractType", offer.getContractType());
        values.put("location", offer.getLocation());
        values.put("description", offer.getDescription());
        values.put("skills", offer.getSkills());
        values.put("salaryMin", offer.getSalaryMin());
        values.put("salaryMax", offer.getSalaryMax());
        values.put("experience", offer.getExperience());
        values.put("deadline", offer.getDeadline());
        values.put("remote", offer.isRemote() ? 1 : 0);
        values.put("status", offer.getStatus());

        return db.insert(DatabaseHelper.TABLE_OFFERS, null, values);
    }

    // Récupérer toutes les offres d'une entreprise (logo non inclus)
    public List<Offer> getOffersByCompanyId(int companyId) {
        List<Offer> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_OFFERS,
                null, // toutes les colonnes
                "companyId = ?",
                new String[]{String.valueOf(companyId)},
                null,
                null,
                "id DESC"
        );

        if (cursor.moveToFirst()) {
            do {
                Offer offer = new Offer();
                offer.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
                offer.setCompanyId(cursor.getInt(cursor.getColumnIndexOrThrow("companyId")));
                offer.setTitle(cursor.getString(cursor.getColumnIndexOrThrow("title")));
                offer.setContractType(cursor.getString(cursor.getColumnIndexOrThrow("contractType")));
                offer.setLocation(cursor.getString(cursor.getColumnIndexOrThrow("location")));
                offer.setDescription(cursor.getString(cursor.getColumnIndexOrThrow("description")));
                offer.setSkills(cursor.getString(cursor.getColumnIndexOrThrow("skills")));
                offer.setSalaryMin(cursor.getInt(cursor.getColumnIndexOrThrow("salaryMin")));
                offer.setSalaryMax(cursor.getInt(cursor.getColumnIndexOrThrow("salaryMax")));
                offer.setExperience(cursor.getString(cursor.getColumnIndexOrThrow("experience")));
                offer.setDeadline(cursor.getString(cursor.getColumnIndexOrThrow("deadline")));
                offer.setRemote(cursor.getInt(cursor.getColumnIndexOrThrow("remote")) == 1);
                offer.setStatus(cursor.getString(cursor.getColumnIndexOrThrow("status")));

                list.add(offer);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return list;
    }


    // Récupérer une offre par son id
    public Offer getOfferById(int offerId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_OFFERS,
                null, // toutes les colonnes
                "id = ?",
                new String[]{String.valueOf(offerId)},
                null,
                null,
                null
        );

        Offer offer = null;
        if (cursor.moveToFirst()) {
            offer = new Offer();
            offer.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
            offer.setCompanyId(cursor.getInt(cursor.getColumnIndexOrThrow("companyId")));
            offer.setTitle(cursor.getString(cursor.getColumnIndexOrThrow("title")));
            offer.setContractType(cursor.getString(cursor.getColumnIndexOrThrow("contractType")));
            offer.setLocation(cursor.getString(cursor.getColumnIndexOrThrow("location")));
            offer.setDescription(cursor.getString(cursor.getColumnIndexOrThrow("description")));
            offer.setSkills(cursor.getString(cursor.getColumnIndexOrThrow("skills")));
            offer.setSalaryMin(cursor.getInt(cursor.getColumnIndexOrThrow("salaryMin")));
            offer.setSalaryMax(cursor.getInt(cursor.getColumnIndexOrThrow("salaryMax")));
            offer.setExperience(cursor.getString(cursor.getColumnIndexOrThrow("experience")));
            offer.setDeadline(cursor.getString(cursor.getColumnIndexOrThrow("deadline")));
            offer.setRemote(cursor.getInt(cursor.getColumnIndexOrThrow("remote")) == 1);
            offer.setStatus(cursor.getString(cursor.getColumnIndexOrThrow("status")));
        }

        cursor.close();
        return offer;
    }


    public boolean updateOffer(Offer offer) {
        // Utiliser le dbHelper existant, pas de nouveau contexte
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("title", offer.getTitle());
        values.put("contractType", offer.getContractType());
        values.put("location", offer.getLocation());
        values.put("description", offer.getDescription());
        values.put("skills", offer.getSkills());
        values.put("salaryMin", offer.getSalaryMin());
        values.put("salaryMax", offer.getSalaryMax());
        values.put("experience", offer.getExperience());
        values.put("deadline", offer.getDeadline());
        values.put("remote", offer.isRemote() ? 1 : 0);
        values.put("status", offer.getStatus());

        int rows = db.update(DatabaseHelper.TABLE_OFFERS, values, "id=?", new String[]{String.valueOf(offer.getId())});
        db.close();
        return rows > 0;
    }


    // Supprimer une offre
    public boolean deleteOffer(int offerId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(DatabaseHelper.TABLE_OFFERS, "id = ?", new String[]{String.valueOf(offerId)}) > 0;
    }


   /* public List<Offer> getAllOffers() {
        List<Offer> offers = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // Récupérer toutes les colonnes de la table offers
        Cursor cursor = db.query(
                DatabaseHelper.TABLE_OFFERS,
                null, // toutes les colonnes
                null,
                null,
                null,
                null,
                "id DESC"
        );

        if (cursor.moveToFirst()) {
            do {
                Offer offer = new Offer();
                offer.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
                offer.setCompanyId(cursor.getInt(cursor.getColumnIndexOrThrow("companyId")));
                offer.setTitle(cursor.getString(cursor.getColumnIndexOrThrow("title")));
                offer.setContractType(cursor.getString(cursor.getColumnIndexOrThrow("contractType")));
                offer.setLocation(cursor.getString(cursor.getColumnIndexOrThrow("location")));
                offer.setDescription(cursor.getString(cursor.getColumnIndexOrThrow("description")));
                offer.setSkills(cursor.getString(cursor.getColumnIndexOrThrow("skills")));
                offer.setSalaryMin(cursor.getInt(cursor.getColumnIndexOrThrow("salaryMin")));
                offer.setSalaryMax(cursor.getInt(cursor.getColumnIndexOrThrow("salaryMax")));
                offer.setExperience(cursor.getString(cursor.getColumnIndexOrThrow("experience")));
                offer.setDeadline(cursor.getString(cursor.getColumnIndexOrThrow("deadline")));
                offer.setRemote(cursor.getInt(cursor.getColumnIndexOrThrow("remote")) == 1);
                offer.setStatus(cursor.getString(cursor.getColumnIndexOrThrow("status")));

                offers.add(offer);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return offers;
    }*/







    public List<Offer> getAllOffers() {
        List<Offer> offers = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query =
                "SELECT o.*, c.name AS companyName, c.logo AS companyLogo " +
                        "FROM offers o " +
                        "JOIN companies c ON o.companyId = c.id " +
                        "WHERE c.status = 'ACTIVE' " +
                        "ORDER BY o.id DESC";

        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                Offer offer = new Offer();

                offer.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
                offer.setCompanyId(cursor.getInt(cursor.getColumnIndexOrThrow("companyId")));
                offer.setTitle(cursor.getString(cursor.getColumnIndexOrThrow("title")));
                offer.setContractType(cursor.getString(cursor.getColumnIndexOrThrow("contractType")));
                offer.setLocation(cursor.getString(cursor.getColumnIndexOrThrow("location")));
                offer.setDescription(cursor.getString(cursor.getColumnIndexOrThrow("description")));
                offer.setSkills(cursor.getString(cursor.getColumnIndexOrThrow("skills")));
                offer.setSalaryMin(cursor.getInt(cursor.getColumnIndexOrThrow("salaryMin")));
                offer.setSalaryMax(cursor.getInt(cursor.getColumnIndexOrThrow("salaryMax")));
                offer.setExperience(cursor.getString(cursor.getColumnIndexOrThrow("experience")));
                offer.setDeadline(cursor.getString(cursor.getColumnIndexOrThrow("deadline")));
                offer.setRemote(cursor.getInt(cursor.getColumnIndexOrThrow("remote")) == 1);
                offer.setStatus(cursor.getString(cursor.getColumnIndexOrThrow("status")));

                // ✅ ENTREPRISE
                offer.setCompanyName(cursor.getString(cursor.getColumnIndexOrThrow("companyName")));
                offer.setCompanyLogo(cursor.getString(cursor.getColumnIndexOrThrow("companyLogo")));

                offers.add(offer);

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return offers;
    }



    public List<Offer> getAllOffersWithCompany(Context context) {
            CompanyDao companyDao = new CompanyDao(context);
        List<Offer> offers = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // Récupérer toutes les offres
        Cursor cursor = db.query(DatabaseHelper.TABLE_OFFERS,
                null, null, null, null, null, "id DESC");


        if (cursor.moveToFirst()) {
            do {
                Offer offer = new Offer();
                offer.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
                offer.setCompanyId(cursor.getInt(cursor.getColumnIndexOrThrow("companyId")));
                offer.setTitle(cursor.getString(cursor.getColumnIndexOrThrow("title")));
                offer.setContractType(cursor.getString(cursor.getColumnIndexOrThrow("contractType")));
                offer.setLocation(cursor.getString(cursor.getColumnIndexOrThrow("location")));
                offer.setDescription(cursor.getString(cursor.getColumnIndexOrThrow("description")));
                offer.setSkills(cursor.getString(cursor.getColumnIndexOrThrow("skills")));
                offer.setSalaryMin(cursor.getInt(cursor.getColumnIndexOrThrow("salaryMin")));
                offer.setSalaryMax(cursor.getInt(cursor.getColumnIndexOrThrow("salaryMax")));
                offer.setExperience(cursor.getString(cursor.getColumnIndexOrThrow("experience")));
                offer.setDeadline(cursor.getString(cursor.getColumnIndexOrThrow("deadline")));
                offer.setRemote(cursor.getInt(cursor.getColumnIndexOrThrow("remote")) == 1);
                offer.setStatus(cursor.getString(cursor.getColumnIndexOrThrow("status")));

                // Récupérer infos de l'entreprise
                Company company = companyDao.getCompanyById(offer.getCompanyId());
                if (company != null) {
                    offer.setCompanyName(company.getName());
                    offer.setCompanyLogo(company.getLogo());
                }

                offers.add(offer);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return offers;
    }



}
