package com.inttra.mercury.cam.core.converter;


import org.junit.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

public class LocalDateWithOptionalTimeTypeConverterTest {

    private LocalDateTimeConverters.OptionalTimeTypeConverter converter = new LocalDateTimeConverters.OptionalTimeTypeConverter();

    @Test
    public void shouldParseDateTime() {
        //given
        String dateTimeStr = "2017-11-22";

        //when
        LocalDateTime actual = converter.unconvert(dateTimeStr);

        //then
        assertThat(actual)
                .isEqualTo(LocalDateTime.of(2017, 11, 22, 0, 0, 0));
    }

    @Test
    public void shouldParseDateWithoutTime() {
        //given
        String dateTimeStr = "2017-11-22T01:01:01";

        //when
        LocalDateTime actual = converter.unconvert(dateTimeStr);

        //then
        assertThat(actual)
                .isEqualTo(LocalDateTime.of(2017, 11, 22, 1, 1, 1));
    }

}