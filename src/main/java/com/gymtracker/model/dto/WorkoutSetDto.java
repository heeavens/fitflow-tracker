package com.gymtracker.model.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class WorkoutSetDto {

    @NotNull
    private Long exerciseId;

    @NotNull
    @Min(1)
    private Integer setNumber;

    @NotNull
    @Min(1)
    private Integer reps;

    @NotNull
    @Min(0)
    private Double weight;

    private Boolean isWarmup = false;

    public WorkoutSetDto() {
    }

    public WorkoutSetDto(Long exerciseId, Integer setNumber, Integer reps, Double weight, Boolean isWarmup) {
        this.exerciseId = exerciseId;
        this.setNumber = setNumber;
        this.reps = reps;
        this.weight = weight;
        this.isWarmup = isWarmup;
    }

    public Long getExerciseId() {
        return exerciseId;
    }

    public void setExerciseId(Long exerciseId) {
        this.exerciseId = exerciseId;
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
