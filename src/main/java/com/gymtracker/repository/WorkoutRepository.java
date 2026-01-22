package com.gymtracker.repository;

import com.gymtracker.model.entity.User;
import com.gymtracker.model.entity.Workout;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface WorkoutRepository extends JpaRepository<Workout, Long> {

    Optional<Workout> findByUserAndIsActiveTrue(User user);

    List<Workout> findByUserAndDateBetweenOrderByDateDesc(User user, LocalDate startDate, LocalDate endDate);

    List<Workout> findByUserOrderByDateDesc(User user);

    boolean existsByUserAndDateBetween(User user, LocalDate startDate, LocalDate endDate);
}
