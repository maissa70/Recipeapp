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
import com.example.recipeapp.model.FavoriteRecipe;

import java.util.ArrayList;
import java.util.List;

public class FavoriteAdapter extends RecyclerView.Adapter<FavoriteAdapter.FavoriteViewHolder> {

    private List<FavoriteRecipe> favorites = new ArrayList<>();
    private final OnFavoriteClickListener listener;

    // Interface pour gérer les actions sur un favori
    public interface OnFavoriteClickListener {
        void onFavoriteLongClick(FavoriteRecipe favorite);
    }

    public FavoriteAdapter(OnFavoriteClickListener listener) {
        this.listener = listener;
    }

    public void setFavorites(List<FavoriteRecipe> favorites) {
        this.favorites = favorites != null ? favorites : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FavoriteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                // On réutilise le même layout que pour les recettes API
                .inflate(R.layout.item_recipe, parent, false);
        return new FavoriteViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull FavoriteViewHolder holder, int position) {
        FavoriteRecipe favorite = favorites.get(position);

        holder.tvTitle.setText(favorite.getTitle());
        holder.tvId.setText("ID: " + favorite.getId());

        Glide.with(holder.itemView.getContext())
                .load(favorite.getImage())
                .placeholder(android.R.drawable.ic_menu_report_image)
                .error(android.R.drawable.ic_delete)
                .centerCrop()
                .into(holder.ivRecipeImage);

        // Long clic pour supprimer le favori
        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onFavoriteLongClick(favorite);
            }
            return true; // évite d'autres événements de clic
        });
    }

    @Override
    public int getItemCount() {
        return favorites.size();
    }

    static class FavoriteViewHolder extends RecyclerView.ViewHolder {

        TextView tvTitle;
        TextView tvId;
        ImageView ivRecipeImage;

        public FavoriteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvRecipeTitle);
            tvId = itemView.findViewById(R.id.tvRecipeId);
            ivRecipeImage = itemView.findViewById(R.id.ivRecipeImage);
        }
    }
}