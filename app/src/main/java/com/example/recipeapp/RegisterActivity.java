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

public class RegisterActivity extends AppCompatActivity {

    private EditText etEmailRegister;
    private EditText etPasswordRegister;
    private EditText etConfirmPasswordRegister;
    private Button btnRegister;
    private Button btnGoToLogin;

    private AuthViewModel authViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etEmailRegister = findViewById(R.id.etEmailRegister);
        etPasswordRegister = findViewById(R.id.etPasswordRegister);
        etConfirmPasswordRegister = findViewById(R.id.etConfirmPasswordRegister);
        btnRegister = findViewById(R.id.btnRegister);
        btnGoToLogin = findViewById(R.id.btnGoToLogin);

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        observeAuthState();

        btnRegister.setOnClickListener(v -> {
            String email = etEmailRegister.getText().toString().trim();
            String password = etPasswordRegister.getText().toString().trim();
            String confirmPassword = etConfirmPasswordRegister.getText().toString().trim();

            if (!validateInputs(email, password, confirmPassword)) return;

            authViewModel.register(email, password);
        });

        btnGoToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            // revenir au login
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });
    }

    private boolean validateInputs(String email, String password, String confirmPassword) {
        if (TextUtils.isEmpty(email)) {
            etEmailRegister.setError("Email requis");
            etEmailRegister.requestFocus();
            return false;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmailRegister.setError("Email invalide");
            etEmailRegister.requestFocus();
            return false;
        }
        if (TextUtils.isEmpty(password)) {
            etPasswordRegister.setError("Mot de passe requis");
            etPasswordRegister.requestFocus();
            return false;
        }
        if (password.length() < 6) {
            etPasswordRegister.setError("Au moins 6 caractères");
            etPasswordRegister.requestFocus();
            return false;
        }
        if (!password.equals(confirmPassword)) {
            etConfirmPasswordRegister.setError("Les mots de passe ne correspondent pas");
            etConfirmPasswordRegister.requestFocus();
            return false;
        }
        return true;
    }

    private void observeAuthState() {
        // Si inscription OK → user connecté → aller au Main
        authViewModel.getUserLiveData().observe(this, (FirebaseUser user) -> {
            if (user != null) {
                goToMainAndFinish();
            }
        });

        authViewModel.getAuthErrorLiveData().observe(this, errorMsg -> {
            if (errorMsg != null) {
                Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void goToMainAndFinish() {
        Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}