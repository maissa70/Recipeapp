package com.example.recipeapp.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.recipeapp.model.SavedRestaurant;
import com.example.recipeapp.repository.SavedRestaurantsRepository;

import java.util.List;

public class SavedRestaurantsViewModel extends AndroidViewModel {

    private final SavedRestaurantsRepository repository;
    private final LiveData<List<SavedRestaurant>> restaurants;

    public SavedRestaurantsViewModel(@NonNull Application application) {
        super(application);
        repository = new SavedRestaurantsRepository(application);
        restaurants = repository.getAllRestaurants();
    }

    public LiveData<List<SavedRestaurant>> getRestaurants() {
        return restaurants;
    }

    public LiveData<SavedRestaurant> getRestaurantById(int id) {
        return repository.getRestaurantById(id);
    }

    public void addRestaurant(SavedRestaurant restaurant) {
        repository.insert(restaurant);
    }

    public void updateRestaurant(SavedRestaurant restaurant) {
        repository.update(restaurant);
    }

    public void deleteRestaurant(SavedRestaurant restaurant) {
        repository.delete(restaurant);
    }
}