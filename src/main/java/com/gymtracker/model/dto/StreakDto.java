package com.gymtracker.model.dto;

public class StreakDto {

    private Integer currentStreak;
    private Integer longestStreak;

    public StreakDto() {
    }

    public StreakDto(Integer currentStreak, Integer longestStreak) {
        this.currentStreak = currentStreak;
        this.longestStreak = longestStreak;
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
}
