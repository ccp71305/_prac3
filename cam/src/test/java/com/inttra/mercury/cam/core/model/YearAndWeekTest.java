package com.inttra.mercury.cam.core.model;

import org.junit.Test;

import java.time.DateTimeException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class YearAndWeekTest {

    @Test
    public void shouldAcceptCorrectValues() {
        YearAndWeek smallYearAndWeek = YearAndWeek.valueOf(201700);
        assertThat(smallYearAndWeek.getYear()).isEqualTo(2017);
        assertThat(smallYearAndWeek.getWeek()).isEqualTo(0);


        YearAndWeek yearAndWeek = YearAndWeek.valueOf(201735);
        assertThat(yearAndWeek.getYear()).isEqualTo(2017);
        assertThat(yearAndWeek.getWeek()).isEqualTo(35);
    }

    @Test
    public void shouldFailIfInputIncorrect() {
        assertThatThrownBy(() -> YearAndWeek.valueOf(null))
                .isInstanceOf(YearAndWeek.InvalidWeekAndYearException.class);

        assertThatThrownBy(() -> YearAndWeek.valueOf(20171))
                .isInstanceOf(YearAndWeek.InvalidWeekAndYearException.class);

        assertThatThrownBy(() -> YearAndWeek.valueOf(2017123))
                .isInstanceOf(YearAndWeek.InvalidWeekAndYearException.class);
    }

    @Test
    public void shouldFailIfWeekIsOutOfRange() {
        assertThatThrownBy(() -> YearAndWeek.valueOf(199955))
                .isInstanceOf(DateTimeException.class);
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
}
