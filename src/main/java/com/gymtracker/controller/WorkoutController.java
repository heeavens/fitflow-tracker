package com.gymtracker.controller;

import com.gymtracker.model.dto.WorkoutDetailDto;
import com.gymtracker.model.dto.WorkoutSetDto;
import com.gymtracker.model.entity.User;
import com.gymtracker.model.entity.Workout;
import com.gymtracker.model.entity.WorkoutSet;
import com.gymtracker.service.UserService;
import com.gymtracker.service.WorkoutService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/workout")
public class WorkoutController {

    private final WorkoutService workoutService;
    private final UserService userService;

    public WorkoutController(WorkoutService workoutService, UserService userService) {
        this.workoutService = workoutService;
        this.userService = userService;
    }

    @PostMapping("/start")
    public String startWorkout(Principal principal, Model model) {
        User user = userService.findByUsername(principal.getName());
        try {
            Workout workout = workoutService.startWorkout(user);
            model.addAttribute("workout", workout);
            model.addAttribute("sets", List.of());
            return "fragments/workout-modal :: workoutContent";
        } catch (IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
            return "fragments/error :: message";
        }
    }

    @PostMapping("/{id}/finish")
    public String finishWorkout(@PathVariable Long id, Principal principal, Model model) {
        User user = userService.findByUsername(principal.getName());
        try {
            workoutService.finishWorkout(user, id);
            return "fragments/workout-finished :: content";
        } catch (IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
            return "fragments/error :: message";
        }
    }

    @PostMapping("/{id}/set")
    public String addSet(@PathVariable Long id,
            @Valid @ModelAttribute WorkoutSetDto dto,
            Principal principal,
            Model model) {
        User user = userService.findByUsername(principal.getName());
        try {
            WorkoutSet set = workoutService.addSet(user, id, dto);
            Workout workout = workoutService.getWorkoutById(id);
            List<WorkoutSet> sets = workoutService.getWorkoutSets(workout);
            model.addAttribute("workout", workout);
            model.addAttribute("sets", sets);
            return "fragments/workout-sets :: setsList";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "fragments/error :: message";
        }
    }

    @DeleteMapping("/set/{id}")
    public String deleteSet(@PathVariable Long id, Principal principal, Model model) {
        User user = userService.findByUsername(principal.getName());
        try {
            workoutService.deleteSet(user, id);
            return "fragments/success :: message";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "fragments/error :: message";
        }
    }

    @GetMapping("/active")
    public String getActiveWorkout(Principal principal, Model model) {
        User user = userService.findByUsername(principal.getName());
        Optional<Workout> activeWorkout = workoutService.getActiveWorkout(user);

        if (activeWorkout.isPresent()) {
            Workout workout = activeWorkout.get();
            List<WorkoutSet> sets = workoutService.getWorkoutSets(workout);
            model.addAttribute("workout", workout);
            model.addAttribute("sets", sets);
            model.addAttribute("hasActiveWorkout", true);
        } else {
            model.addAttribute("hasActiveWorkout", false);
        }

        return "fragments/workout-modal :: workoutContent";
    }

    @GetMapping("/{id}/details")
    @ResponseBody
    public ResponseEntity<WorkoutDetailDto> getWorkoutDetails(@PathVariable Long id, Principal principal) {
        User user = userService.findByUsername(principal.getName());
        WorkoutDetailDto details = workoutService.getWorkoutDetails(user, id);
        return ResponseEntity.ok(details);
    }
}
