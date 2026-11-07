package com.example.schedule.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ClassForm {

    @NotBlank(message = "Введите название класса")
    @Size(max = 10, message = "Не длиннее 10 символов")
    private String name;

    @NotNull(message = "Выберите смену")
    @Min(value = 1, message = "Смена 1 или 2")
    @Max(value = 2, message = "Смена 1 или 2")
    private Integer shift;

    private Integer homeroomTeacherId;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getShift() { return shift; }
    public void setShift(Integer shift) { this.shift = shift; }
    public Integer getHomeroomTeacherId() { return homeroomTeacherId; }
    public void setHomeroomTeacherId(Integer homeroomTeacherId) { this.homeroomTeacherId = homeroomTeacherId; }
}