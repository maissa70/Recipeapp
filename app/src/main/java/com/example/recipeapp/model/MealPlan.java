package com.example.recipeapp.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "meal_plans")
public class MealPlan {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String date;           // Format: "2025-06-15"
    private String mealType;       // "Petit-déjeuner", "Déjeuner", "Dîner"
    private String recipeName;     // Nom du plat
    private String recipeImage;    // URL ou URI image
    private int calories;          // Calories estimées

    public MealPlan() {}

    public MealPlan(String date, String mealType, String recipeName,
                    String recipeImage, int calories) {
        this.date = date;
        this.mealType = mealType;
        this.recipeName = recipeName;
        this.recipeImage = recipeImage;
        this.calories = calories;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getMealType() { return mealType; }
    public void setMealType(String mealType) { this.mealType = mealType; }

    public String getRecipeName() { return recipeName; }
    public void setRecipeName(String recipeName) { this.recipeName = recipeName; }

    public String getRecipeImage() { return recipeImage; }
    public void setRecipeImage(String recipeImage) { this.recipeImage = recipeImage; }

    public int getCalories() { return calories; }
    public void setCalories(int calories) { this.calories = calories; }
}