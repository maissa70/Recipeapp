package com.example.recipeapp.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.recipeapp.R;
import com.example.recipeapp.model.CalendarDay;

import java.util.List;

public class CalendarDayAdapter
        extends RecyclerView.Adapter<CalendarDayAdapter.DayHolder> {

    public interface OnDayClickListener {
        void onDayClick(int position);
    }

    private final List<CalendarDay> days;
    private final OnDayClickListener listener;
    private int selectedPos = -1;

    public CalendarDayAdapter(List<CalendarDay> days, OnDayClickListener l) {
        this.days = days;
        this.listener = l;
    }

    public void setSelectedPosition(int pos) {
        int old = selectedPos;
        selectedPos = pos;
        if (old >= 0) notifyItemChanged(old);
        notifyItemChanged(pos);
    }

    @NonNull @Override
    public DayHolder onCreateViewHolder(@NonNull ViewGroup parent, int vt) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_calendar_day, parent, false);
        return new DayHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull DayHolder h, int pos) {
        CalendarDay day = days.get(pos);
        Context ctx = h.itemView.getContext();

        h.tvName.setText(day.getDayName());
        h.tvNumber.setText(day.getDayNumber());

        boolean selected = (pos == selectedPos);
        boolean today    = day.isToday();

        if (selected) {
            h.tvNumber.setBackgroundResource(R.drawable.bg_calendar_day_selected);
            h.tvNumber.setTextColor(
                    ContextCompat.getColor(ctx, android.R.color.white));
            h.tvName.setTextColor(
                    ContextCompat.getColor(ctx, R.color.md_theme_primary));
        } else if (today) {
            h.tvNumber.setBackgroundResource(R.drawable.bg_calendar_day_today);
            h.tvNumber.setTextColor(
                    ContextCompat.getColor(ctx, R.color.md_theme_primary));
            h.tvName.setTextColor(
                    ContextCompat.getColor(ctx, R.color.md_theme_primary));
        } else {
            h.tvNumber.setBackgroundResource(R.drawable.bg_calendar_day_normal);
            h.tvNumber.setTextColor(
                    ContextCompat.getColor(ctx, R.color.md_theme_onBackground));
            h.tvName.setTextColor(
                    ContextCompat.getColor(ctx, R.color.md_theme_outline));
        }

        h.dot.setVisibility(day.hasMealPlanned() ? View.VISIBLE : View.INVISIBLE);
        h.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onDayClick(pos);
        });
    }

    @Override public int getItemCount() { return days.size(); }

    static class DayHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvNumber;
        View dot;

        DayHolder(@NonNull View v) {
            super(v);
            tvName   = v.findViewById(R.id.tvCalDayName);
            tvNumber = v.findViewById(R.id.tvCalDayNumber);
            dot      = v.findViewById(R.id.dotCalMeal);
        }
    }
}