package com.example.recipeapp.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.recipeapp.model.SavedRestaurant;

import java.util.List;

@Dao
public interface SavedRestaurantDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(SavedRestaurant restaurant);

    @Update
    void update(SavedRestaurant restaurant);

    @Delete
    void delete(SavedRestaurant restaurant);

    @Query("SELECT * FROM saved_restaurants ORDER BY name ASC")
    LiveData<List<SavedRestaurant>> getAllRestaurants();

    @Query("SELECT * FROM saved_restaurants WHERE id = :id LIMIT 1")
    LiveData<SavedRestaurant> getRestaurantById(int id);
}