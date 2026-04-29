package com.example.recipeapp.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.recipeapp.data.local.AppDatabase;
import com.example.recipeapp.data.local.FavoriteRecipeDao;
import com.example.recipeapp.model.FavoriteRecipe;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FavoritesRepository {

    private final FavoriteRecipeDao favoriteRecipeDao;
    private final LiveData<List<FavoriteRecipe>> allFavorites;
    private final ExecutorService executorService;

    public FavoritesRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        favoriteRecipeDao = db.favoriteRecipeDao();
        allFavorites = favoriteRecipeDao.getAllFavorites();

        // Un thread dédié pour les opérations en base (NE PAS faire de DB sur le thread UI)
        executorService = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<FavoriteRecipe>> getAllFavorites() {
        return allFavorites;
    }

    public LiveData<FavoriteRecipe> getFavoriteById(int id) {
        return favoriteRecipeDao.getFavoriteById(id);
    }

    public void insertFavorite(FavoriteRecipe favoriteRecipe) {
        executorService.execute(() -> favoriteRecipeDao.insertFavorite(favoriteRecipe));
    }

    public void deleteFavorite(FavoriteRecipe favoriteRecipe) {
        executorService.execute(() -> favoriteRecipeDao.deleteFavorite(favoriteRecipe));
    }

    public void removeFavoriteById(int id) {
        executorService.execute(() -> favoriteRecipeDao.deleteFavoriteById(id));
    }
}