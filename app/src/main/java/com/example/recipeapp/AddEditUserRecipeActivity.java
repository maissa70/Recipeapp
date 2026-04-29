package com.example.recipeapp;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.example.recipeapp.model.UserRecipe;
import com.example.recipeapp.viewmodel.UserRecipesViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class AddEditUserRecipeActivity extends AppCompatActivity {

    private static final int REQUEST_IMAGE_PICK = 1001;

    private ImageView ivUserRecipeImageDetail;
    private MaterialButton btnChooseImage;
    private TextInputEditText etTitle, etDescription, etIngredients, etInstructions, etNote;
    private MaterialButton btnSaveUserRecipe;

    private UserRecipesViewModel userRecipesViewModel;

    private int userRecipeId = -1;
    private String imageUriString = null; // URI de l'image sélectionnée

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_user_recipe);

        // Toolbar
        Toolbar toolbar = findViewById(R.id.topAppBarAddEditUserRecipe);
        setSupportActionBar(toolbar);
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbar.setNavigationOnClickListener(v -> finish());

        // Vues
        ivUserRecipeImageDetail = findViewById(R.id.ivUserRecipeImageDetail);
        btnChooseImage = findViewById(R.id.btnChooseImage);
        etTitle = findViewById(R.id.etUserRecipeTitle);
        etDescription = findViewById(R.id.etUserRecipeDescription);
        etIngredients = findViewById(R.id.etUserRecipeIngredients);
        etInstructions = findViewById(R.id.etUserRecipeInstructions);
        etNote = findViewById(R.id.etUserRecipeNote);
        btnSaveUserRecipe = findViewById(R.id.btnSaveUserRecipe);

        userRecipesViewModel = new ViewModelProvider(this).get(UserRecipesViewModel.class);

        // Lire l'ID de recette perso si on est en mode édition
        userRecipeId = getIntent().getIntExtra("user_recipe_id", -1);
        if (userRecipeId != -1) {
            // Mode édition
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Modifier la recette");
            }
            loadUserRecipeForEdit(userRecipeId);
        } else {
            // Mode création
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Nouvelle recette");
            }
        }

        // Choisir une image depuis la galerie
        btnChooseImage.setOnClickListener(v -> {
            Intent pickIntent = new Intent(Intent.ACTION_PICK);
            pickIntent.setType("image/*");
            startActivityForResult(pickIntent, REQUEST_IMAGE_PICK);
        });

        // Sauvegarder la recette
        btnSaveUserRecipe.setOnClickListener(v -> saveUserRecipe());
    }

    private void loadUserRecipeForEdit(int id) {
        userRecipesViewModel.getUserRecipeById(id).observe(this, recipe -> {
            if (recipe != null) {
                etTitle.setText(recipe.getTitle());
                etDescription.setText(recipe.getDescription());
                etIngredients.setText(recipe.getIngredients());
                etInstructions.setText(recipe.getInstructions());
                etNote.setText(recipe.getNote());
                imageUriString = recipe.getImageUri();

                if (imageUriString != null && !imageUriString.isEmpty()) {
                    Glide.with(this)
                            .load(imageUriString)
                            .placeholder(android.R.drawable.ic_menu_report_image)
                            .error(android.R.drawable.ic_menu_report_image)
                            .centerCrop()
                            .into(ivUserRecipeImageDetail);
                }
            }
        });
    }

    private void saveUserRecipe() {
        String title = safeText(etTitle);
        String description = safeText(etDescription);
        String ingredients = safeText(etIngredients);
        String instructions = safeText(etInstructions);
        String note = safeText(etNote);

        if (title.isEmpty()) {
            etTitle.setError("Titre requis");
            etTitle.requestFocus();
            return;
        }

        UserRecipe recipe = new UserRecipe(
                title,
                description,
                ingredients,
                instructions,
                note,
                imageUriString
        );

        if (userRecipeId == -1) {
            // Nouvelle recette
            userRecipesViewModel.addUserRecipe(recipe);
            Toast.makeText(this, "Recette enregistrée", Toast.LENGTH_SHORT).show();
        } else {
            // Mise à jour
            recipe.setId(userRecipeId);
            userRecipesViewModel.updateUserRecipe(recipe);
            Toast.makeText(this, "Recette mise à jour", Toast.LENGTH_SHORT).show();
        }

        finish();
    }

    private String safeText(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_IMAGE_PICK && resultCode == RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            if (imageUri != null) {
                imageUriString = imageUri.toString();
                Glide.with(this)
                        .load(imageUri)
                        .placeholder(android.R.drawable.ic_menu_report_image)
                        .error(android.R.drawable.ic_menu_report_image)
                        .centerCrop()
                        .into(ivUserRecipeImageDetail);
            }
        }
    }
}