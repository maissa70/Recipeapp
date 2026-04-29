package com.example.recipeapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DURATION = 2200; // 2.2 secondes

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Animations
        ImageView logo = findViewById(R.id.ivSplashLogo);
        TextView title = findViewById(R.id.tvAppName);
        TextView subtitle = findViewById(R.id.tvSplashSubtitle);

        logo.startAnimation(AnimationUtils.loadAnimation(this, R.anim.fade_scale_in));
        title.startAnimation(AnimationUtils.loadAnimation(this, R.anim.fade_in));
        subtitle.startAnimation(AnimationUtils.loadAnimation(this, R.anim.fade_in));

        // Navigation après le délai
        new Handler(Looper.getMainLooper()).postDelayed(this::navigateNext, SPLASH_DURATION);
    }

    private void navigateNext() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        Intent intent = (currentUser != null) ?
                new Intent(this, MainActivity.class) :
                new Intent(this, LoginActivity.class);

        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }
}