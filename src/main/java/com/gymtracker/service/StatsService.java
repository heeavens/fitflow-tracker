package com.gymtracker.service;

import com.gymtracker.model.dto.ProgressPointDto;
import com.gymtracker.model.entity.User;
import com.gymtracker.model.enums.MuscleGroup;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StatsService {

    private final ExerciseService exerciseService;

    public StatsService(ExerciseService exerciseService) {
        this.exerciseService = exerciseService;
    }

    public List<ProgressPointDto> getProgress(User user, MuscleGroup muscleGroup, Long exerciseId) {
        if (exerciseId == null) {
            return List.of();
        }
        return exerciseService.getExerciseProgress(user, exerciseId);
    }
}
