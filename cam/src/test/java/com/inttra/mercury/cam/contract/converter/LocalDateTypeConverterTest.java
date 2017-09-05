package com.inttra.mercury.cam.contract.converter;

import org.junit.Test;

import java.time.LocalDate;
import java.time.Month;

import static org.assertj.core.api.Assertions.assertThat;

public class LocalDateTypeConverterTest {

    private final LocalDateTypeConverter converter = new LocalDateTypeConverter();
    
    private static final String DATE_AS_STRING = "2000-02-15";
    private static final LocalDate LOCAL_DATE = LocalDate.of(2000, Month.FEBRUARY, 15);
    
    @Test
    public void convert_shouldReturnProperDateAsString() {
        // when
        final String result = converter.convert(LOCAL_DATE);

        // then
        assertThat(result).isEqualTo(DATE_AS_STRING);
    }

    @Test
    public void unconvert_shouldReturnProperLocalDateObject() {
        // when
        final LocalDate result = converter.unconvert(DATE_AS_STRING);

        // then
        assertThat(result).isEqualTo(DATE_AS_STRING);
    }

}