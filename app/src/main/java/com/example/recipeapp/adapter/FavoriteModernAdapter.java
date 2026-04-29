package com.example.recipeapp.adapter;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.example.recipeapp.R;
import com.example.recipeapp.model.FavoriteRecipe;

import java.util.ArrayList;
import java.util.List;

public class FavoriteModernAdapter
        extends RecyclerView.Adapter<FavoriteModernAdapter.FavViewHolder> {

    public interface OnFavoriteActionListener {
        void onFavoriteClick(FavoriteRecipe recipe);
        void onFavoriteDelete(FavoriteRecipe recipe, int position);
        void onHeartClick(FavoriteRecipe recipe);
    }

    private List<FavoriteRecipe> displayList = new ArrayList<>();
    private List<FavoriteRecipe> allList = new ArrayList<>();
    private final OnFavoriteActionListener listener;
    private int lastAnimPos = -1;

    public FavoriteModernAdapter(OnFavoriteActionListener listener) {
        this.listener = listener;
    }

    // ── Données ─────────────────────────────────────────

    public void setFavorites(List<FavoriteRecipe> newList) {
        if (newList == null) newList = new ArrayList<>();
        allList = new ArrayList<>(newList);
        updateDisplay(newList);
    }

    private void updateDisplay(List<FavoriteRecipe> newList) {
        final List<FavoriteRecipe> oldList = displayList;
        final List<FavoriteRecipe> next = new ArrayList<>(newList);
        DiffUtil.DiffResult diff = DiffUtil.calculateDiff(new DiffUtil.Callback() {
            @Override public int getOldListSize() { return oldList.size(); }
            @Override public int getNewListSize() { return next.size(); }
            @Override public boolean areItemsTheSame(int o, int n) {
                return oldList.get(o).getId() == next.get(n).getId();
            }
            @Override public boolean areContentsTheSame(int o, int n) {
                return oldList.get(o).getTitle().equals(next.get(n).getTitle())
                        && oldList.get(o).getCalories() == next.get(n).getCalories();
            }
        });
        displayList = next;
        diff.dispatchUpdatesTo(this);
    }

    public void filter(String query) {
        if (query == null || query.trim().isEmpty()) {
            updateDisplay(allList);
            return;
        }
        String low = query.toLowerCase().trim();
        List<FavoriteRecipe> filtered = new ArrayList<>();
        for (FavoriteRecipe f : allList)
            if (f.getTitle().toLowerCase().contains(low)) filtered.add(f);
        updateDisplay(filtered);
    }

    public FavoriteRecipe removeAt(int pos) {
        FavoriteRecipe removed = displayList.remove(pos);
        allList.remove(removed);
        notifyItemRemoved(pos);
        return removed;
    }

    public void restoreAt(FavoriteRecipe f, int pos) {
        displayList.add(Math.min(pos, displayList.size()), f);
        allList.add(Math.min(pos, allList.size()), f);
        notifyItemInserted(pos);
    }

    // ── Adapter ─────────────────────────────────────────

    @NonNull @Override
    public FavViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_favorite_card, parent, false);
        return new FavViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull FavViewHolder h, int position) {
        FavoriteRecipe recipe = displayList.get(position);

        // Animation entrée
        if (position > lastAnimPos) {
            h.itemView.startAnimation(
                    AnimationUtils.loadAnimation(
                            h.itemView.getContext(), R.anim.item_anim_slide_up));
            lastAnimPos = position;
        }

        h.tvTitle.setText(recipe.getTitle());

        double cal = recipe.getCalories();
        h.tvCalories.setText(cal > 0
                ? String.format("🔥 %d kcal", (int) cal) : "🔥 -- kcal");
        h.tvTime.setText("⏱ 30 min");

        Glide.with(h.itemView.getContext())
                .load(recipe.getImage())
                .placeholder(R.drawable.ic_recipe_placeholder)
                .error(R.drawable.ic_error_network)
                .centerCrop()
                .transition(DrawableTransitionOptions.withCrossFade(200))
                .into(h.ivImage);

        // Cœur avec animation bounce
        h.btnHeart.setOnClickListener(v -> {
            v.animate().scaleX(0f).scaleY(0f).setDuration(120)
                    .withEndAction(() ->
                            v.animate().scaleX(1.3f).scaleY(1.3f).setDuration(120)
                                    .withEndAction(() ->
                                            v.animate().scaleX(1f).scaleY(1f)
                                                    .setDuration(80).start()
                                    ).start()
                    ).start();
            if (listener != null) listener.onHeartClick(recipe);
        });

        h.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onFavoriteClick(recipe);
        });
    }

    @Override public int getItemCount() { return displayList.size(); }

    // ── ViewHolder ───────────────────────────────────────

    static class FavViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvTitle, tvCalories, tvTime;
        RatingBar ratingBar;
        View btnHeart;

        FavViewHolder(@NonNull View v) {
            super(v);
            ivImage   = v.findViewById(R.id.ivFavoriteImage);
            tvTitle   = v.findViewById(R.id.tvFavoriteTitle);
            tvCalories= v.findViewById(R.id.tvFavoriteCalories);
            tvTime    = v.findViewById(R.id.tvFavoriteTime);
            ratingBar = v.findViewById(R.id.ratingFavorite);
            btnHeart  = v.findViewById(R.id.btnFavoriteHeart);
        }
    }

    // ── SwipeToDelete ────────────────────────────────────

    public static ItemTouchHelper buildSwipeHelper(
            FavoriteModernAdapter adapter,
            OnFavoriteActionListener listener) {

        return new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(
                0, ItemTouchHelper.LEFT) {

            final ColorDrawable bg = new ColorDrawable(Color.parseColor("#EF4444"));
            final Paint paint = new Paint();

            @Override public boolean onMove(@NonNull RecyclerView rv,
                                            @NonNull RecyclerView.ViewHolder vh,
                                            @NonNull RecyclerView.ViewHolder t) { return false; }

            @Override public void onSwiped(
                    @NonNull RecyclerView.ViewHolder vh, int dir) {
                int pos = vh.getAdapterPosition();
                FavoriteRecipe removed = adapter.removeAt(pos);
                if (listener != null) listener.onFavoriteDelete(removed, pos);
            }

            @Override public void onChildDraw(@NonNull Canvas c,
                                              @NonNull RecyclerView rv,
                                              @NonNull RecyclerView.ViewHolder vh,
                                              float dX, float dY, int state, boolean active) {

                View item = vh.itemView;
                bg.setBounds(
                        item.getRight() + (int) dX, item.getTop(),
                        item.getRight(), item.getBottom());
                bg.draw(c);

                paint.setColor(Color.WHITE);
                paint.setTextSize(46f);
                paint.setTextAlign(Paint.Align.CENTER);
                float cx = item.getRight() - 80f;
                float cy = item.getTop() + item.getHeight() / 2f + 16f;
                c.drawText("🗑", cx, cy, paint);

                super.onChildDraw(c, rv, vh, dX, dY, state, active);
            }
        });
    }
}