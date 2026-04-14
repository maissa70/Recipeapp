package com.example.recipeapp.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class RecipeDetailsResponse {

    private int id;
    private String title;
    private String image;

    @SerializedName("extendedIngredients")
    private List<Ingredient> ingredients;

    private Nutrition nutrition;

    public RecipeDetailsResponse() {
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getImage() {
        return image;
    }

    public List<Ingredient> getIngredients() {
        return ingredients;
    }

    public Nutrition getNutrition() {
        return nutrition;
    }
}