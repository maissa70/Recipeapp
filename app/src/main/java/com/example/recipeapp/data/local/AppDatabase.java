package com.example.recipeapp.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.recipeapp.model.FavoriteRecipe;
import com.example.recipeapp.model.UserRecipe;
import com.example.recipeapp.model.SavedRestaurant;
import com.example.recipeapp.model.MealPlan;

@Database(
        entities = {FavoriteRecipe.class, UserRecipe.class, SavedRestaurant.class, MealPlan.class},
        version = 5,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public abstract FavoriteRecipeDao favoriteRecipeDao();
    public abstract UserRecipeDao userRecipeDao();
    public abstract SavedRestaurantDao savedRestaurantDao();
    public abstract MealPlanDao mealPlanDao();  // ✅ AJOUTER CETTE LIGNE

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "recipe_app_db"
                            )
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}