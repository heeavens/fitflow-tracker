package com.gymtracker.model.dto;

import java.time.LocalDate;
import java.util.List;

public class WorkoutDetailDto {

    private Long id;
    private LocalDate date;
    private Integer durationMinutes;
    private Summary summary;
    private List<ExerciseDetail> exercises;

    public WorkoutDetailDto() {
    }

    public WorkoutDetailDto(Long id, LocalDate date, Integer durationMinutes, Summary summary,
            List<ExerciseDetail> exercises) {
        this.id = id;
        this.date = date;
        this.durationMinutes = durationMinutes;
        this.summary = summary;
        this.exercises = exercises;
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

    public Summary getSummary() {
        return summary;
    }

    public void setSummary(Summary summary) {
        this.summary = summary;
    }

    public List<ExerciseDetail> getExercises() {
        return exercises;
    }

    public void setExercises(List<ExerciseDetail> exercises) {
        this.exercises = exercises;
    }

    public static class Summary {
        private int totalSets;
        private int totalReps;
        private double totalVolume;

        public Summary(int totalSets, int totalReps, double totalVolume) {
            this.totalSets = totalSets;
            this.totalReps = totalReps;
            this.totalVolume = totalVolume;
        }

        public int getTotalSets() {
            return totalSets;
        }

        public int getTotalReps() {
            return totalReps;
        }

        public double getTotalVolume() {
            return totalVolume;
        }
    }

    public static class ExerciseDetail {
        private String name;
        private String muscleGroup;
        private List<SetDetail> sets;

        public ExerciseDetail(String name, String muscleGroup, List<SetDetail> sets) {
            this.name = name;
            this.muscleGroup = muscleGroup;
            this.sets = sets;
        }

        public String getName() {
            return name;
        }

        public String getMuscleGroup() {
            return muscleGroup;
        }

        public List<SetDetail> getSets() {
            return sets;
        }
    }

    public static class SetDetail {
        private int setNumber;
        private int reps;
        private double weight;
        private boolean warmup;

        public SetDetail(int setNumber, int reps, double weight, boolean warmup) {
            this.setNumber = setNumber;
            this.reps = reps;
            this.weight = weight;
            this.warmup = warmup;
        }

        public int getSetNumber() {
            return setNumber;
        }

        public int getReps() {
            return reps;
        }

        public double getWeight() {
            return weight;
        }

        public boolean isWarmup() {
            return warmup;
        }
    }
}
