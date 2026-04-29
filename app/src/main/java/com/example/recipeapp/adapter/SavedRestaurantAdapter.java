package com.example.recipeapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.recipeapp.R;
import com.example.recipeapp.model.SavedRestaurant;

import java.util.ArrayList;
import java.util.List;

public class SavedRestaurantAdapter extends RecyclerView.Adapter<SavedRestaurantAdapter.ViewHolder> {

    public interface OnSavedRestaurantListener {
        void onCallClick(SavedRestaurant restaurant);
        void onLongClick(SavedRestaurant restaurant);
    }

    private List<SavedRestaurant> restaurants = new ArrayList<>();
    private final OnSavedRestaurantListener listener;

    public SavedRestaurantAdapter(OnSavedRestaurantListener listener) {
        this.listener = listener;
    }

    public void setRestaurants(List<SavedRestaurant> list) {
        this.restaurants = list != null ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SavedRestaurantAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_saved_restaurant, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SavedRestaurantAdapter.ViewHolder holder, int position) {
        SavedRestaurant restaurant = restaurants.get(position);

        holder.tvName.setText(restaurant.getName() != null && !restaurant.getName().isEmpty()
                ? restaurant.getName()
                : "Restaurant sans nom");
        holder.tvPhone.setText(restaurant.getPhone());
        holder.tvNote.setText(restaurant.getNote() != null ? "Note : " + restaurant.getNote() : "Note : -");

        holder.btnCall.setOnClickListener(v -> {
            if (listener != null) listener.onCallClick(restaurant);
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) listener.onLongClick(restaurant);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return restaurants.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvName, tvPhone, tvNote;
        com.google.android.material.button.MaterialButton btnCall;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvSavedRestaurantName);
            tvPhone = itemView.findViewById(R.id.tvSavedRestaurantPhone);
            tvNote = itemView.findViewById(R.id.tvSavedRestaurantNote);
            btnCall = itemView.findViewById(R.id.btnCallSavedRestaurant);
        }
    }
}