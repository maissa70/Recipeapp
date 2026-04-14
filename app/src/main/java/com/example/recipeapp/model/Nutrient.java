package com.example.recipeapp.model;

public class Nutrient {

    // Exemple : { "name": "Calories", "amount": 250.0, "unit": "kcal", ... }

    private String name;
    private double amount;
    private String unit;

    public Nutrient() {
    }

    public String getName() {
        return name;
    }

    public double getAmount() {
        return amount;
    }

    public String getUnit() {
        return unit;
    }
}