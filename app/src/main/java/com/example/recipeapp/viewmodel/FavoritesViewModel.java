package com.example.recipeapp.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.recipeapp.model.FavoriteRecipe;
import com.example.recipeapp.repository.FavoritesRepository;

import java.util.List;

public class FavoritesViewModel extends AndroidViewModel {

    private final FavoritesRepository favoritesRepository;
    private final LiveData<List<FavoriteRecipe>> favorites;

    public FavoritesViewModel(@NonNull Application application) {
        super(application);
        favoritesRepository = new FavoritesRepository(application);
        favorites = favoritesRepository.getAllFavorites();
    }

    public LiveData<List<FavoriteRecipe>> getFavorites() {
        return favorites;
    }

    public LiveData<FavoriteRecipe> getFavoriteById(int id) {
        return favoritesRepository.getFavoriteById(id);
    }

    public void addFavorite(FavoriteRecipe favoriteRecipe) {
        favoritesRepository.insertFavorite(favoriteRecipe);
    }

    public void removeFavorite(FavoriteRecipe favoriteRecipe) {
        favoritesRepository.deleteFavorite(favoriteRecipe);
    }

    public void removeFavoriteById(int id) {
        favoritesRepository.removeFavoriteById(id);
    }
}