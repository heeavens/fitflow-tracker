package com.gymtracker.controller;

import com.gymtracker.model.dto.ExerciseDto;
import com.gymtracker.model.dto.ProgressPointDto;
import com.gymtracker.model.dto.StreakDto;
import com.gymtracker.model.entity.User;
import com.gymtracker.model.entity.Workout;
import com.gymtracker.model.entity.WorkoutSet;
import com.gymtracker.model.enums.MuscleGroup;
import com.gymtracker.service.*;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

@Controller
public class StatsController {

    private final StreakService streakService;
    private final StatsService statsService;
    private final ExerciseService exerciseService;
    private final WorkoutService workoutService;
    private final UserService userService;

    public StatsController(StreakService streakService, StatsService statsService,
            ExerciseService exerciseService, WorkoutService workoutService,
            UserService userService) {
        this.streakService = streakService;
        this.statsService = statsService;
        this.exerciseService = exerciseService;
        this.workoutService = workoutService;
        this.userService = userService;
    }

    @GetMapping("/")
    public String homePage(Principal principal, Model model,
            @RequestHeader(value = "HX-Request", required = false) String hxRequest) {
        User user = userService.findByUsername(principal.getName());

        StreakDto streak = streakService.getStreak(user);
        model.addAttribute("streak", streak);

        List<ExerciseDto> exercises = exerciseService.getAllExercises(user);
        model.addAttribute("exercises", exercises);
        model.addAttribute("muscleGroups", MuscleGroup.values());

        Optional<Workout> activeWorkout = workoutService.getActiveWorkout(user);
        if (activeWorkout.isPresent()) {
            Workout workout = activeWorkout.get();
            List<WorkoutSet> sets = workoutService.getWorkoutSets(workout);
            model.addAttribute("activeWorkout", workout);
            model.addAttribute("activeSets", sets);
        }
        model.addAttribute("hasActiveWorkout", activeWorkout.isPresent());
        model.addAttribute("activeTab", "stats");

        if (hxRequest != null) {
            return "stats/partials/content :: content";
        }
        return "stats/index";
    }

    @GetMapping("/stats/streak")
    public String getStreak(Principal principal, Model model) {
        User user = userService.findByUsername(principal.getName());
        StreakDto streak = streakService.getStreak(user);
        model.addAttribute("streak", streak);
        return "fragments/streak :: streakCard";
    }

    @GetMapping("/stats/streak/json")
    @ResponseBody
    public ResponseEntity<StreakDto> getStreakJson(Principal principal) {
        User user = userService.findByUsername(principal.getName());
        StreakDto streak = streakService.getStreak(user);
        return ResponseEntity.ok(streak);
    }

    @GetMapping("/stats/progress")
    public String getProgress(Principal principal,
            @RequestParam(required = false) MuscleGroup muscleGroup,
            @RequestParam(required = false) Long exerciseId,
            Model model) {
        User user = userService.findByUsername(principal.getName());
        List<ProgressPointDto> progress = statsService.getProgress(user, muscleGroup, exerciseId);
        model.addAttribute("progress", progress);
        return "fragments/progress-chart :: chart";
    }

    @GetMapping("/stats/progress/json")
    @ResponseBody
    public ResponseEntity<List<ProgressPointDto>> getProgressJson(Principal principal,
            @RequestParam(required = false) MuscleGroup muscleGroup,
            @RequestParam(required = false) Long exerciseId) {
        User user = userService.findByUsername(principal.getName());
        List<ProgressPointDto> progress = statsService.getProgress(user, muscleGroup, exerciseId);
        return ResponseEntity.ok(progress);
    }

    @GetMapping("/stats/exercises-by-muscle")
    @ResponseBody
    public ResponseEntity<List<ExerciseDto>> getExercisesByMuscle(Principal principal,
            @RequestParam MuscleGroup muscleGroup) {
        User user = userService.findByUsername(principal.getName());
        List<ExerciseDto> exercises = exerciseService.getExercisesByMuscleGroup(user, muscleGroup);
        return ResponseEntity.ok(exercises);
    }
}
