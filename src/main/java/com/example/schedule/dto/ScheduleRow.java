package com.example.schedule.dto;

import java.util.List;

public class ScheduleRow {

    private final int lessonNumber;
    private final List<ScheduleCell> cells;

    public ScheduleRow(int lessonNumber, List<ScheduleCell> cells) {
        this.lessonNumber = lessonNumber;
        this.cells = cells;
    }

    public int getLessonNumber() {
        return lessonNumber;
    }

    public List<ScheduleCell> getCells() {
        return cells;
    }
}