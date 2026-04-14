package com.example.recipeapp.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class RecipesResponse {

    @SerializedName("results")
    private List<RecipeApiModel> results;

    public RecipesResponse() {
    }

    public List<RecipeApiModel> getResults() {
        return results;
    }
}