package com.example.wifispeedcheckerapp;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "speed_history")
public class SpeedRecord {
    @PrimaryKey(autoGenerate = true)
    public int id;
    
    public String speed;
    public String wifiName;
    public long timestamp;

    public SpeedRecord(String speed, String wifiName, long timestamp) {
        this.speed = speed;
        this.wifiName = wifiName;
        this.timestamp = timestamp;
    }
}