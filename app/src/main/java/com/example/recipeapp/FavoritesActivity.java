package com.example.recipeapp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import com.example.recipeapp.adapter.FavoriteAdapter;
import com.example.recipeapp.model.FavoriteRecipe;
import com.example.recipeapp.viewmodel.FavoritesViewModel;

public class FavoritesActivity extends AppCompatActivity implements FavoriteAdapter.OnFavoriteClickListener {

    private static final String TAG = "FavoritesActivity";

    private RecyclerView recyclerViewFavorites;
    private FavoriteAdapter favoriteAdapter;
    private FavoritesViewModel favoritesViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        // Toolbar
        Toolbar toolbar = findViewById(R.id.topAppBarFavorites);
        setSupportActionBar(toolbar);
        // Icône de retour dans la barre
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbar.setNavigationOnClickListener(v -> finish());

        recyclerViewFavorites = findViewById(R.id.recyclerViewFavorites);
        recyclerViewFavorites.setLayoutManager(new LinearLayoutManager(this));

        favoriteAdapter = new FavoriteAdapter(this);
        recyclerViewFavorites.setAdapter(favoriteAdapter);

        favoritesViewModel = new ViewModelProvider(this).get(FavoritesViewModel.class);

        observeFavorites();
    }

    private void observeFavorites() {
        favoritesViewModel.getFavorites().observe(this, favorites -> {
            if (favorites == null || favorites.isEmpty()) {
                Toast.makeText(this, "Aucun favori pour le moment", Toast.LENGTH_SHORT).show();
                Log.d(TAG, "Liste de favoris vide ou null");
            }

            favoriteAdapter.setFavorites(favorites);
        });
    }

    @Override
    public void onFavoriteLongClick(FavoriteRecipe favorite) {
        favoritesViewModel.removeFavorite(favorite);
        Toast.makeText(this, "Favori supprimé", Toast.LENGTH_SHORT).show();
    }
}