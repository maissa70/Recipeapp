package com.example.recipeapp.repository;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class AuthRepository {

    private final FirebaseAuth firebaseAuth;

    // LiveData pour l'utilisateur actuellement connecté
    private final MutableLiveData<FirebaseUser> userLiveData = new MutableLiveData<>();
    // LiveData pour les messages d'erreur (login/register)
    private final MutableLiveData<String> authErrorLiveData = new MutableLiveData<>();

    public AuthRepository() {
        firebaseAuth = FirebaseAuth.getInstance();

        // Si un user est déjà connecté au lancement de l'app
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        if (currentUser != null) {
            userLiveData.setValue(currentUser);
        }
    }

    public LiveData<FirebaseUser> getUserLiveData() {
        return userLiveData;
    }

    public LiveData<String> getAuthErrorLiveData() {
        return authErrorLiveData;
    }

    // Inscription
    public void register(String email, String password) {
        authErrorLiveData.setValue(null); // reset erreur

        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = firebaseAuth.getCurrentUser();
                        userLiveData.setValue(user);
                    } else {
                        String message = task.getException() != null
                                ? task.getException().getMessage()
                                : "Erreur inconnue lors de l'inscription";
                        authErrorLiveData.setValue(message);
                    }
                });
    }

    // Connexion
    public void login(String email, String password) {
        authErrorLiveData.setValue(null); // reset erreur

        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = firebaseAuth.getCurrentUser();
                        userLiveData.setValue(user);
                    } else {
                        String message = task.getException() != null
                                ? task.getException().getMessage()
                                : "Erreur inconnue lors de la connexion";
                        authErrorLiveData.setValue(message);
                    }
                });
    }

    // Déconnexion
    public void logout() {
        firebaseAuth.signOut();
        userLiveData.setValue(null);
    }
}