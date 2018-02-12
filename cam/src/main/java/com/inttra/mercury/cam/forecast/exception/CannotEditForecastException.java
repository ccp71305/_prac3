package com.inttra.mercury.cam.forecast.exception;

public class CannotEditForecastException extends RuntimeException {
    public CannotEditForecastException(String error) {
        super(error);
    }

    public CannotEditForecastException() {
        super();
    }
}
