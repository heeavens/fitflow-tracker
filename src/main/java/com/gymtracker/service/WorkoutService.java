// [CHANGE LOG]
// - Updated getWorkoutDetails to match new DTO structure
package com.gymtracker.service;

import com.gymtracker.model.dto.WorkoutDetailDto;
import com.gymtracker.model.dto.WorkoutSetDto;
import com.gymtracker.model.dto.WorkoutSummaryDto;
import com.gymtracker.model.entity.Exercise;
import com.gymtracker.model.entity.User;
import com.gymtracker.model.entity.Workout;
import com.gymtracker.model.entity.WorkoutSet;
import com.gymtracker.repository.WorkoutRepository;
import com.gymtracker.repository.WorkoutSetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class WorkoutService {

    private final WorkoutRepository workoutRepository;
    private final WorkoutSetRepository workoutSetRepository;
    private final ExerciseService exerciseService;
    private final StreakService streakService;

    public WorkoutService(WorkoutRepository workoutRepository, WorkoutSetRepository workoutSetRepository,
            ExerciseService exerciseService, StreakService streakService) {
        this.workoutRepository = workoutRepository;
        this.workoutSetRepository = workoutSetRepository;
        this.exerciseService = exerciseService;
        this.streakService = streakService;
    }

    @Transactional
    public Workout startWorkout(User user) {
        Optional<Workout> activeWorkout = workoutRepository.findByUserAndIsActiveTrue(user);
        if (activeWorkout.isPresent()) {
            throw new IllegalStateException("У вас уже есть активная тренировка");
        }

        Workout workout = new Workout(user);
        return workoutRepository.save(workout);
    }

    @Transactional
    public Workout finishWorkout(User user, Long workoutId) {
        Workout workout = getWorkoutById(workoutId);
        validateWorkoutOwnership(workout, user);

        if (!workout.getIsActive()) {
            throw new IllegalStateException("Тренировка уже завершена");
        }

        LocalDateTime potentialEndTime = LocalDateTime.now();
        long durationMinutes = java.time.Duration.between(workout.getStartTime(), potentialEndTime).toMinutes();

        if (durationMinutes < 1) {
            throw new IllegalStateException("Тренировка слишком короткая (менее 1 минуты). Подождите немного.");
        }

        workout.setEndTime(potentialEndTime);
        workout.setIsActive(false);

        Workout savedWorkout = workoutRepository.save(workout);
        streakService.updateStreak(user, workout.getDate());

        return savedWorkout;
    }

    @Transactional
    public WorkoutSet addSet(User user, Long workoutId, WorkoutSetDto dto) {
        Workout workout = getWorkoutById(workoutId);
        validateWorkoutOwnership(workout, user);

        if (!workout.getIsActive()) {
            throw new IllegalStateException("Нельзя добавить подход в завершенную тренировку");
        }

        Exercise exercise = exerciseService.getExerciseById(dto.getExerciseId());

        WorkoutSet set = new WorkoutSet(
                workout,
                exercise,
                dto.getSetNumber(),
                dto.getReps(),
                dto.getWeight(),
                dto.getIsWarmup() != null && dto.getIsWarmup());

        return workoutSetRepository.save(set);
    }

    @Transactional
    public void deleteSet(User user, Long setId) {
        WorkoutSet set = workoutSetRepository.findById(setId)
                .orElseThrow(() -> new IllegalArgumentException("Подход не найден"));

        validateWorkoutOwnership(set.getWorkout(), user);

        if (!set.getWorkout().getIsActive()) {
            throw new IllegalStateException("Нельзя удалить подход из завершенной тренировки");
        }

        workoutSetRepository.delete(set);
    }

    public Optional<Workout> getActiveWorkout(User user) {
        return workoutRepository.findByUserAndIsActiveTrue(user);
    }

    public Workout getWorkoutById(Long id) {
        return workoutRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Тренировка не найдена"));
    }

    public List<WorkoutSet> getWorkoutSets(Workout workout) {
        return workoutSetRepository.findByWorkoutOrderByCreatedAt(workout);
    }

    public WorkoutDetailDto getWorkoutDetails(User user, Long workoutId) {
        Workout workout = getWorkoutById(workoutId);
        validateWorkoutOwnership(workout, user);

        List<WorkoutSet> sets = workoutSetRepository.findByWorkoutOrderByCreatedAt(workout);

        // Group sets by exercise
        Map<String, List<WorkoutSet>> setsByExercise = new LinkedHashMap<>();
        // Also keep track of muscle group for each exercise
        Map<String, String> muscleGroupByExercise = new HashMap<>();

        for (WorkoutSet set : sets) {
            String exerciseName = set.getExercise().getName();
            setsByExercise.computeIfAbsent(exerciseName, k -> new ArrayList<>()).add(set);
            muscleGroupByExercise.put(exerciseName, set.getExercise().getMuscleGroup().getDisplayName());
        }

        List<WorkoutDetailDto.ExerciseDetail> exerciseDetails = new ArrayList<>();
        int totalSets = 0;
        int totalReps = 0;
        double totalVolume = 0;

        for (Map.Entry<String, List<WorkoutSet>> entry : setsByExercise.entrySet()) {
            String exerciseName = entry.getKey();
            List<WorkoutSet> exerciseSets = entry.getValue();
            String muscleGroup = muscleGroupByExercise.get(exerciseName);

            List<WorkoutDetailDto.SetDetail> setDetails = new ArrayList<>();
            for (WorkoutSet set : exerciseSets) {
                setDetails.add(new WorkoutDetailDto.SetDetail(
                        set.getSetNumber(),
                        set.getReps(),
                        set.getWeight(),
                        set.getIsWarmup()));

                if (!set.getIsWarmup()) {
                    totalSets++;
                    totalReps += set.getReps();
                    totalVolume += set.getWeight() * set.getReps();
                }
            }

            exerciseDetails.add(new WorkoutDetailDto.ExerciseDetail(exerciseName, muscleGroup, setDetails));
        }

        WorkoutDetailDto.Summary summary = new WorkoutDetailDto.Summary(totalSets, totalReps, totalVolume);

        return new WorkoutDetailDto(
                workout.getId(),
                workout.getDate(),
                workout.getDurationMinutes(),
                summary,
                exerciseDetails);
    }

    public List<WorkoutSummaryDto> getUserWorkouts(User user) {
        List<Workout> workouts = workoutRepository.findByUserOrderByDateDesc(user);
        return workouts.stream()
                .filter(w -> !w.getIsActive())
                .map(this::toSummaryDto)
                .collect(Collectors.toList());
    }

    private WorkoutSummaryDto toSummaryDto(Workout workout) {
        List<Long> exerciseIds = workoutSetRepository.findDistinctExerciseIdsByWorkout(workout);
        return new WorkoutSummaryDto(
                workout.getId(),
                workout.getDate(),
                workout.getDurationMinutes(),
                exerciseIds.size());
    }

    public Map<Exercise, List<WorkoutSet>> groupSetsByExercise(List<WorkoutSet> sets) {
        Map<Exercise, List<WorkoutSet>> grouped = new LinkedHashMap<>();
        for (WorkoutSet set : sets) {
            grouped.computeIfAbsent(set.getExercise(), k -> new ArrayList<>()).add(set);
        }
        return grouped;
    }

    private void validateWorkoutOwnership(Workout workout, User user) {
        if (!workout.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Доступ запрещен");
        }
    }
}
