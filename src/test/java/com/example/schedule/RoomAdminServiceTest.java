package com.example.schedule;

import com.example.schedule.dto.RoomForm;
import com.example.schedule.entity.Room;
import com.example.schedule.service.ReferenceDataException;
import com.example.schedule.service.RoomAdminService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional // изменения откатываются после каждого теста
class RoomAdminServiceTest {

    @Autowired
    private RoomAdminService service;

    private RoomForm form(String number, int floor, int capacity, String type) {
        RoomForm f = new RoomForm();
        f.setNumber(number);
        f.setFloor(floor);
        f.setCapacity(capacity);
        f.setRoomType(type);
        return f;
    }

    @Test
    void searchFindsRoomsOnThirdFloor() {
        // кабинеты 301, 302, 303
        assertEquals(3, service.find("30", "number", "asc").size());
    }

    @Test
    void emptySearchReturnsAllEightRooms() {
        assertEquals(8, service.find("", "number", "asc").size());
    }

    @Test
    void sortingByCapacityPutsGymFirstWhenDescending() {
        // спортзал вмещает 60 человек - больше всех
        List<Room> rooms = service.find("", "capacity", "desc");
        assertEquals("СЗ", rooms.get(0).getNumber());
    }

    @Test
    void unknownSortFieldFallsBackToNumber() {
        assertEquals("number", service.safeSortField("capacity; DROP TABLE rooms"));
    }

    @Test
    void duplicateNumberIsRejected() {
        ReferenceDataException e = assertThrows(ReferenceDataException.class,
                () -> service.save(null, form("101", 1, 20, "Обычный")));
        assertTrue(e.getMessage().contains("уже есть"));
    }

    @Test
    void newRoomCanBeAddedAndDeleted() {
        Room r = service.save(null, form("999", 3, 20, "Обычный"));
        assertEquals(1, service.find("999", "number", "asc").size());

        service.delete(r.getId());
        assertEquals(0, service.find("999", "number", "asc").size());
    }

    @Test
    void roomWithLessonsCannotBeDeleted() {
        // кабинет 101 (id = 1) занят уроками математики
        ReferenceDataException e = assertThrows(ReferenceDataException.class,
                () -> service.delete(1));
        assertTrue(e.getMessage().contains("расписании"));
    }
}