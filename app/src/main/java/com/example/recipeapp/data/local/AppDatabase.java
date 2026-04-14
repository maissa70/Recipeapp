package com.example.recipeapp.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.recipeapp.model.FavoriteRecipe;

@Database(
        entities = {FavoriteRecipe.class},
        version = 1,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    // DAO accessible depuis la DB
    public abstract FavoriteRecipeDao favoriteRecipeDao();

    // Singleton pour avoir une seule instance de DB dans l'application
    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) { // sécurité multi-thread
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "recipe_app_db"          // nom du fichier de base de données
                            )
                            .fallbackToDestructiveMigration() // simple pour un projet académique
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}