package com.example.itcompanies.dao;



import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.itcompanies.database.DatabaseHelper;
import com.example.itcompanies.models.User;

public class UserDao {

    private DatabaseHelper dbHelper;

    public UserDao(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public boolean register(String email, String password, String role) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("email", email);
        cv.put("password", password);
        cv.put("role", role);

        return db.insert("users", null, cv) != -1;
    }

    public boolean login(String email, String password) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT * FROM users WHERE email=? AND password=?",
                new String[]{email, password}
        );
        boolean ok = c.getCount() > 0;
        c.close();
        return ok;
    }

    public String getRole(String email) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT role FROM users WHERE email=?",
                new String[]{email});

        String role = "user";
        if (c.moveToFirst()) role = c.getString(0);
        c.close();
        return role;
    }

    // --- Méthode pour récupérer un utilisateur par son ID ---
    public User getUserById(int userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        User user = null;

        Cursor cursor = db.rawQuery(
                "SELECT id, email, role FROM users WHERE id = ?",
                new String[]{String.valueOf(userId)}
        );

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                user = new User();
                user.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));

                user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow("email")));
                user.setRole(cursor.getString(cursor.getColumnIndexOrThrow("role")));
            }
            cursor.close();
        }

        return user;
    }
    public int getUserId(String email) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id FROM users WHERE email=?", new String[]{email});
        int userId = -1;
        if (c.moveToFirst()) {
            userId = c.getInt(0);
        }
        c.close();
        return userId;
    }

    // Dans CompanyDao.java
    public String getCompanyStatus(int ownerId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT status FROM companies WHERE ownerId = ?",
                new String[]{String.valueOf(ownerId)});
        String status = null;
        if (cursor.moveToFirst()) {
            status = cursor.getString(0);
        }
        cursor.close();
        return status;
    }



}

