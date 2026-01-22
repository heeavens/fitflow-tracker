package com.gymtracker.model.dto;

import java.time.LocalDate;

public class WorkoutSummaryDto {

    private Long id;
    private LocalDate date;
    private Integer durationMinutes;
    private Integer exerciseCount;

    public WorkoutSummaryDto() {
    }

    public WorkoutSummaryDto(Long id, LocalDate date, Integer durationMinutes, Integer exerciseCount) {
        this.id = id;
        this.date = date;
        this.durationMinutes = durationMinutes;
        this.exerciseCount = exerciseCount;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public Integer getExerciseCount() {
        return exerciseCount;
    }

    public void setExerciseCount(Integer exerciseCount) {
        this.exerciseCount = exerciseCount;
    }
}
