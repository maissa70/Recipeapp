package com.example.recipeapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.recipeapp.R;
import com.example.recipeapp.model.RecipeApiModel;

import java.util.ArrayList;
import java.util.List;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder> {

    private List<RecipeApiModel> recipes = new ArrayList<>();
    private final OnRecipeClickListener listener;

    // Interface pour gérer le clic sur un item
    public interface OnRecipeClickListener {
        void onRecipeClick(RecipeApiModel recipe);
    }

    // Le listener est fourni par l'Activity
    public RecipeAdapter(OnRecipeClickListener listener) {
        this.listener = listener;
    }

    // Mettre à jour la liste des recettes
    public void setRecipes(List<RecipeApiModel> recipes) {
        this.recipes = recipes != null ? recipes : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recipe, parent, false);
        return new RecipeViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeViewHolder holder, int position) {
        RecipeApiModel recipe = recipes.get(position);

        holder.tvTitle.setText(recipe.getTitle());
        holder.tvId.setText("ID: " + recipe.getId());

        // Charger l'image avec Glide
        Glide.with(holder.itemView.getContext())
                .load(recipe.getImage())
                .placeholder(android.R.drawable.ic_menu_report_image)
                .error(android.R.drawable.ic_delete)
                .centerCrop()
                .into(holder.ivRecipeImage);

        // Gestion du clic sur l'item
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRecipeClick(recipe);
            }
        });
    }

    @Override
    public int getItemCount() {
        return recipes.size();
    }

    static class RecipeViewHolder extends RecyclerView.ViewHolder {

        TextView tvTitle;
        TextView tvId;
        ImageView ivRecipeImage;

        public RecipeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvRecipeTitle);
            tvId = itemView.findViewById(R.id.tvRecipeId);
            ivRecipeImage = itemView.findViewById(R.id.ivRecipeImage);
        }
    }
}