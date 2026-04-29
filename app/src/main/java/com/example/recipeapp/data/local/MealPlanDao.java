package com.example.recipeapp.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.recipeapp.model.MealPlan;

import java.util.List;

@Dao
public interface MealPlanDao {

    @Insert
    long insert(MealPlan mealPlan);

    @Update
    void update(MealPlan mealPlan);

    @Delete
    void delete(MealPlan mealPlan);

    @Query("SELECT * FROM meal_plans WHERE date = :date ORDER BY mealType")
    LiveData<List<MealPlan>> getMealsByDate(String date);

    @Query("SELECT * FROM meal_plans ORDER BY date DESC")
    LiveData<List<MealPlan>> getAllMeals();

    @Query("DELETE FROM meal_plans WHERE date = :date AND mealType = :mealType")
    void deleteMealByDateAndType(String date, String mealType);
}