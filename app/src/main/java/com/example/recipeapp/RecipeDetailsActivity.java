package com.example.recipeapp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.example.recipeapp.model.FavoriteRecipe;
import com.example.recipeapp.model.Ingredient;
import com.example.recipeapp.model.Nutrient;
import com.example.recipeapp.model.RecipeDetailsResponse;
import com.example.recipeapp.viewmodel.FavoritesViewModel;
import com.example.recipeapp.viewmodel.RecipeDetailsViewModel;

import java.util.List;

public class RecipeDetailsActivity extends AppCompatActivity {

    private ImageView ivRecipeImage;
    private TextView tvRecipeTitle;
    private TextView tvRecipeId;
    private TextView tvCaloriesDetail;
    private TextView tvIngredientsList;
    private Button btnAddFavorite;

    private FavoritesViewModel favoritesViewModel;
    private RecipeDetailsViewModel recipeDetailsViewModel;

    private int recipeId;
    private String recipeTitle;
    private String recipeImage;
    private double recipeCalories = 0.0; // sera mis à jour après appel API

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_details);

        // Toolbar avec flèche retour
        Toolbar toolbar = findViewById(R.id.topAppBarDetails);
        setSupportActionBar(toolbar);
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbar.setNavigationOnClickListener(v -> finish());

        ivRecipeImage = findViewById(R.id.ivRecipeImageDetail);
        tvRecipeTitle = findViewById(R.id.tvRecipeTitleDetail);
        tvRecipeId = findViewById(R.id.tvRecipeIdDetail);
        tvCaloriesDetail = findViewById(R.id.tvCaloriesDetail);
        tvIngredientsList = findViewById(R.id.tvIngredientsList);
        btnAddFavorite = findViewById(R.id.btnAddFavorite);

        favoritesViewModel = new ViewModelProvider(this).get(FavoritesViewModel.class);
        recipeDetailsViewModel = new ViewModelProvider(this).get(RecipeDetailsViewModel.class);

        // Récupérer les données basiques (passées depuis MainActivity)
        recipeId = getIntent().getIntExtra("recipe_id", -1);
        recipeTitle = getIntent().getStringExtra("recipe_title");
        recipeImage = getIntent().getStringExtra("recipe_image");

        // Afficher les infos de base
        tvRecipeTitle.setText(recipeTitle != null ? recipeTitle : "Titre indisponible");
        tvRecipeId.setText("ID: " + recipeId);
        tvCaloriesDetail.setText("Calories : chargement...");
        tvIngredientsList.setText("Chargement des ingrédients...");

        Glide.with(this)
                .load(recipeImage)
                .placeholder(android.R.drawable.ic_menu_report_image)
                .error(android.R.drawable.ic_delete)
                .centerCrop()
                .into(ivRecipeImage);

        // Vérifier si déjà en favoris pour adapter le bouton
        if (recipeId != -1) {
            favoritesViewModel.getFavoriteById(recipeId).observe(this, favorite -> {
                if (favorite != null) {
                    btnAddFavorite.setEnabled(false);
                    btnAddFavorite.setText("Déjà en favoris");

                    if (favorite.getCalories() > 0) {
                        recipeCalories = favorite.getCalories();
                        tvCaloriesDetail.setText("Calories : " + (int) recipeCalories + " kcal");
                    }
                } else {
                    btnAddFavorite.setEnabled(true);
                    btnAddFavorite.setText("Ajouter aux favoris");
                }
            });
        }

        // Charger les détails complets de la recette
        if (recipeId != -1) {
            recipeDetailsViewModel.loadRecipeDetails(recipeId);
            observeRecipeDetails();
        }

        // Action bouton favoris
        btnAddFavorite.setOnClickListener(v -> addToFavorites());
    }

    private void observeRecipeDetails() {
        LiveData<RecipeDetailsResponse> liveData = recipeDetailsViewModel.getRecipeDetails();
        if (liveData == null) {
            tvIngredientsList.setText("Erreur : aucun détail disponible.");
            return;
        }

        liveData.observe(this, details -> {
            if (details == null) {
                tvIngredientsList.setText("Erreur lors du chargement des détails.");
                tvCaloriesDetail.setText("Calories : N/A");
                return;
            }

            // Mettre à jour éventuellement le titre et l'image
            if (details.getTitle() != null) {
                recipeTitle = details.getTitle();
                tvRecipeTitle.setText(recipeTitle);
            }
            if (details.getImage() != null) {
                recipeImage = details.getImage();
                Glide.with(this)
                        .load(recipeImage)
                        .placeholder(android.R.drawable.ic_menu_report_image)
                        .error(android.R.drawable.ic_delete)
                        .centerCrop()
                        .into(ivRecipeImage);
            }

            // Récupérer les calories à partir de nutrition.nutrients
            double caloriesValue = 0.0;
            String caloriesUnit = "kcal";

            if (details.getNutrition() != null && details.getNutrition().getNutrients() != null) {
                List<Nutrient> nutrients = details.getNutrition().getNutrients();
                for (Nutrient n : nutrients) {
                    if ("Calories".equalsIgnoreCase(n.getName())) {
                        caloriesValue = n.getAmount();
                        if (n.getUnit() != null) {
                            caloriesUnit = n.getUnit();
                        }
                        break;
                    }
                }
            }

            recipeCalories = caloriesValue;

            if (caloriesValue > 0) {
                tvCaloriesDetail.setText("Calories : " + (int) caloriesValue + " " + caloriesUnit);
            } else {
                tvCaloriesDetail.setText("Calories : N/A");
            }

            // Construire la liste d'ingrédients
            if (details.getIngredients() != null && !details.getIngredients().isEmpty()) {
                StringBuilder sb = new StringBuilder();
                for (Ingredient ing : details.getIngredients()) {
                    if (ing.getOriginal() != null && !ing.getOriginal().isEmpty()) {
                        sb.append("• ").append(ing.getOriginal()).append("\n");
                    }
                }
                tvIngredientsList.setText(sb.toString());
            } else {
                tvIngredientsList.setText("Aucun ingrédient disponible.");
            }
        });
    }

    private void addToFavorites() {
        if (recipeId == -1 || recipeTitle == null) {
            Toast.makeText(this, "Données de recette invalides", Toast.LENGTH_SHORT).show();
            return;
        }

        FavoriteRecipe favoriteRecipe = new FavoriteRecipe(
                recipeId,
                recipeTitle,
                recipeImage,
                recipeCalories
        );

        favoritesViewModel.addFavorite(favoriteRecipe);
        Toast.makeText(this, "Ajouté aux favoris", Toast.LENGTH_SHORT).show();

        btnAddFavorite.setEnabled(false);
        btnAddFavorite.setText("Déjà en favoris");
    }
}