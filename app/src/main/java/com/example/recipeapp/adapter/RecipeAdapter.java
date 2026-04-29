package com.example.recipeapp.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.lifecycle.LifecycleOwner;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.example.recipeapp.R;
import com.example.recipeapp.model.RecipeApiModel;
import com.example.recipeapp.viewmodel.FavoritesViewModel;

import java.util.ArrayList;
import java.util.List;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder> {

    private List<RecipeApiModel> recipes = new ArrayList<>();
    private final OnRecipeClickListener listener;
    private final OnFavoriteToggleListener favoriteListener;
    private final FavoritesViewModel favoritesViewModel;
    private final Context context;

    public interface OnRecipeClickListener {
        void onRecipeClick(RecipeApiModel recipe);
    }

    public interface OnFavoriteToggleListener {
        void onFavoriteToggle(RecipeApiModel recipe, boolean isNowFavorite);
    }

    public RecipeAdapter(Context context, FavoritesViewModel favoritesViewModel, OnRecipeClickListener listener, OnFavoriteToggleListener favoriteListener) {
        this.context = context;
        this.favoritesViewModel = favoritesViewModel;
        this.listener = listener;
        this.favoriteListener = favoriteListener;
    }

    public void setRecipes(List<RecipeApiModel> recipes) {
        this.recipes = recipes != null ? recipes : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recipe, parent, false);
        return new RecipeViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeViewHolder holder, int position) {
        RecipeApiModel recipe = recipes.get(position);

        holder.tvTitle.setText(recipe.getTitle());
        holder.tvId.setText("ID: " + recipe.getId());

        int calories = recipe.getCalories();
        if (calories > 0) {
            holder.tvCalories.setText(String.format("≈ %d kcal", calories));
        } else {
            holder.tvCalories.setText("");
        }

        Glide.with(holder.itemView.getContext())
                .load(recipe.getImage())
                .placeholder(R.drawable.ic_recipe_placeholder)
                .error(R.drawable.ic_error_network)
                .centerCrop()
                .transition(DrawableTransitionOptions.withCrossFade())
                .into(holder.ivRecipeImage);

        // Observer le statut favori
        favoritesViewModel.getFavoriteById(recipe.getId()).observe((LifecycleOwner) context, favorite -> {
            boolean isFav = favorite != null;
            holder.ivFavorite.setImageResource(isFav ? R.drawable.ic_favorite_filled : R.drawable.ic_favorite_border);
            holder.ivFavorite.setOnClickListener(v -> {
                favoriteListener.onFavoriteToggle(recipe, !isFav);
            });
        });

        holder.itemView.setOnClickListener(v -> listener.onRecipeClick(recipe));
    }

    @Override
    public int getItemCount() {
        return recipes.size();
    }

    static class RecipeViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvId, tvCalories;
        ImageView ivRecipeImage, ivFavorite;

        public RecipeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvRecipeTitle);
            tvId = itemView.findViewById(R.id.tvRecipeId);
            tvCalories = itemView.findViewById(R.id.tvCalories);
            ivRecipeImage = itemView.findViewById(R.id.ivRecipeImage);
            ivFavorite = itemView.findViewById(R.id.ivFavorite);
        }
    }
}