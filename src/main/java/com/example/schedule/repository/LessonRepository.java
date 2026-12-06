package com.example.schedule.repository;

import com.example.schedule.entity.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LessonRepository extends JpaRepository<Lesson, Integer> {

    // Расписание учителя / класса / кабинета. join fetch сразу подгружает связанные объекты.
    @Query("""
            select l from Lesson l
            join fetch l.schoolClass
            join fetch l.subject
            join fetch l.teacher
            join fetch l.room
            where l.teacher.id = :teacherId
            order by l.dayOfWeek, l.lessonNumber
            """)
    List<Lesson> findByTeacher(@Param("teacherId") Integer teacherId);

    @Query("""
            select l from Lesson l
            join fetch l.schoolClass
            join fetch l.subject
            join fetch l.teacher
            join fetch l.room
            where l.schoolClass.id = :classId
            order by l.dayOfWeek, l.lessonNumber
            """)
    List<Lesson> findByClass(@Param("classId") Integer classId);

    @Query("""
            select l from Lesson l
            join fetch l.schoolClass
            join fetch l.subject
            join fetch l.teacher
            join fetch l.room
            where l.room.id = :roomId
            order by l.dayOfWeek, l.lessonNumber
            """)
    List<Lesson> findByRoom(@Param("roomId") Integer roomId);

    // Все уроки для таблицы завуча.
    @Query("""
            select l from Lesson l
            join fetch l.schoolClass
            join fetch l.subject
            join fetch l.teacher
            join fetch l.room
            order by l.schoolClass.name, l.dayOfWeek, l.lessonNumber
            """)
    List<Lesson> findAllWithDetails();

    // Проверки конфликтов: сколько ДРУГИХ уроков (id <> excludeId) занимают тот же слот.
    @Query("""
            select count(l) from Lesson l
            where l.dayOfWeek = :day and l.lessonNumber = :num
              and l.schoolClass.id = :classId and l.id <> :excludeId
            """)
    long countClassBusy(@Param("day") Integer day, @Param("num") Integer num,
                        @Param("classId") Integer classId, @Param("excludeId") Integer excludeId);

    @Query("""
            select count(l) from Lesson l
            where l.dayOfWeek = :day and l.lessonNumber = :num
              and l.schoolClass.shift = :shift
              and l.teacher.id = :teacherId and l.id <> :excludeId
            """)
    long countTeacherBusy(@Param("day") Integer day, @Param("num") Integer num,
                          @Param("shift") Integer shift, @Param("teacherId") Integer teacherId,
                          @Param("excludeId") Integer excludeId);

    @Query("""
            select count(l) from Lesson l
            where l.dayOfWeek = :day and l.lessonNumber = :num
              and l.schoolClass.shift = :shift
              and l.room.id = :roomId and l.id <> :excludeId
            """)
    long countRoomBusy(@Param("day") Integer day, @Param("num") Integer num,
                       @Param("shift") Integer shift, @Param("roomId") Integer roomId,
                       @Param("excludeId") Integer excludeId);
}
