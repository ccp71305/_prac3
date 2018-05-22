package com.inttra.mercury.oceanschedules.process.common.eventhandler.exception;

/**
 * Functional interface for handling event types
 *
 * @param <ExceptionEvent> is the event to be handled
 */
@FunctionalInterface
public interface ExceptionEventHandler<ExceptionEvent> {

    public void handle(ExceptionEvent ExceptionEvent);

}
