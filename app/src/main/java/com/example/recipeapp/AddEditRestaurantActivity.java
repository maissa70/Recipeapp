package com.example.recipeapp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;

import android.os.Bundle;
import android.widget.Toast;

import com.example.recipeapp.model.SavedRestaurant;
import com.example.recipeapp.viewmodel.SavedRestaurantsViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class AddEditRestaurantActivity extends AppCompatActivity {

    private TextInputEditText etRestaurantName, etRestaurantPhone, etRestaurantNote;
    private MaterialButton btnSaveRestaurant;

    private SavedRestaurantsViewModel viewModel;
    private int restaurantId = -1; // pour édition future, si besoin

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_restaurant);

        // Toolbar
        Toolbar toolbar = findViewById(R.id.topAppBarAddEditRestaurant);
        setSupportActionBar(toolbar);
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbar.setNavigationOnClickListener(v -> finish());

        etRestaurantName = findViewById(R.id.etRestaurantName);
        etRestaurantPhone = findViewById(R.id.etRestaurantPhone);
        etRestaurantNote = findViewById(R.id.etRestaurantNote);
        btnSaveRestaurant = findViewById(R.id.btnSaveRestaurant);

        viewModel = new ViewModelProvider(this).get(SavedRestaurantsViewModel.class);

        // (optionnel) support d'édition plus tard via Intent extra
        restaurantId = getIntent().getIntExtra("restaurant_id", -1);
        if (restaurantId != -1 && getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Modifier restaurant");
            // pour l'instant on reste en mode création simple, on pourra charger les données plus tard
        }

        btnSaveRestaurant.setOnClickListener(v -> saveRestaurant());
    }

    private void saveRestaurant() {
        String name = etRestaurantName.getText() != null ? etRestaurantName.getText().toString().trim() : "";
        String phone = etRestaurantPhone.getText() != null ? etRestaurantPhone.getText().toString().trim() : "";
        String note = etRestaurantNote.getText() != null ? etRestaurantNote.getText().toString().trim() : "";

        if (phone.isEmpty()) {
            etRestaurantPhone.setError("Numéro requis");
            etRestaurantPhone.requestFocus();
            return;
        }

        SavedRestaurant restaurant = new SavedRestaurant(name, phone, note);

        // Pour l'instant, on ne gère que la création (id = -1)
        viewModel.addRestaurant(restaurant);

        Toast.makeText(this, "Restaurant enregistré", Toast.LENGTH_SHORT).show();
        finish();
    }
}