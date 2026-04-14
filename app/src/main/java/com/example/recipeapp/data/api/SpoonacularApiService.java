package com.example.recipeapp.data.api;

import com.example.recipeapp.model.RecipesResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

import com.example.recipeapp.model.RecipeDetailsResponse;
import retrofit2.http.Path;
public interface SpoonacularApiService {

    // Exemple d'appel :
    // GET https://api.spoonacular.com/recipes/complexSearch
    //    ?apiKey=...
    //    &number=10
    //    &addRecipeNutrition=true
    //    &diet=vegetarian
    //    &query=pasta

    @GET("recipes/complexSearch")
    Call<RecipesResponse> getRecipes(
            @Query("apiKey") String apiKey,
            @Query("number") Integer number,
            @Query("addRecipeNutrition") Boolean addNutrition,
            @Query("diet") String diet,      // peut être null
            @Query("query") String query     // texte de recherche, peut être null
    );
    @GET("recipes/{id}/information")
    Call<RecipeDetailsResponse> getRecipeInformation(
            @Path("id") int id,
            @Query("apiKey") String apiKey,
            @Query("includeNutrition") boolean includeNutrition
    );
}