package com.gymtracker.model.dto;

import com.gymtracker.model.enums.Equipment;
import com.gymtracker.model.enums.MuscleGroup;

public class ExerciseDto {

    private Long id;
    private String name;
    private MuscleGroup muscleGroup;
    private Equipment equipment;
    private Boolean isCustom;
    private String iconPath;

    public ExerciseDto() {
    }

    public ExerciseDto(Long id, String name, MuscleGroup muscleGroup, Equipment equipment, Boolean isCustom,
            String iconPath) {
        this.id = id;
        this.name = name;
        this.muscleGroup = muscleGroup;
        this.equipment = equipment;
        this.isCustom = isCustom;
        this.iconPath = iconPath;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Boolean getIsCustom() {
        return isCustom;
    }

    public void setIsCustom(Boolean isCustom) {
        this.isCustom = isCustom;
    }

    public String getIconPath() {
        return iconPath;
    }

    public void setIconPath(String iconPath) {
        this.iconPath = iconPath;
    }
}
