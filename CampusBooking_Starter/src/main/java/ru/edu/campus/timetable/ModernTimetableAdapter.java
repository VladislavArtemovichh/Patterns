package ru.edu.campus.timetable;

import ru.edu.campus.external.ModernTimetableApi;

import java.time.LocalDate;
import java.util.List;

public final class ModernTimetableAdapter implements Timetable {
    private final ModernTimetableApi api;

    public ModernTimetableAdapter(ModernTimetableApi api) {
        this.api = api;
    }

    @Override
    public List<BusyInterval> busyIntervals(String roomId, LocalDate date) {
        return api.occupiedSlots(date).stream()
            .filter(slot -> slot.roomId().equals(roomId) && slot.date().equals(date))
            .map(slot -> new BusyInterval(slot.start(), slot.end()))
            .toList();
    }
}
