package com.example.recipeapp.model;

public class RecipeApiModel {

    private int id;
    private String title;
    private String image;

    // Constructeur vide requis par Gson (le convertisseur JSON)
    public RecipeApiModel() {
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
}