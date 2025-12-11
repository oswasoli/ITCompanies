package com.example.itcompanies;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.itcompanies.models.Company;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "companies.db";
    private static final int DATABASE_VERSION = 4; // incrémenter si tu modifies la DB

    public static final String TABLE_COMPANIES = "companies";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_LOGO = "logo";
    public static final String COLUMN_SERVICES = "services";
    public static final String COLUMN_PHONE = "phone";
    public static final String COLUMN_WEBSITE = "website";
    public static final String COLUMN_EMAIL = "email";
    public static final String COLUMN_LOCATION = "location";

    public static final String TABLE_USERS = "users";
    public static final String COLUMN_USER_ID = "id";
    public static final String COLUMN_USER_EMAIL = "email";
    public static final String COLUMN_USER_PASSWORD = "password";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Table Companies
        String createCompanies = "CREATE TABLE " + TABLE_COMPANIES + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_NAME + " TEXT, "
                + COLUMN_LOGO + " TEXT, "
                + COLUMN_SERVICES + " TEXT, "
                + COLUMN_PHONE + " TEXT, "
                + COLUMN_WEBSITE + " TEXT, "
                + COLUMN_EMAIL + " TEXT, "
                + COLUMN_LOCATION + " TEXT"
                + ")";
        db.execSQL(createCompanies);

        // Table Users
        String createUsers = "CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_USER_EMAIL + " TEXT UNIQUE, "
                + COLUMN_USER_PASSWORD + " TEXT"
                + ")";
        db.execSQL(createUsers);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COMPANIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // ------------------- Companies -------------------
    public long insertCompany(Company company) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, company.getName());
        values.put(COLUMN_LOGO, company.getLogo());
        values.put(COLUMN_SERVICES, company.getServices());
        values.put(COLUMN_PHONE, company.getPhone());
        values.put(COLUMN_WEBSITE, company.getWebsite());
        values.put(COLUMN_EMAIL, company.getEmail());
        values.put(COLUMN_LOCATION, company.getLocation());
        return db.insert(TABLE_COMPANIES, null, values);
    }

    public void updateCompany(Company company) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, company.getName());
        values.put(COLUMN_LOGO, company.getLogo());
        values.put(COLUMN_SERVICES, company.getServices());
        values.put(COLUMN_PHONE, company.getPhone());
        values.put(COLUMN_WEBSITE, company.getWebsite());
        values.put(COLUMN_EMAIL, company.getEmail());
        values.put(COLUMN_LOCATION, company.getLocation());
        db.update(TABLE_COMPANIES, values, COLUMN_ID + "=?", new String[]{String.valueOf(company.getId())});
        db.close();
    }

    public boolean deleteCompany(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_COMPANIES, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }

    public List<Company> getAllCompanies() {
        List<Company> companies = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_COMPANIES, null);
        if (cursor.moveToFirst()) {
            do {
                Company c = new Company();
                c.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                c.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)));
                c.setLogo(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOGO)));
                c.setServices(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SERVICES)));
                c.setPhone(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE)));
                c.setWebsite(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_WEBSITE)));
                c.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)));
                c.setLocation(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION)));
                companies.add(c);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return companies;
    }

    public Company getCompanyById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_COMPANIES + " WHERE id=?", new String[]{String.valueOf(id)});
        if (cursor != null && cursor.moveToFirst()) {
            Company c = new Company();
            c.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
            c.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)));
            c.setLogo(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOGO)));
            c.setServices(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SERVICES)));
            c.setPhone(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE)));
            c.setWebsite(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_WEBSITE)));
            c.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)));
            c.setLocation(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION)));
            cursor.close();
            return c;
        }
        return null;
    }

    // ------------------- Users -------------------
    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes());
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                String hexStr = Integer.toHexString(0xff & b);
                if (hexStr.length() == 1) hex.append('0');
                hex.append(hexStr);
            }
            return hex.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean addUser(String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_USER_EMAIL, email);
        cv.put(COLUMN_USER_PASSWORD, hashPassword(password));
        long result = db.insert(TABLE_USERS, null, cv);
        db.close();
        return result != -1;
    }

    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String hashed = hashPassword(password);
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE email=? AND password=?", new String[]{email, hashed});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }
}
