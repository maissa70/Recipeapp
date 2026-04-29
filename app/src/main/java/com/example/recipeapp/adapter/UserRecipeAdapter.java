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
import com.example.recipeapp.model.UserRecipe;

import java.util.ArrayList;
import java.util.List;

public class UserRecipeAdapter extends RecyclerView.Adapter<UserRecipeAdapter.UserRecipeViewHolder> {

    public interface OnUserRecipeListener {
        void onUserRecipeClick(UserRecipe recipe);
        void onUserRecipeLongClick(UserRecipe recipe);
        void onShareClick(UserRecipe recipe);
    }

    private List<UserRecipe> recipes = new ArrayList<>();
    private final OnUserRecipeListener listener;

    public UserRecipeAdapter(OnUserRecipeListener listener) {
        this.listener = listener;
    }

    public void setRecipes(List<UserRecipe> recipes) {
        this.recipes = recipes != null ? recipes : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public UserRecipeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_user_recipe, parent, false);
        return new UserRecipeViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull UserRecipeViewHolder holder, int position) {
        UserRecipe recipe = recipes.get(position);

        holder.tvTitle.setText(recipe.getTitle());
        holder.tvDescription.setText(recipe.getDescription() != null ? recipe.getDescription() : "");
        holder.tvNote.setText(recipe.getNote() != null ? recipe.getNote() : "");

        // Charger l'image si elle existe
        if (recipe.getImageUri() != null && !recipe.getImageUri().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(recipe.getImageUri())
                    .placeholder(android.R.drawable.ic_menu_report_image)
                    .error(android.R.drawable.ic_menu_report_image)
                    .centerCrop()
                    .into(holder.ivImage);
        } else {
            holder.ivImage.setImageResource(android.R.drawable.ic_menu_report_image);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onUserRecipeClick(recipe);
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) listener.onUserRecipeLongClick(recipe);
            return true;
        });

        holder.ivShare.setOnClickListener(v -> {
            if (listener != null) listener.onShareClick(recipe);
        });
    }

    @Override
    public int getItemCount() {
        return recipes.size();
    }

    static class UserRecipeViewHolder extends RecyclerView.ViewHolder {

        ImageView ivImage, ivShare;
        TextView tvTitle, tvDescription, tvNote;

        public UserRecipeViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.ivUserRecipeImage);
            ivShare = itemView.findViewById(R.id.ivShareUserRecipe);
            tvTitle = itemView.findViewById(R.id.tvUserRecipeTitle);
            tvDescription = itemView.findViewById(R.id.tvUserRecipeDescription);
            tvNote = itemView.findViewById(R.id.tvUserRecipeNote);
        }
    }
}