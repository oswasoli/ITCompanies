package com.example.itcompanies.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.itcompanies.database.DatabaseHelper;
import com.example.itcompanies.models.Candidature;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CandidatureDao {

    private SQLiteDatabase db;

    public CandidatureDao(Context context) {
        DatabaseHelper helper = new DatabaseHelper(context);
        db = helper.getWritableDatabase();
    }

    // Ajouter une candidature
    public long insert(Candidature c) {
        ContentValues values = new ContentValues();
        values.put("userId", c.getUserId());
        values.put("offerId", c.getOfferId());
        values.put("email", c.getEmail());
        values.put("fullName", c.getFullName());
        values.put("phone", c.getPhone());
        values.put("cvPath", c.getCvPath());
        values.put("motivation", c.getMotivation());
        values.put("status", "EN_ATTENTE");

        String date = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                .format(new Date());
        values.put("createdAt", date);

        return db.insert("candidatures", null, values);
    }

    // Vérifier si l'utilisateur a déjà postulé
    public boolean hasAlreadyApplied(int userId, int offerId) {
        Cursor cursor = db.rawQuery(
                "SELECT id FROM candidatures WHERE userId=? AND offerId=?",
                new String[]{String.valueOf(userId), String.valueOf(offerId)}
        );
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    // Récupérer candidatures d'un user
    public List<Candidature> getByUser(int userId) {
        List<Candidature> list = new ArrayList<>();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM candidatures WHERE userId=? ORDER BY createdAt DESC",
                new String[]{String.valueOf(userId)}
        );

        while (cursor.moveToNext()) {
            Candidature c = new Candidature();
            c.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
            c.setOfferId(cursor.getInt(cursor.getColumnIndexOrThrow("offerId")));
            c.setEmail(cursor.getString(cursor.getColumnIndexOrThrow("email")));
            c.setStatus(cursor.getString(cursor.getColumnIndexOrThrow("status")));
            c.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow("createdAt")));
            list.add(c);
        }
        cursor.close();
        return list;
    }
}
