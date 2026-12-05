package ru.edu.campus;

import org.junit.jupiter.api.Test;
import ru.edu.campus.data.DemoData;
import ru.edu.campus.event.BookingEvent;
import ru.edu.campus.event.BookingJournal;
import ru.edu.campus.event.BookingNotifications;
import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.EventType;
import ru.edu.campus.service.BookingService;
import ru.edu.campus.timetable.Timetable;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookingEventsTest {
    private final Timetable timetable = (roomId, date) -> List.of();
    private final BookingRequest request = new BookingRequest(
        EventType.LECTURE, 25, LocalDate.of(2026, 12, 1),
        LocalTime.of(11, 0), LocalTime.of(12, 0), "Test Organizer");

    @Test
    void journalNotificationsAndAnAdditionalSubscriberReceiveBothEvents() {
        var journal = new ByteArrayOutputStream();
        var notifications = new ByteArrayOutputStream();
        var received = new ArrayList<BookingEvent>();
        var service = new BookingService(DemoData.rooms(), timetable, List.of(
            new BookingJournal(new PrintStream(journal, true, StandardCharsets.UTF_8)),
            new BookingNotifications(new PrintStream(notifications, true, StandardCharsets.UTF_8)),
            received::add
        ));

        var booking = service.book(request);
        assertTrue(service.cancel(booking.id()));
        assertFalse(service.cancel(booking.id()));

        assertEquals(List.of(
            new BookingEvent(BookingEvent.Type.CREATED, booking),
            new BookingEvent(BookingEvent.Type.CANCELLED, booking)
        ), received);
        assertEquals(List.of(
            "[journal] CREATED booking #1 | room A101",
            "[journal] CANCELLED booking #1 | room A101"
        ), journal.toString(StandardCharsets.UTF_8).lines().toList());
        assertEquals(List.of(
            "[notification] Confirmed 1 for Test Organizer",
            "[notification] Cancelled 1"
        ), notifications.toString(StandardCharsets.UTF_8).lines().toList());
    }

    @Test
    void failingSubscriberDoesNotPreventDeliveryOrChangeBookingResult() {
        var received = new ArrayList<BookingEvent>();
        var service = new BookingService(DemoData.rooms(), timetable, List.of(
            event -> { throw new IllegalStateException("Subscriber unavailable"); },
            received::add
        ));

        var booking = service.book(request);
        assertEquals(List.of(booking), service.allBookings());
        assertTrue(service.cancel(booking.id()));
        assertTrue(service.allBookings().isEmpty());
        assertEquals(List.of(
            new BookingEvent(BookingEvent.Type.CREATED, booking),
            new BookingEvent(BookingEvent.Type.CANCELLED, booking)
        ), received);
    }
}
