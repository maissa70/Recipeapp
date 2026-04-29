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

public class RecipeHorizontalAdapter extends RecyclerView.Adapter<RecipeHorizontalAdapter.ViewHolder> {

    public interface OnRecipeClickListener {
        void onRecipeClick(RecipeApiModel recipe);
    }

    private List<RecipeApiModel> recipes = new ArrayList<>();
    private final OnRecipeClickListener listener;

    public RecipeHorizontalAdapter(OnRecipeClickListener listener) {
        this.listener = listener;
    }

    public void setRecipes(List<RecipeApiModel> recipes) {
        this.recipes = recipes != null ? recipes : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recipe_horizontal, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RecipeApiModel recipe = recipes.get(position);
        holder.tvTitle.setText(recipe.getTitle());
        holder.tvCalories.setText((int) recipe.getCalories() + " kcal");

        Glide.with(holder.itemView.getContext())
                .load(recipe.getImage())
                .placeholder(android.R.drawable.ic_menu_report_image)
                .error(android.R.drawable.ic_delete)
                .centerCrop()
                .into(holder.ivImage);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onRecipeClick(recipe);
        });
    }

    @Override
    public int getItemCount() {
        return recipes.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvTitle, tvCalories;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.ivRecipeImage);
            tvTitle = itemView.findViewById(R.id.tvRecipeTitle);
            tvCalories = itemView.findViewById(R.id.tvRecipeCalories);
        }
    }
}