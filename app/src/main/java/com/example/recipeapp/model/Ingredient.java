package com.example.recipeapp.model;

import com.google.gson.annotations.SerializedName;

public class Ingredient {

    // Exemple de JSON : "original": "2 cups of flour"
    @SerializedName("original")
    private String original;

    public Ingredient() {
    }

    public String getOriginal() {
        return original;
    }

    public void setOriginal(String original) {
        this.original = original;
    }
}