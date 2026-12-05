package ru.edu.campus;

import ru.edu.campus.data.DemoData;
import ru.edu.campus.event.BookingJournal;
import ru.edu.campus.event.BookingNotifications;
import ru.edu.campus.external.LegacyTimetableApi;
import ru.edu.campus.external.ModernTimetableApi;
import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.EventType;
import ru.edu.campus.service.BookingService;
import ru.edu.campus.service.ReceiptFormatter;
import ru.edu.campus.timetable.LegacyTimetableAdapter;
import ru.edu.campus.timetable.ModernTimetableAdapter;
import ru.edu.campus.timetable.Timetable;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public final class App {
    public static void main(String[] args) {
        String source = args.length == 0 ? "legacy" : args[0];
        Timetable timetable = switch (source) {
            case "legacy" -> new LegacyTimetableAdapter(new LegacyTimetableApi());
            case "modern" -> new ModernTimetableAdapter(new ModernTimetableApi());
            default -> throw new IllegalArgumentException("Expected legacy or modern: " + source);
        };
        BookingService bookingService = new BookingService(DemoData.rooms(), timetable, List.of(
            new BookingJournal(System.out), new BookingNotifications(System.out)
        ));
        ReceiptFormatter formatter = new ReceiptFormatter();
        LocalDate day = LocalDate.of(2026, 12, 1);

        var lecture = bookingService.book(new BookingRequest(
            EventType.LECTURE, 25, day, LocalTime.of(11, 0), LocalTime.of(12, 0), "Dr. Ivanova"));
        var exam = bookingService.book(new BookingRequest(
            EventType.EXAM, 21, day, LocalTime.of(11, 0), LocalTime.of(12, 0), "Prof. Petrov"));
        var lab = bookingService.book(new BookingRequest(
            EventType.LAB, 16, day, LocalTime.of(12, 0), LocalTime.of(13, 0), "Assistant Kim"));

        System.out.println(formatter.format(lecture));
        System.out.println(formatter.format(exam));
        System.out.println(formatter.format(lab));

        var hybrid = bookingService.book(new BookingRequest(
            EventType.HYBRID, 25, day, LocalTime.of(9, 30), LocalTime.of(10, 0), "Hybrid organizer"));
        System.out.println(formatter.format(hybrid));
        bookingService.cancel(hybrid.id());
    }
}
