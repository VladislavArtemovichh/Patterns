package ru.edu.campus.timetable;

import ru.edu.campus.external.LegacyTimetableApi;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public final class LegacyTimetableAdapter implements Timetable {
    private final LegacyTimetableApi api;

    public LegacyTimetableAdapter(LegacyTimetableApi api) {
        this.api = api;
    }

    @Override
    public List<BusyInterval> busyIntervals(String roomId, LocalDate date) {
        String text = api.loadBusyHours(date.toString()).getOrDefault(roomId, "");
        if (text.isBlank()) {
            return List.of();
        }

        List<BusyInterval> intervals = new ArrayList<>();
        for (String interval : text.split(";")) {
            String[] parts = interval.trim().split("-");
            intervals.add(new BusyInterval(LocalTime.parse(parts[0]), LocalTime.parse(parts[1])));
        }
        return List.copyOf(intervals);
    }
}
