package com.example.recipeapp.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

// Entité Room qui représente une recette favorite stockée en local
@Entity(tableName = "favorite_recipes")
public class FavoriteRecipe {

    @PrimaryKey
    private int id;         // même id que la recette Spoonacular

    private String title;
    private String image;
    private double calories; // pour l'instant on mettra 0.0 (on ajoutera les vraies calories plus tard si besoin)

    public FavoriteRecipe(int id, String title, String image, double calories) {
        this.id = id;
        this.title = title;
        this.image = image;
        this.calories = calories;
    }

    // Getters & setters requis par Room (ou au moins les getters)
    public int getId() {
        return id;
    }

    public void setId(int id) {  // setter optionnel, mais on le met pour être tranquille
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public double getCalories() {
        return calories;
    }

    public void setCalories(double calories) {
        this.calories = calories;
    }
}