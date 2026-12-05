package ru.edu.campus.service;

import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.Room;

@FunctionalInterface
interface RoomSelectionPolicy {
    boolean isSuitable(Room room, BookingRequest request);
}
