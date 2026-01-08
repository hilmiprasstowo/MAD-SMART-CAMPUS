package com.example.smartcampus;

public class ClassScheduleItem {
    private String time;
    private String courseName;
    private String location;

    public ClassScheduleItem(String time, String courseName, String location) {
        this.time = time;
        this.courseName = courseName;
        this.location = location;
    }

    public String getTime() {
        return time;
    }

    public String getCourseName() {
        return courseName;
    }

    public String getLocation() {
        return location;
    }
}