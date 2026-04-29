package com.example.recipeapp.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "saved_restaurants")
public class SavedRestaurant {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String name;
    private String phone;
    private String note; // optionnel (ex : "livraison rapide", "fermé le lundi")

    public SavedRestaurant(String name, String phone, String note) {
        this.name = name;
        this.phone = phone;
        this.note = note;
    }

    // Getters / setters

    public int getId() {
        return id;
    }

    public void setId(int id) { // Room le remplira
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}