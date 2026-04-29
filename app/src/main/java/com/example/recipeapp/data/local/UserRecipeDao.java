package com.example.recipeapp.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.recipeapp.model.UserRecipe;

import java.util.List;

@Dao
public interface UserRecipeDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(UserRecipe userRecipe);

    @Update
    void update(UserRecipe userRecipe);

    @Delete
    void delete(UserRecipe userRecipe);

    @Query("SELECT * FROM user_recipes ORDER BY id DESC")
    LiveData<List<UserRecipe>> getAllUserRecipes();

    @Query("SELECT * FROM user_recipes WHERE id = :id LIMIT 1")
    LiveData<UserRecipe> getUserRecipeById(int id);
}