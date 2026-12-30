package com.habittracker.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Data
public class Habit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    private String description;
    private LocalDate createdAt;
    private int currentStreak;
    private int longestStreak;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDate.now();
        currentStreak = 0;
        longestStreak = 0;
    }
}