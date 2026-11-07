package com.example.schedule.repository;

import com.example.schedule.entity.BellSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BellScheduleRepository extends JpaRepository<BellSchedule, Integer> {

    List<BellSchedule> findByShiftOrderByLessonNumber(Integer shift);
}