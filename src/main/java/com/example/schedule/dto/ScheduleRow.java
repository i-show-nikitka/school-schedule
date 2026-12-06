package com.example.schedule.dto;

import java.util.List;

public class ScheduleRow {

    private final int lessonNumber;
    private final Integer shift;
    private final List<ScheduleCell> cells;

    public ScheduleRow(int lessonNumber, List<ScheduleCell> cells) {
        this(lessonNumber, null, cells);
    }

    public ScheduleRow(int lessonNumber, Integer shift, List<ScheduleCell> cells) {
        this.lessonNumber = lessonNumber;
        this.shift = shift;
        this.cells = cells;
    }

    public int getLessonNumber() {
        return lessonNumber;
    }

    public Integer getShift() {
        return shift;
    }

    public List<ScheduleCell> getCells() {
        return cells;
    }
}
