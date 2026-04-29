package com.example.recipeapp.model;

public class CalendarDay {

    private final String dayName;    // ex: "Lun"
    private final String dayNumber;  // ex: "12"
    private final boolean today;     // est-ce aujourd'hui ?
    private final boolean hasMealPlanned; // point indicateur

    public CalendarDay(String dayName, String dayNumber,
                       boolean today, boolean hasMealPlanned) {
        this.dayName = dayName;
        this.dayNumber = dayNumber;
        this.today = today;
        this.hasMealPlanned = hasMealPlanned;
    }

    public String getDayName() {
        return dayName;
    }

    public String getDayNumber() {
        return dayNumber;
    }

    public boolean isToday() {
        return today;
    }

    public boolean hasMealPlanned() {
        return hasMealPlanned;
    }
}