// [CHANGE LOG]
// - Added buildWeekDays method to calculate rolling 7-day window
// - Implemented workout status checking for each day
package com.gymtracker.service;

import com.gymtracker.model.dto.StreakDto;
import com.gymtracker.model.dto.WeekDayInfo;
import com.gymtracker.model.entity.User;
import com.gymtracker.model.entity.WeekStreak;
import com.gymtracker.model.entity.Workout;
import com.gymtracker.repository.WeekStreakRepository;
import com.gymtracker.repository.WorkoutRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class StreakService {

    private final WeekStreakRepository weekStreakRepository;
    private final WorkoutRepository workoutRepository;

    public StreakService(WeekStreakRepository weekStreakRepository, WorkoutRepository workoutRepository) {
        this.weekStreakRepository = weekStreakRepository;
        this.workoutRepository = workoutRepository;
    }

    public StreakDto getStreak(User user) {
        WeekStreak streak = weekStreakRepository.findByUser(user)
                .orElseGet(() -> {
                    WeekStreak newStreak = new WeekStreak(user);
                    return weekStreakRepository.save(newStreak);
                });

        updateStreakIfNeeded(user, streak);

        List<WeekDayInfo> weekDays = buildWeekDays(user);

        return new StreakDto(streak.getCurrentStreak(), streak.getLongestStreak(), weekDays);
    }

    private List<WeekDayInfo> buildWeekDays(User user) {
        LocalDate today = LocalDate.now();
        // Rolling 7-day window: [Today - 6] to [Today]
        LocalDate periodStart = today.minusDays(6);
        LocalDate periodEnd = today;

        List<Workout> workouts = workoutRepository.findByUserAndDateBetweenOrderByDateDesc(user, periodStart,
                periodEnd);
        Set<LocalDate> workoutDates = workouts.stream()
                .filter(w -> !w.getIsActive())
                .map(Workout::getDate)
                .collect(Collectors.toSet());

        List<WeekDayInfo> weekDays = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate day = periodStart.plusDays(i);
            String dayLetter = day.getDayOfWeek().name().substring(0, 1); // "M", "T", "W"...

            // Fix for "T" conflict (Tuesday/Thursday) and "S" conflict (Saturday/Sunday) if
            // desired?
            // User screenshot shows M T W T F S S.
            // Standard English days: M, T, W, T, F, S, S.
            // My dynamic substring logic gives M T W T F S S correctly.

            weekDays.add(new WeekDayInfo(
                    day.getDayOfMonth(),
                    dayLetter,
                    workoutDates.contains(day),
                    day.equals(today)));
        }

        return weekDays;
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
