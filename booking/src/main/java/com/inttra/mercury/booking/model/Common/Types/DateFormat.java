package com.inttra.mercury.booking.model.Common.Types;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.BiFunction;

public enum DateFormat {

    CCYYMMDDHHMMSS(DateTimeFormatter.ofPattern("uuuuMMddHHmmss"),  (formatter, dateValue) -> LocalDateTime.parse(dateValue, formatter)),
    CCYYMMDDHHMM(DateTimeFormatter.ofPattern("uuuuMMddHHmm"), (formatter, dateValue) -> LocalDateTime.parse(dateValue, formatter)),
    YYMMDDHHMM(DateTimeFormatter.ofPattern("uuuuMMddHHmm"), (formatter, dateValue) -> LocalDateTime.parse(dateValue, formatter)),
    CCYYMMDD(DateTimeFormatter.ofPattern("uuuuMMdd"), (formatter, dateValue) -> LocalDate.parse(dateValue, formatter).atTime(0, 0));

	private DateTimeFormatter formatter;
	
	private BiFunction<DateTimeFormatter, String, LocalDateTime> parser;
	
    private DateFormat(DateTimeFormatter formatter, BiFunction<DateTimeFormatter, String, LocalDateTime> parser) {
    	this.formatter = formatter;
    	this.parser = parser;
    }
    
    public LocalDateTime toLocalDateTime(String dateValue) {
    	return parser.apply(formatter, dateValue);
    }
    
    public String toString(LocalDateTime localDateTime) {
    	return localDateTime.format(formatter);
    }
    
}
