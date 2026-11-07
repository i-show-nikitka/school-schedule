package com.example.schedule.dto;

/** Одна строка статистики: подпись, значение и длина полоски диаграммы в процентах (0–100). */
public class StatRow {

    private final String label;
    private final long value;
    private final int percent;

    public StatRow(String label, long value, int percent) {
        this.label = label;
        this.value = value;
        this.percent = percent;
    }

    public String getLabel() { return label; }
    public long getValue() { return value; }
    public int getPercent() { return percent; }
}