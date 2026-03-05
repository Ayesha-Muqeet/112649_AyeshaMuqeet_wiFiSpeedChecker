package com.example.wifispeedcheckerapp;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface SpeedDao {
    @Insert
    void insert(SpeedRecord record);

    @Query("SELECT * FROM speed_history ORDER BY timestamp DESC")
    List<SpeedRecord> getAllRecords();

    @Query("DELETE FROM speed_history")
    void deleteAll();
}