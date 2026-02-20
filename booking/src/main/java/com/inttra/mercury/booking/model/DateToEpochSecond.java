package com.inttra.mercury.booking.model;


import java.util.Date;

public class DateToEpochSecond {
    public Long convert(final Date date) {
        return date.getTime()/1000;
    }

    public Date unconvert(final Long epochSeconds) {
        return new Date(epochSeconds * 1000);
    }
}
