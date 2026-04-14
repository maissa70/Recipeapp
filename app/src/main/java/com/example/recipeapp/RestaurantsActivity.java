package com.example.recipeapp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import com.example.recipeapp.adapter.RestaurantAdapter;
import com.example.recipeapp.model.Restaurant;

import java.util.ArrayList;
import java.util.List;

public class RestaurantsActivity extends AppCompatActivity {

    private RecyclerView recyclerViewRestaurants;
    private RestaurantAdapter restaurantAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_restaurants);

        // Toolbar
        Toolbar toolbar = findViewById(R.id.topAppBarRestaurants);
        setSupportActionBar(toolbar);
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbar.setNavigationOnClickListener(v -> finish());

        recyclerViewRestaurants = findViewById(R.id.recyclerViewRestaurants);
        recyclerViewRestaurants.setLayoutManager(new LinearLayoutManager(this));

        restaurantAdapter = new RestaurantAdapter(this::openDialer);
        recyclerViewRestaurants.setAdapter(restaurantAdapter);

        restaurantAdapter.setRestaurants(getSampleRestaurants());
    }

    private List<Restaurant> getSampleRestaurants() {
        List<Restaurant> list = new ArrayList<>();
        list.add(new Restaurant("Green Fit", "12 Rue de la Santé, Paris", "+33123456789"));
        list.add(new Restaurant("Vegan Corner", "25 Avenue des Plantes, Lyon", "+33456789012"));
        list.add(new Restaurant("Healthy Bowl", "8 Boulevard Bien-être, Marseille", "+33412345678"));
        return list;
    }

    private void openDialer(String phoneNumber) {
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:" + phoneNumber));
        startActivity(intent);
    }
}