package com.example.schedule;

import com.example.schedule.dto.StatRow;
import com.example.schedule.service.StatsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class StatsServiceTest {

    @Autowired
    StatsService service;

    @Test
    void totalsMatchDemoData() {
        Map<String, Long> totals = service.totals();
        assertEquals(7L, totals.get("Учителей"));
        assertEquals(8L, totals.get("Предметов"));
        assertEquals(8L, totals.get("Кабинетов"));
        assertEquals(4L, totals.get("Классов"));
        assertEquals(106L, totals.get("Уроков"));
    }

    @Test
    void teacherLoadAddsUpToAllLessons() {
        long sum = service.teacherLoad().stream().mapToLong(StatRow::getValue).sum();
        assertEquals(106L, sum);
    }

    @Test
    void roomLoadAddsUpToAllLessons() {
        long sum = service.roomLoad().stream().mapToLong(StatRow::getValue).sum();
        assertEquals(106L, sum);
    }

    @Test
    void biggestValueGetsFullBarAndPercentsStayInRange() {
        List<StatRow> load = service.teacherLoad();
        assertEquals(100, load.get(0).getPercent());
        assertTrue(load.stream().allMatch(r -> r.getPercent() >= 0 && r.getPercent() <= 100));
        assertTrue(load.get(0).getValue() >= load.get(load.size() - 1).getValue());
    }

    @Test
    void usersByRoleHasRussianNames() {
        List<StatRow> roles = service.usersByRole();
        assertTrue(roles.stream().anyMatch(r -> r.getLabel().equals("Администратор")));
        assertTrue(roles.stream().anyMatch(r -> r.getLabel().equals("Учитель") && r.getValue() == 7));
    }
}