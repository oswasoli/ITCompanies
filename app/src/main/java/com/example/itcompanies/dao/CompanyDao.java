package com.example.itcompanies.dao;

import static com.example.itcompanies.database.DatabaseHelper.TABLE_COMPANIES;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.itcompanies.database.DatabaseHelper;
import com.example.itcompanies.models.Company;

import java.util.ArrayList;
import java.util.List;

public class CompanyDao {

    private DatabaseHelper dbHelper;

    public CompanyDao(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    // INSERT
    public long insert(Company c) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues v = new ContentValues();

        v.put("name", c.getName());
        v.put("logo", c.getLogo());
        v.put("services", c.getServices());
        v.put("phone", c.getPhone());
        v.put("website", c.getWebsite());
        v.put("email", c.getEmail());
        v.put("location", c.getLocation());
        v.put("ownerId", c.getOwnerId());
        v.put("status", c.getStatus()); // par défaut "en attente"


        return db.insert("companies", null, v);
    }

    //  UPDATE
    public boolean update(Company c) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues v = new ContentValues();

        v.put("name", c.getName());
        v.put("logo", c.getLogo());
        v.put("services", c.getServices());
        v.put("phone", c.getPhone());
        v.put("website", c.getWebsite());
        v.put("email", c.getEmail());
        v.put("location", c.getLocation());
        v.put("ownerId", c.getOwnerId());
        v.put("status", c.getStatus()); // par défaut "en attente"


        int rows = db.update(
                "companies",
                v,
                "id=?",
                new String[]{String.valueOf(c.getId())}
        );

