package com.example.schedule;

import com.example.schedule.entity.Room;
import com.example.schedule.repository.RoomRepository;
import com.example.schedule.repository.SubjectRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class ReferenceDataTest {

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Test
    void subjectsAreLoaded() {
        assertEquals(8, subjectRepository.count());
    }

    @Test
    void roomsAreLoaded() {
        assertEquals(8, roomRepository.count());
    }

    @Test
    void roomHasNumberAndType() {
        Room room = roomRepository.findAll().get(0);
        assertNotNull(room.getNumber());
        assertNotNull(room.getRoomType());
    }
}