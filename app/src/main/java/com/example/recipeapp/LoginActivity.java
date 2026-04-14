package com.example.recipeapp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.recipeapp.viewmodel.AuthViewModel;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmailLogin;
    private EditText etPasswordLogin;
    private Button btnLogin;
    private Button btnGoToRegister;

    private AuthViewModel authViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmailLogin = findViewById(R.id.etEmailLogin);
        etPasswordLogin = findViewById(R.id.etPasswordLogin);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoToRegister = findViewById(R.id.btnGoToRegister);

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        observeAuthState();

        btnLogin.setOnClickListener(v -> {
            String email = etEmailLogin.getText().toString().trim();
            String password = etPasswordLogin.getText().toString().trim();

            if (!validateInputs(email, password)) return;

            authViewModel.login(email, password);
        });

        btnGoToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    private boolean validateInputs(String email, String password) {
        if (TextUtils.isEmpty(email)) {
            etEmailLogin.setError("Email requis");
            etEmailLogin.requestFocus();
            return false;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmailLogin.setError("Email invalide");
            etEmailLogin.requestFocus();
            return false;
        }
        if (TextUtils.isEmpty(password)) {
            etPasswordLogin.setError("Mot de passe requis");
            etPasswordLogin.requestFocus();
            return false;
        }
        if (password.length() < 6) {
            etPasswordLogin.setError("Au moins 6 caractères");
            etPasswordLogin.requestFocus();
            return false;
        }
        return true;
    }

    private void observeAuthState() {
        // Utilisateur connecté → aller vers MainActivity
        authViewModel.getUserLiveData().observe(this, (FirebaseUser user) -> {
            if (user != null) {
                goToMainAndFinish();
            }
        });

        // Erreurs d'authentification
        authViewModel.getAuthErrorLiveData().observe(this, errorMsg -> {
            if (errorMsg != null) {
                Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void goToMainAndFinish() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        // Nettoyer la back stack pour ne pas revenir au login avec Back
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}