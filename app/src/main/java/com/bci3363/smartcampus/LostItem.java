package com.bci3363.smartcampus;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "lost_items")
public class LostItem {
    @PrimaryKey(autoGenerate = true)
    public int uid;

    private String name;
    private String date;
    private String location;
    private String imageUri;

    public LostItem(String name, String date, String location, String imageUri) {
        this.name = name;
        this.date = date;
        this.location = location;
        this.imageUri = imageUri;
    }

    public String getName() {
        return name;
    }

    public String getDate() {
        return date;
    }

    public String getLocation() {
        return location;
    }

    public String getImageUri() {
        return imageUri;
    }
}