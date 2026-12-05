package ru.edu.campus.service;

import ru.edu.campus.model.EventType;
import ru.edu.campus.model.RoomType;

import java.util.Map;

final class RoomSelectionPolicies {
    private static final Map<EventType, RoomSelectionPolicy> POLICIES = Map.of(
        EventType.LECTURE, (room, request) ->
            room.type() == RoomType.LECTURE_HALL
                && room.projector()
                && room.capacity() >= request.attendees(),
        EventType.EXAM, (room, request) ->
            room.type() == RoomType.LECTURE_HALL
                && room.capacity() >= request.attendees() * 2L,
        EventType.LAB, (room, request) ->
            room.type() == RoomType.COMPUTER_LAB
                && room.capacity() >= request.attendees(),
        EventType.HYBRID, (room, request) ->
            room.type() != RoomType.COMPUTER_LAB
                && room.projector()
                && room.videoSystem()
                && room.capacity() >= request.attendees()
    );

    private RoomSelectionPolicies() {
    }

    static RoomSelectionPolicy forType(EventType type) {
        RoomSelectionPolicy policy = POLICIES.get(type);
        if (policy == null) {
            throw new UnsupportedOperationException("Event type not supported: " + type);
        }
        return policy;
    }
}
