package com.example.itcompanies.database;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.itcompanies.models.Company;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "companies.db";
    public static final int DATABASE_VERSION = 15;

    public static final String TABLE_COMPANIES = "companies";
    public static final String TABLE_USERS = "users";

    public static final String TABLE_OFFERS = "offers";

    public static final String TABLE_CANDIDATURE = "candidatures";


    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createCompanies = "CREATE TABLE companies ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT, logo TEXT, services TEXT, phone TEXT, "
                + "website TEXT, email TEXT, location TEXT , "
                + "ownerId INTEGER, "
                + "status TEXT DEFAULT 'en attente') ";
        db.execSQL(createCompanies);

        String createUsers = "CREATE TABLE users ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "email TEXT UNIQUE, "
                + "password TEXT, "
                + "role TEXT DEFAULT 'user')";
        db.execSQL(createUsers);

        String createOffers = "CREATE TABLE offers ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "companyId INTEGER NOT NULL, "
                + "title TEXT NOT NULL, "
                + "contractType TEXT, "
                + "location TEXT, "
                + "description TEXT, "
                + "skills TEXT, "
                + "salaryMin INTEGER, "
                + "salaryMax INTEGER, "
                + "experience TEXT, "
                + "deadline TEXT, "
                + "remote INTEGER DEFAULT 0, "
                + "status TEXT DEFAULT 'ACTIVE', "
                + "FOREIGN KEY(companyId) REFERENCES companies(id)"
                + ")";
        db.execSQL(createOffers);


        String createCandidatures = "CREATE TABLE candidatures ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "userId INTEGER NOT NULL, "
                + "offerId INTEGER NOT NULL, "
                + "email TEXT, "
                + "fullName TEXT, "
                + "phone TEXT, "
                + "cvPath TEXT, "
                + "motivation TEXT, "
                + "status TEXT DEFAULT 'EN_ATTENTE', "
                + "createdAt TEXT, "
                + "FOREIGN KEY(userId) REFERENCES users(id), "
                + "FOREIGN KEY(offerId) REFERENCES offers(id)"
                + ")";
        db.execSQL(createCandidatures);



    }



    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS candidatures");
        db.execSQL("DROP TABLE IF EXISTS companies");
        db.execSQL("DROP TABLE IF EXISTS users");
        db.execSQL("DROP TABLE IF EXISTS offers");
        onCreate(db);
    }




}
