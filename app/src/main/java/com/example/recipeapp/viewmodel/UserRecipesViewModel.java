package com.example.recipeapp.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.recipeapp.model.UserRecipe;
import com.example.recipeapp.repository.UserRecipesRepository;

import java.util.List;

public class UserRecipesViewModel extends AndroidViewModel {

    private final UserRecipesRepository repository;
    private final LiveData<List<UserRecipe>> userRecipes;

    public UserRecipesViewModel(@NonNull Application application) {
        super(application);
        repository = new UserRecipesRepository(application);
        userRecipes = repository.getAllUserRecipes();
    }

    public LiveData<List<UserRecipe>> getUserRecipes() {
        return userRecipes;
    }

    public LiveData<UserRecipe> getUserRecipeById(int id) {
        return repository.getUserRecipeById(id);
    }

    public void addUserRecipe(UserRecipe recipe) {
        repository.insert(recipe);
    }

    public void updateUserRecipe(UserRecipe recipe) {
        repository.update(recipe);
    }

    public void deleteUserRecipe(UserRecipe recipe) {
        repository.delete(recipe);
    }
}