package com.example.itcompanies.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.itcompanies.R;
import com.example.itcompanies.dao.UserDao;

public class LoginActivity extends AppCompatActivity {

    private EditText email, password;
    private Button loginBtn;
    private UserDao userDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        loginBtn = findViewById(R.id.loginBtn);

        userDao = new UserDao(this); // ✅ DAO

        loginBtn.setOnClickListener(v -> {

            String userEmail = email.getText().toString().trim();
            String userPassword = password.getText().toString().trim();

            if (userEmail.isEmpty() || userPassword.isEmpty()) {
                Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }

            if (userDao.login(userEmail, userPassword)) {

                String role = userDao.getRole(userEmail);
                int userId = userDao.getUserId(userEmail);

                // 🔹 Vérification du statut si l'utilisateur est une entreprise
                if (role.equals("company")) {
                    String companyStatus = userDao.getCompanyStatus(userId); // méthode à créer
                    if (!"accepted".equalsIgnoreCase(companyStatus)) {
                        Toast.makeText(this,
                                "Votre entreprise est encore en attente de validation",
                                Toast.LENGTH_LONG).show();
                        return; // empêche la connexion
                    }
                }

                Toast.makeText(this,
                        "Connexion réussie en tant que " + role,
                        Toast.LENGTH_SHORT).show();

                Intent intent;

                // 🔁 REDIRECTION SELON ROLE
                switch (role) {
                    case "admin":
                        intent = new Intent(this, AdminActivity.class);
                        break;
                    case "company":
                        intent = new Intent(this, CompanyDashboardActivity.class);
                        intent.putExtra("USER_ID", userId);
                        break;
                    default:
                        intent = new Intent(this, UserDashboardActivity.class);
                        break;
                }
                intent.putExtra("USER_ID", userId);
                intent.putExtra("email", userEmail);
                intent.putExtra("role", role);

                startActivity(intent);
                finish();

            } else {
                Toast.makeText(this,
                        "Email ou mot de passe incorrect",
                        Toast.LENGTH_SHORT).show();
            }

        });

        TextView goRegister = findViewById(R.id.goRegister);
        goRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class))
        );
    }
}
