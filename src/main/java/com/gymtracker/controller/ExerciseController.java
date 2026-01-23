package com.gymtracker.controller;

import com.gymtracker.model.dto.CreateExerciseDto;
import com.gymtracker.model.dto.ExerciseDto;
import com.gymtracker.model.dto.ProgressPointDto;
import com.gymtracker.model.entity.User;
import com.gymtracker.model.enums.Equipment;
import com.gymtracker.model.enums.MuscleGroup;
import com.gymtracker.service.ExerciseService;
import com.gymtracker.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/exercises")
public class ExerciseController {

    private final ExerciseService exerciseService;
    private final UserService userService;

    public ExerciseController(ExerciseService exerciseService, UserService userService) {
        this.exerciseService = exerciseService;
        this.userService = userService;
    }

    @GetMapping
    public String exercisesPage(Principal principal, Model model,
            @RequestHeader(value = "HX-Request", required = false) String hxRequest) {
        User user = userService.findByUsername(principal.getName());
        List<ExerciseDto> exercises = exerciseService.getAllExercises(user);
        model.addAttribute("exercises", exercises);
        model.addAttribute("muscleGroups", MuscleGroup.values());
        model.addAttribute("equipments", Equipment.values());
        model.addAttribute("activeTab", "exercises");

        if (hxRequest != null) {
            return "exercises/partials/content :: content";
        }
        return "exercises/index";
    }

    @GetMapping("/list")
    public String getExercisesList(Principal principal,
            @RequestParam(required = false) MuscleGroup muscleGroup,
            @RequestParam(required = false) Equipment equipment,
            @RequestParam(required = false) String search,
            Model model) {
        User user = userService.findByUsername(principal.getName());
        List<ExerciseDto> exercises = exerciseService.filterExercises(user, muscleGroup, equipment, search);
        model.addAttribute("exercises", exercises);
        return "fragments/exercise-list :: exerciseList";
    }

    @GetMapping("/search")
    @ResponseBody
    public ResponseEntity<List<ExerciseDto>> searchExercises(Principal principal,
            @RequestParam String q) {
        User user = userService.findByUsername(principal.getName());
        List<ExerciseDto> exercises = exerciseService.searchExercises(user, q);
        return ResponseEntity.ok(exercises);
    }

    @GetMapping("/by-muscle-group")
    @ResponseBody
    public ResponseEntity<List<ExerciseDto>> getByMuscleGroup(Principal principal,
            @RequestParam MuscleGroup muscleGroup) {
        User user = userService.findByUsername(principal.getName());
        List<ExerciseDto> exercises = exerciseService.getExercisesByMuscleGroup(user, muscleGroup);
        return ResponseEntity.ok(exercises);
    }

    @PostMapping
    public String createExercise(Principal principal,
            @Valid @ModelAttribute CreateExerciseDto dto,
            Model model) {
        User user = userService.findByUsername(principal.getName());
        exerciseService.createExercise(user, dto);
        List<ExerciseDto> exercises = exerciseService.getAllExercises(user);
        model.addAttribute("exercises", exercises);
        return "fragments/exercise-list :: exerciseList";
    }

    @GetMapping("/{id}/stats")
    public String getExerciseStats(@PathVariable Long id, Principal principal, Model model) {
        User user = userService.findByUsername(principal.getName());
        List<ProgressPointDto> progress = exerciseService.getExerciseProgress(user, id);
        Double personalRecord = exerciseService.getPersonalRecord(user, id);
        ExerciseDto exercise = exerciseService.getAllExercises(user).stream()
                .filter(e -> e.getId().equals(id))
                .findFirst()
                .orElse(null);

        model.addAttribute("exercise", exercise);
        model.addAttribute("progress", progress);
        model.addAttribute("personalRecord", personalRecord);
        return "fragments/exercise-stats :: statsModal";
    }

    @GetMapping("/{id}/progress")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getExerciseProgress(@PathVariable Long id, Principal principal) {
        User user = userService.findByUsername(principal.getName());
        List<ProgressPointDto> progress = exerciseService.getExerciseProgress(user, id);
        Double personalRecord = exerciseService.getPersonalRecord(user, id);
        return ResponseEntity.ok(Map.of("progress", progress, "personalRecord", personalRecord));
    }

    @GetMapping("/selector")
    public String getExerciseSelector(Principal principal, Model model) {
        try {
            System.out.println("DEBUG: Entering getExerciseSelector");
            User user = userService.findByUsername(principal.getName());

            System.out.println("DEBUG: Calling getAllExercises");
            List<ExerciseDto> exercises = exerciseService.getAllExercises(user);
            System.out.println("DEBUG: Got " + (exercises != null ? exercises.size() : "null") + " exercises");

            model.addAttribute("exercises", exercises);
            return "fragments/exercise-selector :: selector";
        } catch (Exception e) {
            System.err.println("ERROR in getExerciseSelector: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @GetMapping("/selector/list")
    public String getExerciseSelectorList(Principal principal,
            @RequestParam(required = false) MuscleGroup muscleGroup,
            @RequestParam(required = false) Equipment equipment,
            @RequestParam(required = false) String search,
            Model model) {
        User user = userService.findByUsername(principal.getName());
        List<ExerciseDto> exercises = exerciseService.filterExercises(user, muscleGroup, equipment, search);
        model.addAttribute("exercises", exercises);
        return "fragments/exercise-selector-list :: list";
    }
}
