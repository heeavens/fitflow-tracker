package com.gymtracker.model.dto;

import java.util.List;

public class StreakDto {

    private Integer currentStreak;
    private Integer longestStreak;
    private List<WeekDayInfo> weekDays;

    public StreakDto() {
    }

    public StreakDto(Integer currentStreak, Integer longestStreak) {
        this.currentStreak = currentStreak;
        this.longestStreak = longestStreak;
    }

    public StreakDto(Integer currentStreak, Integer longestStreak, List<WeekDayInfo> weekDays) {
        this.currentStreak = currentStreak;
        this.longestStreak = longestStreak;
        this.weekDays = weekDays;
    }

    public Integer getCurrentStreak() {
        return currentStreak;
    }

    public void setCurrentStreak(Integer currentStreak) {
        this.currentStreak = currentStreak;
    }

    public Integer getLongestStreak() {
        return longestStreak;
    }

    public void setLongestStreak(Integer longestStreak) {
        this.longestStreak = longestStreak;
    }

    public List<WeekDayInfo> getWeekDays() {
        return weekDays;
    }

    public void setWeekDays(List<WeekDayInfo> weekDays) {
        this.weekDays = weekDays;
    }
}
