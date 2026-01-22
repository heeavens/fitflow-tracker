package com.gymtracker.repository;

import com.gymtracker.model.entity.User;
import com.gymtracker.model.entity.WeekStreak;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WeekStreakRepository extends JpaRepository<WeekStreak, Long> {

    Optional<WeekStreak> findByUser(User user);
}
