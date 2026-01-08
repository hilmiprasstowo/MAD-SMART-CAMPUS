package com.example.smartcampus;

public class DateItem {
    private String dayName;
    private String date;
    private boolean isToday;

    public DateItem(String dayName, String date, boolean isToday) {
        this.dayName = dayName;
        this.date = date;
        this.isToday = isToday;
    }

    public String getDayName() {
        return dayName;
    }

    public String getDate() {
        return date;
    }

    public boolean isToday() {
        return isToday;
    }
}