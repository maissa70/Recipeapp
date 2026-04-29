package com.example.recipeapp.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.recipeapp.data.local.AppDatabase;
import com.example.recipeapp.data.local.UserRecipeDao;
import com.example.recipeapp.model.UserRecipe;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UserRecipesRepository {

    private final UserRecipeDao userRecipeDao;
    private final LiveData<List<UserRecipe>> allUserRecipes;
    private final ExecutorService executorService;

    public UserRecipesRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        userRecipeDao = db.userRecipeDao();
        allUserRecipes = userRecipeDao.getAllUserRecipes();
        executorService = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<UserRecipe>> getAllUserRecipes() {
        return allUserRecipes;
    }

    public LiveData<UserRecipe> getUserRecipeById(int id) {
        return userRecipeDao.getUserRecipeById(id);
    }

    public void insert(UserRecipe recipe) {
        executorService.execute(() -> userRecipeDao.insert(recipe));
    }

    public void update(UserRecipe recipe) {
        executorService.execute(() -> userRecipeDao.update(recipe));
    }

    public void delete(UserRecipe recipe) {
        executorService.execute(() -> userRecipeDao.delete(recipe));
    }
}