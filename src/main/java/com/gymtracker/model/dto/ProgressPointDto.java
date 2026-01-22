package com.gymtracker.model.dto;

import java.time.LocalDate;

public class ProgressPointDto {

    private LocalDate date;
    private Double maxWeight;

    public ProgressPointDto() {
    }

    public ProgressPointDto(LocalDate date, Double maxWeight) {
        this.date = date;
        this.maxWeight = maxWeight;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Double getMaxWeight() {
        return maxWeight;
    }

    public void setMaxWeight(Double maxWeight) {
        this.maxWeight = maxWeight;
    }
}
