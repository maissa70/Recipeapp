package com.example.recipeapp.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.recipeapp.model.MealPlan;
import com.example.recipeapp.repository.MealPlanRepository;

import java.util.List;

public class MealPlanViewModel extends AndroidViewModel {

    private final MealPlanRepository repository;

    public MealPlanViewModel(@NonNull Application application) {
        super(application);
        repository = new MealPlanRepository(application);
    }

    // Récupérer tous les repas
    public LiveData<List<MealPlan>> getAllMeals() {
        return repository.getAllMeals();
    }

    // Récupérer les repas d'une date spécifique
    public LiveData<List<MealPlan>> getMealsByDate(String date) {
        return repository.getMealsByDate(date);
    }

    // Ajouter un repas
    public void addMeal(MealPlan meal) {
        repository.insert(meal);
    }

    // Supprimer un repas
    public void deleteMeal(MealPlan meal) {
        repository.delete(meal);
    }

    // Modifier un repas
    public void updateMeal(MealPlan meal) {
        repository.update(meal);
    }

    // Supprimer un repas par date et type
    public void deleteMealByDateAndType(String date, String mealType) {
        repository.deleteMealByDateAndType(date, mealType);
    }
}