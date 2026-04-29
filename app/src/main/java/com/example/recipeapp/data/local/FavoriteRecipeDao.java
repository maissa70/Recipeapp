package com.example.recipeapp.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.recipeapp.model.FavoriteRecipe;

import java.util.List;

@Dao
public interface FavoriteRecipeDao {

    // INSERT ou UPDATE (si le même id existe déjà)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertFavorite(FavoriteRecipe favoriteRecipe);

    // SUPPRIMER un favori
    @Delete
    void deleteFavorite(FavoriteRecipe favoriteRecipe);

    @Query("DELETE FROM favorite_recipes WHERE id = :id")
    void deleteFavoriteById(int id);

    // LIRE tous les favoris
    @Query("SELECT * FROM favorite_recipes")
    LiveData<List<FavoriteRecipe>> getAllFavorites();

    // (optionnel mais utile) Vérifier si une recette est déjà en favoris
    @Query("SELECT * FROM favorite_recipes WHERE id = :id LIMIT 1")
    LiveData<FavoriteRecipe> getFavoriteById(int id);
}