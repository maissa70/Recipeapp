package com.example.recipeapp.model;

import java.util.List;

public class Nutrition {

    // Liste de nutriments (dont "Calories")
    private List<Nutrient> nutrients;

    public Nutrition() {
    }

    public List<Nutrient> getNutrients() {
        return nutrients;
    }
}