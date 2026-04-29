package com.example.recipeapp.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.recipeapp.data.local.AppDatabase;
import com.example.recipeapp.data.local.SavedRestaurantDao;
import com.example.recipeapp.model.SavedRestaurant;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SavedRestaurantsRepository {

    private final SavedRestaurantDao dao;
    private final LiveData<List<SavedRestaurant>> allRestaurants;
    private final ExecutorService executorService;

    public SavedRestaurantsRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        dao = db.savedRestaurantDao();
        allRestaurants = dao.getAllRestaurants();
        executorService = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<SavedRestaurant>> getAllRestaurants() {
        return allRestaurants;
    }

    public LiveData<SavedRestaurant> getRestaurantById(int id) {
        return dao.getRestaurantById(id);
    }

    public void insert(SavedRestaurant restaurant) {
        executorService.execute(() -> dao.insert(restaurant));
    }

    public void update(SavedRestaurant restaurant) {
        executorService.execute(() -> dao.update(restaurant));
    }

    public void delete(SavedRestaurant restaurant) {
        executorService.execute(() -> dao.delete(restaurant));
    }
}