package com.example.schedule.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Данные формы «Добавить / изменить кабинет». */
public class RoomForm {

    @NotBlank(message = "Введите номер кабинета")
    @Size(max = 10, message = "Номер не длиннее 10 символов")
    private String number;

    @NotNull(message = "Введите этаж")
    @Min(value = 1, message = "Этаж от 1 до 5")
    @Max(value = 5, message = "Этаж от 1 до 5")
    private Integer floor;

    @NotNull(message = "Введите вместимость")
    @Min(value = 1, message = "Вместимость не меньше 1")
    @Max(value = 200, message = "Вместимость не больше 200")
    private Integer capacity;

    @NotBlank(message = "Выберите тип кабинета")
    @Pattern(regexp = "Обычный|Физический кабинет|Компьютерный класс|Спортзал|", message = "Выберите тип из списка")
    private String roomType;

    public String getNumber() { return number; }
    public void setNumber(String number) { this.number = number; }

    public Integer getFloor() { return floor; }
    public void setFloor(Integer floor) { this.floor = floor; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }
}