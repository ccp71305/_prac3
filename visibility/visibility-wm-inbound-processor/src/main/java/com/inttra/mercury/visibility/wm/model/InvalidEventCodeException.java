package com.inttra.mercury.visibility.wm.model;

import lombok.Getter;
public class InvalidEventCodeException  extends  Exception {
    @Getter
    String eventCode;

    public InvalidEventCodeException() {
    }
    public InvalidEventCodeException(String message, String eventCode) {
        super(message);
        this.eventCode = eventCode;
    }
}
