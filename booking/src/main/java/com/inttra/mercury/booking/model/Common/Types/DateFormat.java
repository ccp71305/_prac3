package com.inttra.mercury.booking.model.Common.Types;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Function;

public enum DateFormat {

    CCYYMMDDHHMMSS(x -> LocalDateTime.parse(x, DateTimeFormatter.ofPattern("uuuuMMddHHmmss"))),
    CCYYMMDDHHMM(x -> LocalDateTime.parse(x, DateTimeFormatter.ofPattern("uuuuMMddHHmm"))),
    CCYYMMDD(x -> LocalDate.parse(x, DateTimeFormatter.ofPattern("uuuuMMdd")).atTime(0, 0));
    
    private Function<String, LocalDateTime> parser;
    
    private DateFormat(Function<String, LocalDateTime> parser) {
    	this.parser = parser;
    }
    
    public LocalDateTime toLocalDateTime(String dateValue) {
    	return parser.apply(dateValue);
    }
    
}
