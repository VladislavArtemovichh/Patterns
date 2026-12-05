package ru.edu.campus;

import org.junit.jupiter.api.Test;
import ru.edu.campus.data.DemoData;
import ru.edu.campus.external.LegacyTimetableApi;
import ru.edu.campus.external.ModernTimetableApi;
import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.EventType;
import ru.edu.campus.service.BookingService;
import ru.edu.campus.timetable.LegacyTimetableAdapter;
import ru.edu.campus.timetable.ModernTimetableAdapter;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

class TimetableIntegrationTest {
    @Test
    void bothSourcesExcludeRoomsWithOverlappingSlots() {
        assertRoomFromBothSources("E201", "09:30", "10:00");
    }

    @Test
    void bothSourcesAllowStartAtEndOfBusySlot() {
        assertRoomFromBothSources("A101", "10:30", "11:00");
    }

    private void assertRoomFromBothSources(String expected, String start, String end) {
        var request = new BookingRequest(
            EventType.HYBRID, 25, LocalDate.of(2026, 12, 1),
            LocalTime.parse(start), LocalTime.parse(end), "Test Organizer"
        );
        var rooms = DemoData.rooms();
        var legacy = new BookingService(rooms, new LegacyTimetableAdapter(new LegacyTimetableApi()));
        var modern = new BookingService(rooms, new ModernTimetableAdapter(new ModernTimetableApi()));

        assertAll(
            () -> assertEquals(expected, legacy.book(request).room().id(), "legacy"),
            () -> assertEquals(expected, modern.book(request).room().id(), "modern")
        );
    }
}
