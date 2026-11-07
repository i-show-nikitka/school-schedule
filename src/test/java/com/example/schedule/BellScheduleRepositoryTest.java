package com.example.schedule;

import com.example.schedule.entity.BellSchedule;
import com.example.schedule.repository.BellScheduleRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class BellScheduleRepositoryTest {

    @Autowired
    private BellScheduleRepository bellScheduleRepository;

    @Test
    void twelveBellsAreLoaded() {
        assertEquals(12, bellScheduleRepository.count());
    }

    @Test
    void firstShiftStartsAtEight() {
        List<BellSchedule> bells = bellScheduleRepository.findByShiftOrderByLessonNumber(1);

        assertEquals(6, bells.size());
        assertEquals(LocalTime.of(8, 30), bells.get(0).getStartTime());
    }
}