package com.example.recipeapp.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.recipeapp.model.RecipeDetailsResponse;
import com.example.recipeapp.repository.RecipesRepository;

public class RecipeDetailsViewModel extends ViewModel {

    private final RecipesRepository recipesRepository;
    private LiveData<RecipeDetailsResponse> recipeDetails;

    public RecipeDetailsViewModel() {
        recipesRepository = new RecipesRepository();
    }

    // Lance le chargement des détails pour un id donné
    public void loadRecipeDetails(int recipeId) {
        recipeDetails = recipesRepository.getRecipeDetails(recipeId);
    }

    public LiveData<RecipeDetailsResponse> getRecipeDetails() {
        return recipeDetails;
    }
}