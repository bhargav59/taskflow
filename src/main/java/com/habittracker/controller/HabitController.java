package com.habittracker.controller;

import com.habittracker.model.Habit;
import com.habittracker.service.HabitService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class HabitController {
    
    private final HabitService habitService;
    
    public HabitController(HabitService habitService) {
        this.habitService = habitService;
    }
    
    @GetMapping("/")
    public String index(Model model) {
        List<Habit> habits = habitService.getAllHabits();
        Map<Long, Boolean> completionStatus = new HashMap<>();
        
        for (Habit habit : habits) {
            completionStatus.put(habit.getId(), habitService.isCompletedToday(habit.getId()));
        }
        
        model.addAttribute("habits", habits);
        model.addAttribute("completionStatus", completionStatus);
        model.addAttribute("today", LocalDate.now());
        return "index";
    }
    
    @PostMapping("/habits")
    public String createHabit(@RequestParam String name, @RequestParam String description) {
        habitService.createHabit(name, description);
        return "redirect:/";
    }
    
    @PostMapping("/habits/{id}/toggle")
    public String toggleCompletion(@PathVariable Long id) {
        habitService.toggleCompletion(id, LocalDate.now());
        return "redirect:/";
    }
    
    @PostMapping("/habits/{id}/delete")
    public String deleteHabit(@PathVariable Long id) {
        habitService.deleteHabit(id);
        return "redirect:/";
    }
}