package com.inttra.mercury.cam.core.converter;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;

public interface LocalDateTimeConverters {
    DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS");

    DateTimeFormatter OPTIONAL_TIME_FORMATTER = new DateTimeFormatterBuilder()
            .append(DateTimeFormatter.ISO_LOCAL_DATE)
            .optionalStart()
            .appendLiteral('T')
            .append(DateTimeFormatter.ISO_LOCAL_TIME)
            .optionalEnd()
            .parseDefaulting(ChronoField.HOUR_OF_DAY, 0)
            .parseDefaulting(ChronoField.MINUTE_OF_HOUR, 0)
            .parseDefaulting(ChronoField.SECOND_OF_MINUTE, 0)
            .toFormatter();

    class ExternalBookingTimeConverter implements DynamoDBTypeConverter<String, LocalDateTime> {

        @Override
        public String convert(LocalDateTime localDateTime) {
            return (localDateTime != null) ? DATE_TIME_FORMATTER.format(localDateTime) : null;
        }

        @Override
        public LocalDateTime unconvert(String date) {
            return (date != null) ? LocalDateTime.parse(date, DATE_TIME_FORMATTER) : null;
        }
    }

    class OptionalTimeTypeConverter implements DynamoDBTypeConverter<String, LocalDateTime> {

        @Override
        public String convert(LocalDateTime localDateTime) {
            return (localDateTime != null) ? OPTIONAL_TIME_FORMATTER.format(localDateTime) : null;
        }

        @Override
        public LocalDateTime unconvert(String date) {
            return (date != null) ? LocalDateTime.parse(date, OPTIONAL_TIME_FORMATTER) : null;
        }
    }
}
