package com.gymtracker.model.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class WorkoutDetailDto {

    private Long id;
    private LocalDate date;
    private Integer durationMinutes;
    private Map<String, List<SetInfo>> exerciseSets;

    public WorkoutDetailDto() {
    }

    public WorkoutDetailDto(Long id, LocalDate date, Integer durationMinutes, Map<String, List<SetInfo>> exerciseSets) {
        this.id = id;
        this.date = date;
        this.durationMinutes = durationMinutes;
        this.exerciseSets = exerciseSets;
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

    public Map<String, List<SetInfo>> getExerciseSets() {
        return exerciseSets;
    }

    public void setExerciseSets(Map<String, List<SetInfo>> exerciseSets) {
        this.exerciseSets = exerciseSets;
    }

    public static class SetInfo {

        private Integer setNumber;
        private Integer reps;
        private Double weight;
        private Boolean isWarmup;

        public SetInfo() {
        }

        public SetInfo(Integer setNumber, Integer reps, Double weight, Boolean isWarmup) {
            this.setNumber = setNumber;
            this.reps = reps;
            this.weight = weight;
            this.isWarmup = isWarmup;
        }

        public Integer getSetNumber() {
            return setNumber;
        }

        public void setSetNumber(Integer setNumber) {
            this.setNumber = setNumber;
        }

        public Integer getReps() {
            return reps;
        }

        public void setReps(Integer reps) {
            this.reps = reps;
        }

        public Double getWeight() {
            return weight;
        }

        public void setWeight(Double weight) {
            this.weight = weight;
        }

        public Boolean getIsWarmup() {
            return isWarmup;
        }

        public void setIsWarmup(Boolean isWarmup) {
            this.isWarmup = isWarmup;
        }
    }
}
