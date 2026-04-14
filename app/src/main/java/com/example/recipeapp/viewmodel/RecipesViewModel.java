package com.example.recipeapp.viewmodel;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.recipeapp.model.RecipeApiModel;
import com.example.recipeapp.repository.RecipesRepository;

import java.util.List;

public class RecipesViewModel extends ViewModel {

    private final RecipesRepository recipesRepository;
    private LiveData<List<RecipeApiModel>> recipes;

    public RecipesViewModel() {
        recipesRepository = new RecipesRepository();
    }

    // Lance le chargement des recettes via le Repository
    public void loadRecipes(int number, @Nullable String diet, @Nullable String query) {
        recipes = recipesRepository.getRecipes(number, diet, query);
    }

    // Expose les recettes à l'UI
    public LiveData<List<RecipeApiModel>> getRecipes() {
        return recipes;
    }
}