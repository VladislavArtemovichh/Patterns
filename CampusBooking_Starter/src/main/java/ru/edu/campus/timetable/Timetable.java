package ru.edu.campus.timetable;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface Timetable {
    List<BusyInterval> busyIntervals(String roomId, LocalDate date);

    record BusyInterval(LocalTime start, LocalTime end) {
    }
}
