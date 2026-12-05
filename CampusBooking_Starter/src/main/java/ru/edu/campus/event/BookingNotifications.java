package ru.edu.campus.event;

import java.io.PrintStream;
import java.util.function.Consumer;

public final class BookingNotifications implements Consumer<BookingEvent> {
    private final PrintStream output;

    public BookingNotifications(PrintStream output) {
        this.output = output;
    }

    @Override
    public void accept(BookingEvent event) {
        var booking = event.booking();
        switch (event.type()) {
            case CREATED -> output.println("[notification] Confirmed " + booking.id()
                + " for " + booking.request().organizer());
            case CANCELLED -> output.println("[notification] Cancelled " + booking.id());
        }
    }
}
