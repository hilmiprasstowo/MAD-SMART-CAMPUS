package com.bci3363.smartcampus;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface LostItemDao {
    @Query("SELECT * FROM lost_items")
    List<LostItem> getAll();

    @Insert
    void insert(LostItem item);
}