        return rows > 0;
    }

    // GET ALL
    public List<Company> getAll() {
        List<Company> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM companies", null);
        if (cursor.moveToFirst()) {
            do {
                Company c = new Company();
                c.setId(cursor.getInt(0));
                c.setName(cursor.getString(1));
                c.setLogo(cursor.getString(2));
                c.setServices(cursor.getString(3));
                c.setPhone(cursor.getString(4));
                c.setWebsite(cursor.getString(5));
                c.setEmail(cursor.getString(6));
                c.setLocation(cursor.getString(7));
                list.add(c);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }


    public List<Company> getPendingCompanies() {
        List<Company> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM company WHERE status = ?",
                new String[]{"en attente"}
        );

        if (cursor.moveToFirst()) {
            do {
                Company c = new Company();
                c.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
                c.setName(cursor.getString(cursor.getColumnIndexOrThrow("name")));
                c.setEmail(cursor.getString(cursor.getColumnIndexOrThrow("email")));
                c.setStatus(cursor.getString(cursor.getColumnIndexOrThrow("status")));
                list.add(c);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public void updateStatus(int companyId, String status) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("status", status);

        db.update("company", values, "id = ?", new String[]{String.valueOf(companyId)});
    }


    //  DELETE
    public boolean delete(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete("companies", "id=?", new String[]{String.valueOf(id)}) > 0;
    }

    public List<Company> getAllPending() {  // pour admin
        List<Company> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM companies WHERE status='en attente'", null);

        return list;
    }

    public List<Company> getByOwner(int ownerId) {  // pour entreprise
        List<Company> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM companies WHERE ownerId=?",
                new String[]{String.valueOf(ownerId)});

        return list;
    }


    // TOTAL DES ENTREPRISES
    public int getCompaniesCount() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM companies", null);

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    // TOTAL PAR STATUS


    public List<Company> getCompaniesByStatus(String status) {
        List<Company> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM companies WHERE status = ?",
                new String[]{status}
        );

        if (cursor.moveToFirst()) {
            do {
                Company c = new Company();
                c.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
                c.setName(cursor.getString(cursor.getColumnIndexOrThrow("name")));
                c.setLogo(cursor.getString(cursor.getColumnIndexOrThrow("logo")));
                c.setServices(cursor.getString(cursor.getColumnIndexOrThrow("services")));
                c.setPhone(cursor.getString(cursor.getColumnIndexOrThrow("phone")));
                c.setWebsite(cursor.getString(cursor.getColumnIndexOrThrow("website")));
                c.setEmail(cursor.getString(cursor.getColumnIndexOrThrow("email")));
                c.setLocation(cursor.getString(cursor.getColumnIndexOrThrow("location")));
                c.setOwnerId(cursor.getInt(cursor.getColumnIndexOrThrow("ownerId")));
                c.setStatus(cursor.getString(cursor.getColumnIndexOrThrow("status")));
                list.add(c);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return list;
    }

    public Company getCompanyByOwnerId(int ownerId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM companies WHERE ownerId=?",
                new String[]{String.valueOf(ownerId)}
        );

        Company c = null;
        if (cursor.moveToFirst()) {
            c = new Company();
            c.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
            c.setName(cursor.getString(cursor.getColumnIndexOrThrow("name")));
            c.setLogo(cursor.getString(cursor.getColumnIndexOrThrow("logo")));
            c.setServices(cursor.getString(cursor.getColumnIndexOrThrow("services")));
            c.setPhone(cursor.getString(cursor.getColumnIndexOrThrow("phone")));
            c.setWebsite(cursor.getString(cursor.getColumnIndexOrThrow("website")));
            c.setEmail(cursor.getString(cursor.getColumnIndexOrThrow("email")));
            c.setLocation(cursor.getString(cursor.getColumnIndexOrThrow("location")));
            c.setOwnerId(cursor.getInt(cursor.getColumnIndexOrThrow("ownerId")));
            c.setStatus(cursor.getString(cursor.getColumnIndexOrThrow("status")));
        }
        cursor.close();
        return c;
    }


    public Company getCompanyById(int id) {
        Company company = null;
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_COMPANIES,
                null,
                "id = ?",
                new String[]{String.valueOf(id)},
                null, null, null
        );

        if (cursor != null && cursor.moveToFirst()) {
            company = new Company();
            company.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
            company.setName(cursor.getString(cursor.getColumnIndexOrThrow("name")));
            company.setServices(cursor.getString(cursor.getColumnIndexOrThrow("services")));
            company.setPhone(cursor.getString(cursor.getColumnIndexOrThrow("phone")));
            company.setWebsite(cursor.getString(cursor.getColumnIndexOrThrow("website")));
            company.setEmail(cursor.getString(cursor.getColumnIndexOrThrow("email")));
            company.setLocation(cursor.getString(cursor.getColumnIndexOrThrow("location")));
            company.setLogo(cursor.getString(cursor.getColumnIndexOrThrow("logo")));
            company.setOwnerId(cursor.getInt(cursor.getColumnIndexOrThrow("ownerId"))); // camelCase correct
            company.setStatus(cursor.getString(cursor.getColumnIndexOrThrow("status")));
            cursor.close();
        }

        db.close();
        return company;
    }


    public List<Company> getActiveCompanies() {
        List<Company> companies = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT * FROM companies WHERE status = ?";
        Cursor cursor = db.rawQuery(query, new String[]{"accepted"});

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Company company = new Company(); // 🔹 créer une nouvelle instance pour chaque ligne
                company.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
                company.setName(cursor.getString(cursor.getColumnIndexOrThrow("name")));
                company.setServices(cursor.getString(cursor.getColumnIndexOrThrow("services")));
                company.setPhone(cursor.getString(cursor.getColumnIndexOrThrow("phone")));
                company.setWebsite(cursor.getString(cursor.getColumnIndexOrThrow("website")));
                company.setEmail(cursor.getString(cursor.getColumnIndexOrThrow("email")));
                company.setLocation(cursor.getString(cursor.getColumnIndexOrThrow("location")));
                company.setLogo(cursor.getString(cursor.getColumnIndexOrThrow("logo")));

                companies.add(company); // 🔹 ajouter à la liste
            } while (cursor.moveToNext());
            cursor.close();
        }

        db.close();
        return companies;
    }


    // Compter le nombre d'offres pour une entreprise
    public int getOffersCount(int companyId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM offers WHERE companyId = ?",
                new String[]{String.valueOf(companyId)});
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    // Compter le nombre de candidatures pour les offres de cette entreprise
    public int getApplicationsCount(int companyId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM candidatures c " +
                        "JOIN offers o ON c.offerId = o.id " +
                        "WHERE o.companyId = ?",
                new String[]{String.valueOf(companyId)}
        );
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }




}