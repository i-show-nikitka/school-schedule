package com.example.schedule.repository;

import com.example.schedule.entity.Room;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RoomRepository extends JpaRepository<Room, Integer> {

    // Поиск по части номера кабинета, без учёта регистра.
    List<Room> findByNumberContainingIgnoreCase(String part, Sort sort);

    // Проверки на дубликат номера: при добавлении и при изменении.
    boolean existsByNumberIgnoreCase(String number);

    boolean existsByNumberIgnoreCaseAndIdNot(String number, Integer id);

    // Сколько уроков проходит в кабинете (для запрета удаления).
    @Query("select count(l) from Lesson l where l.room.id = :id")
    long countLessons(@Param("id") Integer id);
}