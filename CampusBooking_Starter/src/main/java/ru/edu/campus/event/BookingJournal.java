package ru.edu.campus.event;

import java.io.PrintStream;
import java.util.function.Consumer;

public final class BookingJournal implements Consumer<BookingEvent> {
    private final PrintStream output;

    public BookingJournal(PrintStream output) {
        this.output = output;
    }

    @Override
    public void accept(BookingEvent event) {
        var booking = event.booking();
        output.println("[journal] " + event.type() + " booking #" + booking.id()
            + " | room " + booking.room().id());
    }
}
