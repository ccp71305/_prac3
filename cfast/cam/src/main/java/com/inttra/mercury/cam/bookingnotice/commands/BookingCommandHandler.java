package com.inttra.mercury.cam.bookingnotice.commands;

import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;

import java.util.List;

public interface BookingCommandHandler<T extends BookingCommand> {
    List<BookingEvent> handle(T command);
}
