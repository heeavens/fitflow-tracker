package com.gymtracker.service;

import com.gymtracker.model.dto.StreakDto;
import com.gymtracker.model.entity.User;
import com.gymtracker.model.entity.WeekStreak;
import com.gymtracker.repository.WeekStreakRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

@Service
public class StreakService {

    private final WeekStreakRepository weekStreakRepository;

    public StreakService(WeekStreakRepository weekStreakRepository) {
        this.weekStreakRepository = weekStreakRepository;
    }

    public StreakDto getStreak(User user) {
        WeekStreak streak = weekStreakRepository.findByUser(user)
                .orElseGet(() -> {
                    WeekStreak newStreak = new WeekStreak(user);
                    return weekStreakRepository.save(newStreak);
                });

        updateStreakIfNeeded(user, streak);

        return new StreakDto(streak.getCurrentStreak(), streak.getLongestStreak());
    }

    @Transactional
    public void updateStreak(User user, LocalDate workoutDate) {
        WeekStreak streak = weekStreakRepository.findByUser(user)
                .orElseGet(() -> {
                    WeekStreak newStreak = new WeekStreak(user);
                    return weekStreakRepository.save(newStreak);
                });

        LocalDate currentWeekStart = workoutDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        if (streak.getLastWorkoutDate() == null) {
            streak.setCurrentStreak(1);
            streak.setLastWorkoutDate(workoutDate);
        } else {
            LocalDate lastWeekStart = streak.getLastWorkoutDate()
                    .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

            if (currentWeekStart.equals(lastWeekStart)) {
                streak.setLastWorkoutDate(workoutDate);
            } else if (currentWeekStart.equals(lastWeekStart.plusWeeks(1))) {
                streak.setCurrentStreak(streak.getCurrentStreak() + 1);
                streak.setLastWorkoutDate(workoutDate);
            } else {
                streak.setCurrentStreak(1);
                streak.setLastWorkoutDate(workoutDate);
            }
        }

        if (streak.getCurrentStreak() > streak.getLongestStreak()) {
            streak.setLongestStreak(streak.getCurrentStreak());
        }

        weekStreakRepository.save(streak);
    }

    private void updateStreakIfNeeded(User user, WeekStreak streak) {
        if (streak.getLastWorkoutDate() == null) {
            return;
        }

        LocalDate today = LocalDate.now();
        LocalDate currentWeekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate lastWeekStart = streak.getLastWorkoutDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        long weeksDiff = java.time.temporal.ChronoUnit.WEEKS.between(lastWeekStart, currentWeekStart);

        if (weeksDiff > 1) {
            streak.setCurrentStreak(0);
            weekStreakRepository.save(streak);
        }
    }
}
