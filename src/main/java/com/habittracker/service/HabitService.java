package com.habittracker.service;

import com.habittracker.model.Habit;
import com.habittracker.model.HabitCompletion;
import com.habittracker.repository.HabitCompletionRepository;
import com.habittracker.repository.HabitRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class HabitService {
    
    private final HabitRepository habitRepository;
    private final HabitCompletionRepository completionRepository;
    
    public HabitService(HabitRepository habitRepository, HabitCompletionRepository completionRepository) {
        this.habitRepository = habitRepository;
        this.completionRepository = completionRepository;
    }
    
    public List<Habit> getAllHabits() {
        return habitRepository.findAllByOrderByCreatedAtDesc();
    }
    
    public Habit createHabit(String name, String description) {
        Habit habit = new Habit();
        habit.setName(name);
        habit.setDescription(description);
        return habitRepository.save(habit);
    }
    
    public void deleteHabit(Long id) {
        habitRepository.deleteById(id);
    }
    
    public boolean toggleCompletion(Long habitId, LocalDate date) {
        Habit habit = habitRepository.findById(habitId).orElseThrow();
        boolean exists = completionRepository.existsByHabitAndCompletionDate(habit, date);
        
        if (exists) {
            completionRepository.findByHabitAndCompletionDate(habit, date)
                .ifPresent(completionRepository::delete);
            updateStreak(habit);
            return false;
        } else {
            HabitCompletion completion = new HabitCompletion();
            completion.setHabit(habit);
            completion.setCompletionDate(date);
            completionRepository.save(completion);
            updateStreak(habit);
            return true;
        }
    }
    
    public boolean isCompletedToday(Long habitId) {
        Habit habit = habitRepository.findById(habitId).orElseThrow();
        return completionRepository.existsByHabitAndCompletionDate(habit, LocalDate.now());
    }
    
    public List<LocalDate> getCompletionDates(Long habitId) {
        Habit habit = habitRepository.findById(habitId).orElseThrow();
        return completionRepository.findByHabitOrderByCompletionDateDesc(habit)
            .stream()
            .map(HabitCompletion::getCompletionDate)
            .collect(Collectors.toList());
    }
    
    private void updateStreak(Habit habit) {
        List<HabitCompletion> completions = completionRepository
            .findByHabitOrderByCompletionDateDesc(habit);
        
        if (completions.isEmpty()) {
            habit.setCurrentStreak(0);
        } else {
            int streak = 0;
            LocalDate checkDate = LocalDate.now();
            
            for (HabitCompletion c : completions) {
                if (c.getCompletionDate().equals(checkDate) || 
                    c.getCompletionDate().equals(checkDate.minusDays(1))) {
                    streak++;
                    checkDate = c.getCompletionDate().minusDays(1);
                } else {
                    break;
                }
            }
            
            habit.setCurrentStreak(streak);
            if (streak > habit.getLongestStreak()) {
                habit.setLongestStreak(streak);
            }
        }
        
        habitRepository.save(habit);
    }
}