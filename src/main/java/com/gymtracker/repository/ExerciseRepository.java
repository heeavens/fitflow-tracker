package com.gymtracker.repository;

import com.gymtracker.model.entity.Exercise;
import com.gymtracker.model.entity.User;
import com.gymtracker.model.enums.MuscleGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExerciseRepository extends JpaRepository<Exercise, Long> {

    @Query("SELECT e FROM Exercise e WHERE e.user IS NULL OR e.user = :user")
    List<Exercise> findAllAvailableForUser(@Param("user") User user);

    @Query("SELECT e FROM Exercise e WHERE (e.user IS NULL OR e.user = :user) AND LOWER(e.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Exercise> searchByName(@Param("user") User user, @Param("query") String query);

    @Query("SELECT e FROM Exercise e WHERE (e.user IS NULL OR e.user = :user) AND e.muscleGroup = :muscleGroup")
    List<Exercise> findByMuscleGroup(@Param("user") User user, @Param("muscleGroup") MuscleGroup muscleGroup);

    List<Exercise> findByUserIsNull();
}
