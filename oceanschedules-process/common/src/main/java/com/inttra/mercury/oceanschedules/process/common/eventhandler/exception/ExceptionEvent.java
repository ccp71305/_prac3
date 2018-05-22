package com.inttra.mercury.oceanschedules.process.common.eventhandler.exception;

import com.amazonaws.services.sqs.model.Message;

/**
 *
 *
 */
public class ExceptionEvent {

    private Message message;
    private String exceptionMessage;

    public ExceptionEvent(Message message, String exceptionMessage) {
        this.message = message;
        this.exceptionMessage = exceptionMessage;
    }

    public Message getMessage() {
        return message;
    }

    public void setMessage(Message message) {
        this.message = message;
    }

    public String getExceptionMessage() {
        return exceptionMessage;
    }

    public void setExceptionMessage(String exceptionMessage) {
        this.exceptionMessage = exceptionMessage;
    }

}
