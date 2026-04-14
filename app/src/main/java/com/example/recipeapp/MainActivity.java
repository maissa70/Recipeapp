package com.example.recipeapp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.example.recipeapp.adapter.FavoriteAdapter;
import com.example.recipeapp.adapter.RecipeAdapter;
import com.example.recipeapp.adapter.RestaurantAdapter;
import com.example.recipeapp.model.FavoriteRecipe;
import com.example.recipeapp.model.RecipeApiModel;
import com.example.recipeapp.model.Restaurant;
import com.example.recipeapp.viewmodel.AuthViewModel;
import com.example.recipeapp.viewmodel.FavoritesViewModel;
import com.example.recipeapp.viewmodel.RecipesViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements RecipeAdapter.OnRecipeClickListener, FavoriteAdapter.OnFavoriteClickListener {

    private static final String TAG = "RecipeApp";

    private FrameLayout mainContentContainer;
    private BottomNavigationView bottomNavigation;
    private Toolbar toolbar;

    // ViewModels
    private RecipesViewModel recipesViewModel;
    private FavoritesViewModel favoritesViewModel;
    private AuthViewModel authViewModel;

    // Vues du layout Recettes
    private View recipesView;
    private RecyclerView recyclerViewRecipes;
    private RecipeAdapter recipeAdapter;
    private ProgressBar progressRecipes;
    private TextView tvRecipesMessage;

    // Vues du layout Favoris
    private View favoritesView;
    private RecyclerView recyclerViewFavorites;
    private FavoriteAdapter favoriteAdapter;

    // Vues du layout Restaurants
    private View restaurantsView;
    private RecyclerView recyclerViewRestaurants;
    private RestaurantAdapter restaurantAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // ViewModels
        recipesViewModel = new ViewModelProvider(this).get(RecipesViewModel.class);
        favoritesViewModel = new ViewModelProvider(this).get(FavoritesViewModel.class);
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        // Protection auth
        FirebaseUser currentUser = authViewModel.getUserLiveData().getValue();
        if (currentUser == null) {
            goToLoginAndFinish();
            return;
        }

        // Toolbar
        toolbar = findViewById(R.id.topAppBarMain);
        setSupportActionBar(toolbar);

        mainContentContainer = findViewById(R.id.mainContentContainer);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        // Initialiser les 3 sections
        initRecipesView();
        initFavoritesView();
        initRestaurantsView();

        // Afficher Recettes par défaut
        showRecipes();

        // Gérer les clics sur la bottom nav
        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_recipes) {
                showRecipes();
                return true;
            } else if (id == R.id.nav_favorites) {
                showFavorites();
                return true;
            } else if (id == R.id.nav_restaurants) {
                showRestaurants();
                return true;
            }
            return false;
        });
    }

    // ====== RECETTES ======

    private void initRecipesView() {
        recipesView = LayoutInflater.from(this).inflate(R.layout.layout_recipes, mainContentContainer, false);

        recyclerViewRecipes = recipesView.findViewById(R.id.recyclerViewRecipes);
        progressRecipes = recipesView.findViewById(R.id.progressRecipes);
        tvRecipesMessage = recipesView.findViewById(R.id.tvRecipesMessage);

        recyclerViewRecipes.setLayoutManager(new LinearLayoutManager(this));
        recipeAdapter = new RecipeAdapter(this);
        recyclerViewRecipes.setAdapter(recipeAdapter);

        progressRecipes.setVisibility(View.VISIBLE);
        tvRecipesMessage.setVisibility(View.GONE);

        recipesViewModel.loadRecipes(15, null, null);

        LiveData<List<RecipeApiModel>> liveData = recipesViewModel.getRecipes();
        if (liveData != null) {
            liveData.observe(this, recipes -> {
                progressRecipes.setVisibility(View.GONE);

                if (recipes == null || recipes.isEmpty()) {
                    tvRecipesMessage.setText("Aucune recette trouvée.");
                    tvRecipesMessage.setVisibility(View.VISIBLE);
                    recipeAdapter.setRecipes(new ArrayList<>());
                } else {
                    tvRecipesMessage.setVisibility(View.GONE);
                    recipeAdapter.setRecipes(recipes);
                    Log.d(TAG, "✅ Recettes reçues: " + recipes.size());
                }
            });
        }
    }

    private void showRecipes() {
        mainContentContainer.removeAllViews();
        mainContentContainer.addView(recipesView);
        toolbar.setTitle("Recettes");
    }

    @Override
    public void onRecipeClick(RecipeApiModel recipe) {
        Intent intent = new Intent(this, RecipeDetailsActivity.class);
        intent.putExtra("recipe_id", recipe.getId());
        intent.putExtra("recipe_title", recipe.getTitle());
        intent.putExtra("recipe_image", recipe.getImage());
        startActivity(intent);
    }

    // ====== FAVORIS ======

    private void initFavoritesView() {
        favoritesView = LayoutInflater.from(this).inflate(R.layout.layout_favorites, mainContentContainer, false);

        recyclerViewFavorites = favoritesView.findViewById(R.id.recyclerViewFavorites);

        recyclerViewFavorites.setLayoutManager(new LinearLayoutManager(this));
        favoriteAdapter = new FavoriteAdapter(this);
        recyclerViewFavorites.setAdapter(favoriteAdapter);

        favoritesViewModel.getFavorites().observe(this, favorites -> {
            if (favorites == null || favorites.isEmpty()) {
                // Optionnel : afficher un message
            }
            favoriteAdapter.setFavorites(favorites);
        });
    }

    private void showFavorites() {
        mainContentContainer.removeAllViews();
        mainContentContainer.addView(favoritesView);
        toolbar.setTitle("Favoris");
    }

    @Override
    public void onFavoriteLongClick(FavoriteRecipe favorite) {
        favoritesViewModel.removeFavorite(favorite);
        Toast.makeText(this, "Favori supprimé", Toast.LENGTH_SHORT).show();
    }

    // ====== RESTAURANTS ======

    private void initRestaurantsView() {
        restaurantsView = LayoutInflater.from(this).inflate(R.layout.layout_restaurants, mainContentContainer, false);

        recyclerViewRestaurants = restaurantsView.findViewById(R.id.recyclerViewRestaurants);

        recyclerViewRestaurants.setLayoutManager(new LinearLayoutManager(this));
        restaurantAdapter = new RestaurantAdapter(this::openDialer);
        recyclerViewRestaurants.setAdapter(restaurantAdapter);

        restaurantAdapter.setRestaurants(getSampleRestaurants());
    }

    private void showRestaurants() {
        mainContentContainer.removeAllViews();
        mainContentContainer.addView(restaurantsView);
        toolbar.setTitle("Restaurants");
    }

    private List<Restaurant> getSampleRestaurants() {
        List<Restaurant> list = new ArrayList<>();
        list.add(new Restaurant("Green Fit", "12 Rue de la Santé, Paris", "+33123456789"));
        list.add(new Restaurant("Vegan Corner", "25 Avenue des Plantes, Lyon", "+33456789012"));
        list.add(new Restaurant("Healthy Bowl", "8 Boulevard Bien-être, Marseille", "+33412345678"));
        return list;
    }

    private void openDialer(String phoneNumber) {
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:" + phoneNumber));
        startActivity(intent);
    }

    // ====== MENU TOOLBAR (juste logout maintenant) ======

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        // On cache les items Favoris et Restaurants (ils sont dans la bottom nav)
        menu.findItem(R.id.action_favorites).setVisible(false);
        menu.findItem(R.id.action_restaurants).setVisible(false);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            authViewModel.logout();
            Toast.makeText(this, "Déconnecté", Toast.LENGTH_SHORT).show();
            goToLoginAndFinish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void goToLoginAndFinish() {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}