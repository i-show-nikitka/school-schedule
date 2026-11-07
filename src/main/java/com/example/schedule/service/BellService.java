package com.example.schedule.service;

import com.example.schedule.entity.BellSchedule;
import com.example.schedule.repository.BellScheduleRepository;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Service
public class BellService {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final BellScheduleRepository bellScheduleRepository;

    public BellService(BellScheduleRepository bellScheduleRepository) {
        this.bellScheduleRepository = bellScheduleRepository;
    }

    /** Ключ для поиска времени: смена и номер урока, например "1-3". */
    public static String key(Integer shift, Integer lessonNumber) {
        return shift + "-" + lessonNumber;
    }

    /** Все звонки в виде «ключ -> 08:30–09:15». */
    public Map<String, String> loadTimes() {
        Map<String, String> times = new HashMap<>();
        for (BellSchedule bell : bellScheduleRepository.findAll()) {
            String text = bell.getStartTime().format(FORMAT) + "–" + bell.getEndTime().format(FORMAT);
            times.put(key(bell.getShift(), bell.getLessonNumber()), text);
        }
        return times;
    }
}