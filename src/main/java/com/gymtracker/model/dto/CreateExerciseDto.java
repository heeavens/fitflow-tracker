package com.gymtracker.model.dto;

import com.gymtracker.model.enums.Equipment;
import com.gymtracker.model.enums.MuscleGroup;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateExerciseDto {

    @NotBlank
    private String name;

    @NotNull
    private MuscleGroup muscleGroup;

    @NotNull
    private Equipment equipment;

    public CreateExerciseDto() {
    }

    public CreateExerciseDto(String name, MuscleGroup muscleGroup, Equipment equipment) {
        this.name = name;
        this.muscleGroup = muscleGroup;
        this.equipment = equipment;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public MuscleGroup getMuscleGroup() {
        return muscleGroup;
    }

    public void setMuscleGroup(MuscleGroup muscleGroup) {
        this.muscleGroup = muscleGroup;
    }

    public Equipment getEquipment() {
        return equipment;
    }

    public void setEquipment(Equipment equipment) {
        this.equipment = equipment;
    }
}
