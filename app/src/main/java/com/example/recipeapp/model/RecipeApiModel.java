package com.example.recipeapp.model;

public class RecipeApiModel {

    private int id;
    private String title;
    private String image;
    private Nutrition nutrition;
    private int calories; // Added for manual setting (e.g. from favorites)

    public RecipeApiModel() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public Nutrition getNutrition() { return nutrition; }
    public void setNutrition(Nutrition nutrition) { this.nutrition = nutrition; }

    public int getCalories() {
        if (calories > 0) return calories;
        if (nutrition != null && nutrition.getNutrients() != null) {
            for (Nutrient nutrient : nutrition.getNutrients()) {
                if ("Calories".equalsIgnoreCase(nutrient.getName())) {
                    return (int) nutrient.getAmount();
                }
            }
        }
        return 0;
    }

    public void setCalories(int calories) {
        this.calories = calories;
    }
}