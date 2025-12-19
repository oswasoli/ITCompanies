package com.example.itcompanies.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.itcompanies.R;
import com.example.itcompanies.dao.UserDao;

public class RegisterActivity extends AppCompatActivity {

    private EditText regEmail, regPassword;
    private Button registerBtn;
    private TextView goLogin;
    private Spinner roleSpinner;

    private UserDao userDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        regEmail = findViewById(R.id.regEmail);
        regPassword = findViewById(R.id.regPassword);
        registerBtn = findViewById(R.id.registerBtn);
        goLogin = findViewById(R.id.goLogin);
        roleSpinner = findViewById(R.id.roleSpinner);

        userDao = new UserDao(this); // ✅ DAO

        // 🎭 Rôles
        String[] roles = {"user", "admin", "company"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                roles
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        roleSpinner.setAdapter(adapter);

        registerBtn.setOnClickListener(v -> {

            String email = regEmail.getText().toString().trim();
            String password = regPassword.getText().toString().trim();
            String role = roleSpinner.getSelectedItem().toString();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this,
                        "Veuillez remplir tous les champs",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            boolean inserted = userDao.register(email, password, role);

            if (inserted) {
                Toast.makeText(this, "Compte créé avec succès !", Toast.LENGTH_LONG).show();

                if (role.equals("company")) {
                    Intent intent = new Intent(RegisterActivity.this, AddUpdateCompanyActivity.class);
                    intent.putExtra("userEmail", email);
                    startActivity(intent);
                } else {
                    startActivity(new Intent(this, LoginActivity.class));
                }
                finish();
            } else {
                Toast.makeText(this, "Email déjà utilisé !", Toast.LENGTH_LONG).show();
            }




        });

        goLogin.setOnClickListener(v ->
                startActivity(new Intent(this, LoginActivity.class))
        );
    }
}



