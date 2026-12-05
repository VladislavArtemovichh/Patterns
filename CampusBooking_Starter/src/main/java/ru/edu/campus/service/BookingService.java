package ru.edu.campus.service;

import ru.edu.campus.event.BookingEvent;
import ru.edu.campus.event.BookingNotifications;
import ru.edu.campus.external.LegacyTimetableApi;
import ru.edu.campus.model.Booking;
import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.Room;
import ru.edu.campus.timetable.LegacyTimetableAdapter;
import ru.edu.campus.timetable.Timetable;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

public final class BookingService {
    private static final System.Logger LOGGER = System.getLogger(BookingService.class.getName());

    private final List<Room> rooms;
    private final Timetable timetable;
    private final List<Consumer<BookingEvent>> subscribers;
    private final List<Booking> bookings = new ArrayList<>();
    private long nextId = 1;

    public BookingService(List<Room> rooms, LegacyTimetableApi legacyApi) {
        this(rooms, new LegacyTimetableAdapter(legacyApi));
    }

    public BookingService(List<Room> rooms, Timetable timetable) {
        this(rooms, timetable, List.of(new BookingNotifications(System.out)));
    }

    public BookingService(List<Room> rooms, Timetable timetable,
                          List<Consumer<BookingEvent>> subscribers) {
        this.rooms = List.copyOf(rooms);
        this.timetable = timetable;
        this.subscribers = List.copyOf(subscribers);
    }

    public Booking book(BookingRequest request) {
        RoomSelectionPolicy policy = RoomSelectionPolicies.forType(request.type());
        List<Room> candidates = new ArrayList<>();
        for (Room room : rooms) {
            if (policy.isSuitable(room, request) && isFree(room, request)) {
                candidates.add(room);
            }
        }
        candidates.sort(Comparator.comparingInt(Room::capacity));
        if (candidates.isEmpty()) throw new IllegalStateException("No suitable room available");

        Booking booking = new Booking(nextId++, candidates.get(0), request);
        bookings.add(booking);
        publish(new BookingEvent(BookingEvent.Type.CREATED, booking));
        return booking;
    }

    public boolean cancel(long bookingId) {
        for (int i = 0; i < bookings.size(); i++) {
            if (bookings.get(i).id() == bookingId) {
                Booking removed = bookings.remove(i);
                publish(new BookingEvent(BookingEvent.Type.CANCELLED, removed));
                return true;
            }
        }
        return false;
    }

    public List<Booking> allBookings() {
        return List.copyOf(bookings);
    }

    private void publish(BookingEvent event) {
        for (Consumer<BookingEvent> subscriber : subscribers) {
            try {
                subscriber.accept(event);
            } catch (RuntimeException failure) {
                LOGGER.log(System.Logger.Level.WARNING,
                    "Booking subscriber failed for " + event.type() + " #" + event.booking().id(), failure);
            }
        }
    }

    private boolean isFree(Room room, BookingRequest request) {
        for (Timetable.BusyInterval interval : timetable.busyIntervals(room.id(), request.date())) {
            if (overlap(request.start(), request.end(), interval.start(), interval.end())) {
                return false;
            }
        }
        for (Booking current : bookings) {
            if (current.room().id().equals(room.id())
                    && current.request().date().equals(request.date())
                    && overlap(request.start(), request.end(),
                               current.request().start(), current.request().end())) {
                return false;
            }
        }
        return true;
    }

    private boolean overlap(LocalTime firstStart, LocalTime firstEnd,
                            LocalTime secondStart, LocalTime secondEnd) {
        // Intervals are half-open: [start, end). Adjacent events do not collide.
        return firstStart.isBefore(secondEnd) && secondStart.isBefore(firstEnd);
    }
}
