package com.example.schedule.service;

/** Операцию над справочником выполнить нельзя (например, удалить запись, на которую есть ссылки). */
public class ReferenceDataException extends RuntimeException {

    public ReferenceDataException(String message) {
        super(message);
    }
}
