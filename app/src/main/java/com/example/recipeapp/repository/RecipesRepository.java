package com.example.recipeapp.repository;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.recipeapp.Constants;
import com.example.recipeapp.data.api.RetrofitClient;
import com.example.recipeapp.data.api.SpoonacularApiService;
import com.example.recipeapp.model.RecipeApiModel;
import com.example.recipeapp.model.RecipeDetailsResponse;
import com.example.recipeapp.model.RecipesResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;



public class RecipesRepository {

    private final SpoonacularApiService apiService;

    public RecipesRepository() {
        apiService = RetrofitClient.getClient().create(SpoonacularApiService.class);
    }

    /**
     * Récupère une liste de recettes depuis l'API (liste simple).
     */
    public LiveData<List<RecipeApiModel>> getRecipes(
            int number,
            @Nullable String diet,
            @Nullable String query
    ) {
        MutableLiveData<List<RecipeApiModel>> liveData = new MutableLiveData<>();

        Call<RecipesResponse> call = apiService.getRecipes(
                Constants.SPOONACULAR_API_KEY,
                number,
                true,   // addRecipeNutrition
                diet,
                query
        );

        call.enqueue(new Callback<RecipesResponse>() {
            @Override
            public void onResponse(Call<RecipesResponse> call, Response<RecipesResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(response.body().getResults());
                } else {
                    liveData.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<RecipesResponse> call, Throwable t) {
                liveData.setValue(null);
            }
        });

        return liveData;
    }

    /**
     * Récupère les détails d'une recette (ingrédients, nutrition, etc.)
     */
    public LiveData<RecipeDetailsResponse> getRecipeDetails(int recipeId) {
        MutableLiveData<RecipeDetailsResponse> liveData = new MutableLiveData<>();

        Call<RecipeDetailsResponse> call = apiService.getRecipeInformation(
                recipeId,
                Constants.SPOONACULAR_API_KEY,
                true   // includeNutrition
        );

        call.enqueue(new Callback<RecipeDetailsResponse>() {
            @Override
            public void onResponse(Call<RecipeDetailsResponse> call, Response<RecipeDetailsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(response.body());
                } else {
                    liveData.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<RecipeDetailsResponse> call, Throwable t) {
                liveData.setValue(null);
            }
        });

        return liveData;
    }
}