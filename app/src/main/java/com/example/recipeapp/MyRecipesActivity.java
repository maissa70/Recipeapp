package com.example.recipeapp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.example.recipeapp.adapter.UserRecipeAdapter;
import com.example.recipeapp.model.UserRecipe;
import com.example.recipeapp.viewmodel.UserRecipesViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MyRecipesActivity extends AppCompatActivity implements UserRecipeAdapter.OnUserRecipeListener {

    private UserRecipesViewModel userRecipesViewModel;
    private RecyclerView recyclerViewMyRecipes;
    private UserRecipeAdapter userRecipeAdapter;
    private TextView tvMyRecipesEmpty;
    private FloatingActionButton fabAddRecipe;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_recipes);

        // Toolbar
        Toolbar toolbar = findViewById(R.id.topAppBarMyRecipes);
        setSupportActionBar(toolbar);
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbar.setNavigationOnClickListener(v -> finish());

        recyclerViewMyRecipes = findViewById(R.id.recyclerViewMyRecipes);
        tvMyRecipesEmpty = findViewById(R.id.tvMyRecipesEmpty);
        fabAddRecipe = findViewById(R.id.fabAddRecipe);

        recyclerViewMyRecipes.setLayoutManager(new LinearLayoutManager(this));
        userRecipeAdapter = new UserRecipeAdapter(this);
        recyclerViewMyRecipes.setAdapter(userRecipeAdapter);

        userRecipesViewModel = new ViewModelProvider(this).get(UserRecipesViewModel.class);
        userRecipesViewModel.getUserRecipes().observe(this, recipes -> {
            userRecipeAdapter.setRecipes(recipes);
            if (recipes == null || recipes.isEmpty()) {
                tvMyRecipesEmpty.setVisibility(View.VISIBLE);
            } else {
                tvMyRecipesEmpty.setVisibility(View.GONE);
            }
        });

        fabAddRecipe.setOnClickListener(v -> {
            Intent intent = new Intent(MyRecipesActivity.this, AddEditUserRecipeActivity.class);
            startActivity(intent);
        });
    }

    @Override
    public void onUserRecipeClick(UserRecipe recipe) {
        Intent intent = new Intent(this, AddEditUserRecipeActivity.class);
        intent.putExtra("user_recipe_id", recipe.getId());
        startActivity(intent);
    }

    @Override
    public void onUserRecipeLongClick(UserRecipe recipe) {
        userRecipesViewModel.deleteUserRecipe(recipe);
    }

    @Override
    public void onShareClick(UserRecipe recipe) {
        StringBuilder sb = new StringBuilder();
        sb.append("Recette : ").append(recipe.getTitle()).append("\n\n");
        if (recipe.getDescription() != null) {
            sb.append("Description : ").append(recipe.getDescription()).append("\n\n");
        }
        if (recipe.getIngredients() != null) {
            sb.append("Ingrédients :\n").append(recipe.getIngredients()).append("\n\n");
        }
        if (recipe.getInstructions() != null) {
            sb.append("Instructions :\n").append(recipe.getInstructions()).append("\n\n");
        }
        if (recipe.getNote() != null && !recipe.getNote().isEmpty()) {
            sb.append("Note personnelle : ").append(recipe.getNote()).append("\n");
        }

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Recette : " + recipe.getTitle());
        shareIntent.putExtra(Intent.EXTRA_TEXT, sb.toString());
        startActivity(Intent.createChooser(shareIntent, "Partager la recette via"));
    }
}