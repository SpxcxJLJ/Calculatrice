package com.example.calculatorjlj;


import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

public class MainActivity extends AppCompatActivity {

    EditText editEmail, editPassword;
    Button btnLogin, btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editEmail = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);

        // 🔐 Bouton Connexion
        btnLogin.setOnClickListener(v -> {
            String email = editEmail.getText().toString().trim();
            String password = editPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }

            if (checkLogin(email, password)) {
                Toast.makeText(this, "Connexion réussie !", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(MainActivity.this, Calculator_activity.class);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Identifiants incorrects", Toast.LENGTH_SHORT).show();
            }
        });

        // 🔧 Bouton Créer un compte (à définir plus tard)
        btnRegister.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, MainActivity2.class);
            startActivity(intent);
        });

    }

    // 📄 Vérification dans le fichier texte
    private boolean checkLogin(String email, String password) {
        try {
            InputStream is = openFileInput("users.txt");  // <-- LECTURE CORRECTE
            BufferedReader reader = new BufferedReader(new InputStreamReader(is));

            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(";");

                if (parts.length >= 2) {
                    String fileEmail = parts[0].trim();
                    String filePassword = parts[1].trim();

                    if (email.equals(fileEmail) && password.equals(filePassword)) {
                        return true;
                    }
                }
            }

            reader.close();
        } catch (Exception e) {
            Toast.makeText(this, "Aucun compte enregistré", Toast.LENGTH_SHORT).show();
        }

        return false;
    }

}