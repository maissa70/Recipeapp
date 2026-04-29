package com.example.recipeapp.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.recipeapp.data.local.AppDatabase;
import com.example.recipeapp.data.local.MealPlanDao;
import com.example.recipeapp.model.MealPlan;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MealPlanRepository {

    private final MealPlanDao mealPlanDao;
    private final LiveData<List<MealPlan>> allMeals;
    private final ExecutorService executorService;

    public MealPlanRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        mealPlanDao = db.mealPlanDao();
        allMeals = mealPlanDao.getAllMeals();
        executorService = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<MealPlan>> getAllMeals() {
        return allMeals;
    }

    public LiveData<List<MealPlan>> getMealsByDate(String date) {
        return mealPlanDao.getMealsByDate(date);
    }

    public void insert(MealPlan meal) {
        executorService.execute(() -> mealPlanDao.insert(meal));
    }

    public void update(MealPlan meal) {
        executorService.execute(() -> mealPlanDao.update(meal));
    }

    public void delete(MealPlan meal) {
        executorService.execute(() -> mealPlanDao.delete(meal));
    }

    public void deleteMealByDateAndType(String date, String mealType) {
        executorService.execute(() -> mealPlanDao.deleteMealByDateAndType(date, mealType));
    }
}