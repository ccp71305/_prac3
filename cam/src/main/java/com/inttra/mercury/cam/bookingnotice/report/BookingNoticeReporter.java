package com.inttra.mercury.cam.bookingnotice.report;

import com.google.inject.Singleton;

import java.io.InputStream;

@Singleton
public class BookingNoticeReporter {

    public InputStream createReport() {
        return getClass().getClassLoader().getResourceAsStream("com/inttra/mercury/cam/bookingnotices/report/templates/daily.xlsx");
    }
}
