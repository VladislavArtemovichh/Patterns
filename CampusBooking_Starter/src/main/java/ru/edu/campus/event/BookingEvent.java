package ru.edu.campus.event;

import ru.edu.campus.model.Booking;

public record BookingEvent(Type type, Booking booking) {
    public enum Type {
        CREATED, CANCELLED
    }
}
