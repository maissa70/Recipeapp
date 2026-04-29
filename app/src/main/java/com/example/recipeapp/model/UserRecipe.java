package com.example.recipeapp.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "user_recipes")
public class UserRecipe {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String title;
    private String description;   // petite description
    private String ingredients;   // texte multi-ligne
    private String instructions;  // texte multi-ligne
    private String note;          // remarque perso
    private String imageUri;      // URI de l'image (ex: content://...)

    public UserRecipe(String title,
                      String description,
                      String ingredients,
                      String instructions,
                      String note,
                      String imageUri) {
        this.title = title;
        this.description = description;
        this.ingredients = ingredients;
        this.instructions = instructions;
        this.note = note;
        this.imageUri = imageUri;
    }

    // Getters / Setters

    public int getId() {
        return id;
    }

    public void setId(int id) {  // Room remplira cet id
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIngredients() {
        return ingredients;
    }

    public void setIngredients(String ingredients) {
        this.ingredients = ingredients;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getImageUri() {
        return imageUri;
    }

    public void setImageUri(String imageUri) {
        this.imageUri = imageUri;
    }
}