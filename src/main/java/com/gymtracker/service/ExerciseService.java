package com.gymtracker.service;

import com.gymtracker.model.dto.CreateExerciseDto;
import com.gymtracker.model.dto.ExerciseDto;
import com.gymtracker.model.dto.ProgressPointDto;
import com.gymtracker.model.entity.Exercise;
import com.gymtracker.model.entity.User;
import com.gymtracker.model.entity.WorkoutSet;
import com.gymtracker.model.enums.Equipment;
import com.gymtracker.model.enums.MuscleGroup;
import com.gymtracker.repository.ExerciseRepository;
import com.gymtracker.repository.WorkoutSetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ExerciseService {

    private final ExerciseRepository exerciseRepository;
    private final WorkoutSetRepository workoutSetRepository;

    public ExerciseService(ExerciseRepository exerciseRepository, WorkoutSetRepository workoutSetRepository) {
        this.exerciseRepository = exerciseRepository;
        this.workoutSetRepository = workoutSetRepository;
    }

    public List<ExerciseDto> getAllExercises(User user) {
        return exerciseRepository.findAllAvailableForUser(user).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<ExerciseDto> searchExercises(User user, String query) {
        return exerciseRepository.searchByName(user, query).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<ExerciseDto> getExercisesByMuscleGroup(User user, MuscleGroup muscleGroup) {
        return exerciseRepository.findByMuscleGroup(user, muscleGroup).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<ExerciseDto> filterExercises(User user, MuscleGroup muscleGroup, Equipment equipment, String search) {
        List<Exercise> exercises = exerciseRepository.findAllAvailableForUser(user);

        return exercises.stream()
                .filter(e -> muscleGroup == null || e.getMuscleGroup() == muscleGroup)
                .filter(e -> equipment == null || e.getEquipment() == equipment)
                .filter(e -> search == null || search.isEmpty()
                        || e.getName().toLowerCase().contains(search.toLowerCase()))
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public ExerciseDto createExercise(User user, CreateExerciseDto dto) {
        Exercise exercise = new Exercise(dto.getName(), dto.getMuscleGroup(), dto.getEquipment(), true, user);
        exercise = exerciseRepository.save(exercise);
        return toDto(exercise);
    }

    public Exercise getExerciseById(Long id) {
        return exerciseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Упражнение не найдено"));
    }

    public List<ProgressPointDto> getExerciseProgress(User user, Long exerciseId) {
        Exercise exercise = getExerciseById(exerciseId);
        List<WorkoutSet> sets = workoutSetRepository.findNonWarmupByExerciseAndUser(exercise, user);

        Map<LocalDate, Double> maxWeightByDate = new LinkedHashMap<>();
        for (WorkoutSet set : sets) {
            LocalDate date = set.getWorkout().getDate();
            maxWeightByDate.merge(date, set.getWeight(), Math::max);
        }

        List<ProgressPointDto> progress = new ArrayList<>();
        maxWeightByDate.forEach((date, weight) -> progress.add(new ProgressPointDto(date, weight)));

        Collections.reverse(progress);
        return progress.stream().limit(10).collect(Collectors.toList());
    }

    public Double getPersonalRecord(User user, Long exerciseId) {
        Exercise exercise = getExerciseById(exerciseId);
        List<WorkoutSet> sets = workoutSetRepository.findNonWarmupByExerciseAndUser(exercise, user);
        return sets.stream()
                .mapToDouble(WorkoutSet::getWeight)
                .max()
                .orElse(0.0);
    }

    private ExerciseDto toDto(Exercise exercise) {
        return new ExerciseDto(
                exercise.getId(),
                exercise.getName(),
                exercise.getMuscleGroup(),
                exercise.getEquipment(),
                exercise.getIsCustom(),
                exercise.getIconPath());
    }
}
