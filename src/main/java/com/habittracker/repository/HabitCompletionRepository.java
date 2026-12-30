package com.habittracker.repository;

import com.habittracker.model.Habit;
import com.habittracker.model.HabitCompletion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface HabitCompletionRepository extends JpaRepository<HabitCompletion, Long> {
    Optional<HabitCompletion> findByHabitAndCompletionDate(Habit habit, LocalDate date);
    List<HabitCompletion> findByHabitOrderByCompletionDateDesc(Habit habit);
    boolean existsByHabitAndCompletionDate(Habit habit, LocalDate date);
}