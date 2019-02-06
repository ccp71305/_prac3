package com.inttra.mercury.rates.commons.application;

import com.inttra.mercury.rates.commons.domain.model.EffectiveDateRange;
import org.junit.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class EffectiveDateRangeOverlapTest {

    private EffectiveDateRangeOverlap overLap = new EffectiveDateRangeOverlap();

    @Test
    public void shouldBeEmptyForEmptyValues() {
        //given //when
        Optional<EffectiveDateRange> rangeEmpty = overLap.getOverlapRange();
        //then
        assertThat(rangeEmpty).isEmpty();
    }

    @Test
    public void shouldBeEmptyForNullArray() {
        //given //when
        Optional<EffectiveDateRange> rangeNull = overLap.getOverlapRange((EffectiveDateRange[]) null);
        //then
        assertThat(rangeNull).isEmpty();
    }

    @Test
    public void shouldBeEmptyWhenAllValuesAreNull() {
        //given //when
        Optional<EffectiveDateRange> rangeNull = overLap.getOverlapRange(null, null, null, null);
        //then
        assertThat(rangeNull).isEmpty();
    }

    @Test
    public void shouldBeEmptyWhenAnyValueIsNull() {
        //given //when
        Optional<EffectiveDateRange> rangeNull = overLap.getOverlapRange(null,
                fromString("2019-01-01", "2019-01-31"));
        //then
        assertThat(rangeNull).isEmpty();
    }

    @Test
    public void shouldBeEmptyWhenAnyDateIsNull() {
        //given //when
        Optional<EffectiveDateRange> rangeNull = overLap.getOverlapRange(new DateRange(null, null));
        //then
        assertThat(rangeNull).isEmpty();
    }

    @Test
    public void shouldReturnSelfForOne() {
        //given //when
        Optional<EffectiveDateRange> range = overLap.getOverlapRange(fromString("2019-01-01", "2019-01-31"));

        //then
        assertThat(range).isNotEmpty();
        assertThat(range.get().getEffectiveFrom()).isEqualTo("2019-01-01");
        assertThat(range.get().getEffectiveUntil()).isEqualTo("2019-01-31");
    }

    @Test
    public void shouldReturnSmallestRangeForIntersection() {
        //given //when
        Optional<EffectiveDateRange> range = overLap.getOverlapRange(
                fromString("2019-01-01", "2019-01-31"),
                fromString("2019-01-10", "2019-01-20"),
                fromString("2019-01-05", "2019-01-25"));

        //then
        assertThat(range).isNotEmpty();
        assertThat(range.get().getEffectiveFrom()).isEqualTo("2019-01-10");
        assertThat(range.get().getEffectiveUntil()).isEqualTo("2019-01-20");
    }

    @Test
    public void shouldReturnCombinedRange() {
        //given //when
        Optional<EffectiveDateRange> range = overLap.getOverlapRange(
                fromString("2019-01-10", "2019-01-31"),
                fromString("2019-01-05", "2019-01-25"),
                fromString("2019-01-01", "2019-01-20"));

        //then
        assertThat(range).isNotEmpty();
        assertThat(range.get().getEffectiveFrom()).isEqualTo("2019-01-10");
        assertThat(range.get().getEffectiveUntil()).isEqualTo("2019-01-20");
    }

    @Test
    public void shouldReturnOneDayOverlap() {
        //given //when
        Optional<EffectiveDateRange> range = overLap.getOverlapRange(
                fromString("2019-01-01", "2019-01-31"),
                fromString("2019-01-15", "2019-01-31"),
                fromString("2019-01-01", "2019-01-15"));

        //then
        assertThat(range).isNotEmpty();
        assertThat(range.get().getEffectiveFrom()).isEqualTo("2019-01-15");
        assertThat(range.get().getEffectiveUntil()).isEqualTo("2019-01-15");
    }

    @Test
    public void shouldReturnEmptyForNoIntersection() {
        //given //when
        Optional<EffectiveDateRange> range = overLap.getOverlapRange(
                fromString("2019-01-05", "2019-01-15"),
                fromString("2019-01-20", "2019-01-31"),
                fromString("2019-01-01", "2019-01-31"));

        //then
        assertThat(range).isEmpty();
    }

    @Test
    public void shouldReturnEmptyForTerminated() {
        //given //when
        Optional<EffectiveDateRange> range = overLap.getOverlapRange(
                fromString("2019-01-06", "2019-01-05"),
                fromString("2019-01-01", "2019-01-31"),
                fromString("2019-01-01", "2019-01-15"));

        //then
        assertThat(range).isEmpty();
    }

    private EffectiveDateRange fromString(String from, String until) {
        return new DateRange(LocalDate.parse(from), LocalDate.parse(until));
    }
}
