package com.example.recipeapp.viewmodel;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.recipeapp.model.RecipeApiModel;
import com.example.recipeapp.repository.RecipesRepository;

import java.util.List;

public class RecipesViewModel extends ViewModel {

    public enum State { LOADING, SUCCESS, EMPTY, ERROR }

    private final RecipesRepository recipesRepository;
    private final MutableLiveData<State> stateLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<RecipeApiModel>> recipesLiveData = new MutableLiveData<>();

    public RecipesViewModel() {
        recipesRepository = new RecipesRepository();
    }

    public LiveData<State> getState() { return stateLiveData; }
    public LiveData<List<RecipeApiModel>> getRecipes() { return recipesLiveData; }

    public void loadRecipes(int number, @Nullable String diet, @Nullable String query) {
        stateLiveData.setValue(State.LOADING);

        recipesRepository.getRecipes(number, diet, query).observeForever(recipes -> {
            if (recipes == null) {
                stateLiveData.setValue(State.ERROR);
                recipesLiveData.setValue(null);
                return;
            }
            if (recipes.isEmpty()) {
                stateLiveData.setValue(State.EMPTY);
            } else {
                stateLiveData.setValue(State.SUCCESS);
            }
            recipesLiveData.setValue(recipes);
        });
    }

    public void searchRecipes(String query, @Nullable String diet) {
        loadRecipes(20, diet, query);
    }
}