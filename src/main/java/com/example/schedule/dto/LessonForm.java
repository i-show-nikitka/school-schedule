package com.example.schedule.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Данные формы «Добавить / изменить урок». */
public class LessonForm {

    @NotNull(message = "Выберите класс")
    private Integer classId;

    @NotNull(message = "Выберите день недели")
    @Min(value = 1, message = "День недели от 1 до 5")
    @Max(value = 5, message = "День недели от 1 до 5")
    private Integer dayOfWeek;

    @NotNull(message = "Выберите номер урока")
    @Min(value = 1, message = "Номер урока от 1 до 6")
    @Max(value = 6, message = "Номер урока от 1 до 6")
    private Integer lessonNumber;

    @NotNull(message = "Выберите предмет")
    private Integer subjectId;

    @NotNull(message = "Выберите учителя")
    private Integer teacherId;

    @NotNull(message = "Выберите кабинет")
    private Integer roomId;

    public Integer getClassId() { return classId; }
    public void setClassId(Integer classId) { this.classId = classId; }

    public Integer getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(Integer dayOfWeek) { this.dayOfWeek = dayOfWeek; }

    public Integer getLessonNumber() { return lessonNumber; }
    public void setLessonNumber(Integer lessonNumber) { this.lessonNumber = lessonNumber; }

    public Integer getSubjectId() { return subjectId; }
    public void setSubjectId(Integer subjectId) { this.subjectId = subjectId; }

    public Integer getTeacherId() { return teacherId; }
    public void setTeacherId(Integer teacherId) { this.teacherId = teacherId; }

    public Integer getRoomId() { return roomId; }
    public void setRoomId(Integer roomId) { this.roomId = roomId; }
}