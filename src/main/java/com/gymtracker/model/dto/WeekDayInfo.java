package com.gymtracker.model.dto;

public class WeekDayInfo {

    private int dayNumber;
    private String dayLetter;
    private boolean hadWorkout;
    private boolean isToday;

    public WeekDayInfo() {
    }

    public WeekDayInfo(int dayNumber, String dayLetter, boolean hadWorkout, boolean isToday) {
        this.dayNumber = dayNumber;
        this.dayLetter = dayLetter;
        this.hadWorkout = hadWorkout;
        this.isToday = isToday;
    }

    public int getDayNumber() {
        return dayNumber;
    }

    public void setDayNumber(int dayNumber) {
        this.dayNumber = dayNumber;
    }

    public String getDayLetter() {
        return dayLetter;
    }

    public void setDayLetter(String dayLetter) {
        this.dayLetter = dayLetter;
    }

    public boolean isHadWorkout() {
        return hadWorkout;
    }

    public void setHadWorkout(boolean hadWorkout) {
        this.hadWorkout = hadWorkout;
    }

    public boolean isToday() {
        return isToday;
    }

    public void setToday(boolean today) {
        isToday = today;
    }
}
