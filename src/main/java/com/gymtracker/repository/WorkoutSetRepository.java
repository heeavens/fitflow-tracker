package com.gymtracker.repository;

import com.gymtracker.model.entity.Exercise;
import com.gymtracker.model.entity.User;
import com.gymtracker.model.entity.Workout;
import com.gymtracker.model.entity.WorkoutSet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkoutSetRepository extends JpaRepository<WorkoutSet, Long> {

    List<WorkoutSet> findByWorkoutOrderByCreatedAt(Workout workout);

    @Query("SELECT ws FROM WorkoutSet ws WHERE ws.exercise = :exercise AND ws.workout.user = :user ORDER BY ws.workout.date DESC")
    List<WorkoutSet> findByExerciseAndUser(@Param("exercise") Exercise exercise, @Param("user") User user);

    @Query("SELECT ws FROM WorkoutSet ws WHERE ws.exercise = :exercise AND ws.workout.user = :user AND ws.isWarmup = false ORDER BY ws.workout.date DESC")
    List<WorkoutSet> findNonWarmupByExerciseAndUser(@Param("exercise") Exercise exercise, @Param("user") User user);

    @Query("SELECT DISTINCT ws.exercise.id FROM WorkoutSet ws WHERE ws.workout = :workout")
    List<Long> findDistinctExerciseIdsByWorkout(@Param("workout") Workout workout);

    void deleteByWorkout(Workout workout);
}
