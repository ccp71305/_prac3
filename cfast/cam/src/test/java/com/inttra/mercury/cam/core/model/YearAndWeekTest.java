package com.inttra.mercury.cam.core.model;

import org.junit.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;

public class YearAndWeekTest {

    @Test
    public void shouldReturnYearAndWeek() {
        //given
        Integer yearAndWeek = 201701;

        //when
        YearAndWeek smallYearAndWeek = YearAndWeek.valueOf(yearAndWeek);

        //then
        assertThat(smallYearAndWeek.getYear()).isEqualTo(2017);
        assertThat(smallYearAndWeek.getWeek()).isEqualTo(1);
    }

    @Test
    public void shouldThrowExceptionOnNonExistentWeekOfTheYear() {
        //given
        Integer yearAndWeek = 201754;

        //when
        Throwable throwable = catchThrowable(() -> YearAndWeek.valueOf(yearAndWeek));

        //then
        assertThat(throwable)
                .isNotNull()
                .isInstanceOf(YearAndWeek.InvalidWeekAndYearException.class);
    }

    @Test
    public void shouldThrowExceptionOnNull() {
        //given
        Integer yearAndWeek = null;

        //when
        Throwable throwable = catchThrowable(() -> YearAndWeek.valueOf(yearAndWeek));

        //then
        assertThat(throwable)
                .isNotNull()
                .isInstanceOf(YearAndWeek.InvalidWeekAndYearException.class);
    }

    @Test
    public void shouldFailIfInputIncorrect() {
        assertThatThrownBy(() -> YearAndWeek.valueOf(20171))
                .isInstanceOf(YearAndWeek.InvalidWeekAndYearException.class);

        assertThatThrownBy(() -> YearAndWeek.valueOf(2017123))
                .isInstanceOf(YearAndWeek.InvalidWeekAndYearException.class);
    }

    @Test
    public void shouldFailIfWeekIsOutOfRange() {
        assertThatThrownBy(() -> YearAndWeek.valueOf(199955))
                .isInstanceOf(YearAndWeek.InvalidWeekAndYearException.class);
        assertThat(YearAndWeek.isValid(199955)).isFalse();
        assertThat(YearAndWeek.isValid(199952)).isTrue();
        assertThat(YearAndWeek.isValid(2000100)).isFalse();
        assertThat(YearAndWeek.isValid(1980)).isFalse();
    }

    @Test
    public void shouldKeepFormatWhenToString() {
        assertThat(new YearAndWeek(2017, 1).toString())
                .isEqualTo("201701");
        assertThat(new YearAndWeek(2017, 10).toString())
                .isEqualTo("201710");
        assertThat(new YearAndWeek(2017, 52).toString())
                .isEqualTo("201752");
    }

    @Test
    public void shouldRepresentCorrectInt() {
        assertThat(new YearAndWeek(2017, 1).toInt())
                .isEqualTo(201701);
        assertThat(new YearAndWeek(2017, 10).toInt())
                .isEqualTo(201710);
        assertThat(new YearAndWeek(2017, 52).toInt())
                .isEqualTo(201752);
    }

    @Test
    public void shouldBeIsoWeek01() {
        Clock clock = Clock.fixed(Instant.parse("2018-12-31T10:15:30.00Z"), ZoneId.of("UTC"));
        YearAndWeek yearAndWeek = new YearAndWeek(LocalDateTime.now(clock));

        assertThat(yearAndWeek.getWeek()).isEqualTo(1);
        assertThat(yearAndWeek.getYear()).isEqualTo(2019);
    }

    @Test
    public void shouldBeIsoWeek53() {
        Clock clock = Clock.fixed(Instant.parse("2020-12-28T10:15:30.00Z"), ZoneId.of("UTC"));
        YearAndWeek yearAndWeek = new YearAndWeek(LocalDateTime.now(clock));

        assertThat(yearAndWeek.getWeek()).isEqualTo(53);
        assertThat(yearAndWeek.getYear()).isEqualTo(2020);
    }
}
