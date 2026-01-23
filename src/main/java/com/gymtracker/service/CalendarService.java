// [CHANGE LOG]
// - Updated getWorkoutDetails to populate new WorkoutDetailDto structure
// - Added grouping of sets by exercise
package com.gymtracker.service;

import com.gymtracker.model.dto.WorkoutDetailDto;
import com.gymtracker.model.dto.WorkoutSummaryDto;
import com.gymtracker.model.entity.User;
import com.gymtracker.model.entity.Workout;
import com.gymtracker.model.entity.WorkoutSet;
import com.gymtracker.repository.WorkoutRepository;
import com.gymtracker.repository.WorkoutSetRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CalendarService {

    private final WorkoutRepository workoutRepository;
    private final WorkoutSetRepository workoutSetRepository;

    public CalendarService(WorkoutRepository workoutRepository, WorkoutSetRepository workoutSetRepository) {
        this.workoutRepository = workoutRepository;
        this.workoutSetRepository = workoutSetRepository;
    }

    public Map<LocalDate, Long> getWorkoutsForMonth(User user, int year, int month) {
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        List<Workout> workouts = workoutRepository.findByUserAndDateBetweenOrderByDateDesc(user, startDate, endDate);

        Map<LocalDate, Long> workoutMap = new HashMap<>();
        for (Workout workout : workouts) {
            if (!workout.getIsActive()) {
                workoutMap.put(workout.getDate(), workout.getId());
            }
        }
        return workoutMap;
    }

    public WorkoutDetailDto getWorkoutDetails(User user, Long workoutId) {
        Workout workout = workoutRepository.findById(workoutId)
                .orElseThrow(() -> new IllegalArgumentException("Тренировка не найдена"));

        if (!workout.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Доступ запрещен");
        }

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

    public List<WorkoutSummaryDto> getWorkoutsForMonthList(User user, int year, int month) {
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        List<Workout> workouts = workoutRepository.findByUserAndDateBetweenOrderByDateDesc(user, startDate, endDate);

        return workouts.stream()
                .filter(w -> !w.getIsActive())
                .map(w -> {
                    List<Long> exerciseIds = workoutSetRepository.findDistinctExerciseIdsByWorkout(w);
                    return new WorkoutSummaryDto(w.getId(), w.getDate(), w.getDurationMinutes(), exerciseIds.size());
                })
                .collect(Collectors.toList());
    }
}
