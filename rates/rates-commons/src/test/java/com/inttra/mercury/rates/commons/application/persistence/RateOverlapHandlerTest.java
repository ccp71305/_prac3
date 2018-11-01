package com.inttra.mercury.rates.commons.application.persistence;


import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import org.junit.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.List;
import java.util.Locale;

import static java.util.Arrays.asList;
import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;

public class RateOverlapHandlerTest {
    private static final DateTimeFormatter DATE_FORMATTER = new DateTimeFormatterBuilder()
            .parseCaseInsensitive()
            .appendPattern("dd-MMM-yyyy")
            .toFormatter(Locale.ENGLISH);

    private final RateOverlapHandler rateOverlapHandler = new RateOverlapHandler();

    @Test
    public void shouldIgnoreNonOverlappingRates() {
        //given
        CanonicalRate incoming = createRate("01-Sep-2018", "30-Sep-2018");
        CanonicalRate overlapping1 = createRate("01-Aug-2018", "31-Aug-2018");
        CanonicalRate overlapping2 = createRate("01-Oct-2018", "30-Oct-2018");

        //when
        List<CanonicalRate> updateList = rateOverlapHandler.handleOverlapping(incoming, asList(overlapping1, overlapping2));

        //then
        assertThat(updateList).isEmpty();
    }

    @Test
    public void shouldHandleLastDayOverlapAndFullyOverlappingOverlap() {
        //given
        CanonicalRate incoming = createRate("30-Oct-2018", "15-Nov-2018");
        CanonicalRate overlapping1 = createRate("01-Oct-2018", "30-Oct-2018");
        CanonicalRate overlapping2 = createRate("31-Oct-2018", "15-Nov-2018");

        //when
        List<CanonicalRate> updateList = rateOverlapHandler.handleOverlapping(incoming, asList(overlapping1, overlapping2));

        //then
        CanonicalRate shortened = overlapping1.toBuilder()
                .effectiveUntil(date("29-Oct-2018"))
                .build();
        CanonicalRate terminated = overlapping2.toBuilder()
                .effectiveUntil(date("29-Oct-2018"))
                .build();
        assertThat(updateList).contains(
                shortened,
                incoming,
                terminated
        );
    }

    @Test
    public void shouldHandleLastDayOverlap() {
        //given
        CanonicalRate incoming = createRate("15-Aug-2018", "31-Aug-2018");
        CanonicalRate overlapping = createRate("01-Aug-2018", "15-Aug-2018");

        //when
        List<CanonicalRate> updateList = rateOverlapHandler.handleOverlapping(incoming, singletonList(overlapping));

        //then
        assertThat(updateList).containsExactlyInAnyOrder(
                incoming,
                overlapping.toBuilder()
                        .effectiveUntil(date("14-Aug-2018"))
                        .build()
        );
    }

    @Test
    public void shouldHandleExactOverlap() {
        //given
        CanonicalRate incoming = createRate("01-Sep-2018", "30-Sep-2018");
        incoming.setComments("Hello!");
        CanonicalRate overlapping1 = createRate("01-Sep-2018", "30-Sep-2018");

        //when
        List<CanonicalRate> updateList = rateOverlapHandler.handleOverlapping(incoming, singletonList(overlapping1));

        //then
        assertThat(updateList).hasSize(1);
        assertThat(updateList.get(0).getComments()).isEqualTo(incoming.getComments());
        assertThat(updateList.get(0)).isNotSameAs(incoming);
    }

    @Test
    public void shouldHandleEndingOverlap() {
        //given
        CanonicalRate existing = createRate("01-Sep-2018", "30-Sep-2018");
        CanonicalRate incoming = createRate("15-Sep-2018", "15-Oct-2018");

        //when
        List<CanonicalRate> updateList = rateOverlapHandler.handleOverlapping(incoming, singletonList(existing));

        //then
        assertThat(updateList).hasSize(2);
        CanonicalRate shortened = updateList.get(0);
        CanonicalRate saved = updateList.get(1);
        assertThat(shortened.getEffectiveFrom()).isEqualTo(date("01-Sep-2018"));
        assertThat(shortened.getEffectiveUntil()).isEqualTo(date("14-Sep-2018"));
        assertThat(saved.getEffectiveFrom()).isEqualTo(date("15-Sep-2018"));
        assertThat(saved.getEffectiveUntil()).isEqualTo(date("15-Oct-2018"));
        assertThat(existing).isNotSameAs(shortened);
    }

    @Test
    public void shouldHandleBeginningOverlap() {
        //given
        CanonicalRate existing = createRate("01-Sep-2018", "30-Sep-2018");
        CanonicalRate incoming = createRate("15-Aug-2018", "15-Sep-2018");

        //when
        List<CanonicalRate> updateList = rateOverlapHandler.handleOverlapping(incoming, singletonList(existing));

        //then
        assertThat(updateList).hasSize(2);
        CanonicalRate terminated = updateList.get(0);
        CanonicalRate saved = updateList.get(1);
        assertThat(terminated.getEffectiveFrom()).isEqualTo(date("01-Sep-2018"));
        assertThat(terminated.getEffectiveUntil()).isEqualTo(date("14-Aug-2018"));
        assertThat(saved.getEffectiveFrom()).isEqualTo(date("15-Aug-2018"));
        assertThat(saved.getEffectiveUntil()).isEqualTo(date("15-Sep-2018"));
        assertThat(existing).isNotSameAs(terminated);
    }

    @Test
    public void shouldHandleTerminatingOverlap() {
        //given
        CanonicalRate existing = createRate("01-Sep-2018", "30-Sep-2018");
        CanonicalRate terminating = createRate("14-Sep-2018", "13-Sep-2018");

        //when
        List<CanonicalRate> updateList = rateOverlapHandler.handleOverlapping(terminating, singletonList(existing));

        //then
        assertThat(updateList).hasSize(1);
        CanonicalRate terminated = updateList.get(0);
        assertThat(terminated.getEffectiveFrom()).isEqualTo(date("01-Sep-2018"));
        assertThat(terminated.getEffectiveUntil()).isEqualTo(date("31-Aug-2018"));
        assertThat(existing).isNotSameAs(terminated);
    }

    @Test
    public void shouldHandleTotalOverlap() {
        //given
        CanonicalRate existing = createRate("01-Sep-2018", "30-Sep-2018");
        CanonicalRate incoming = createRate("15-Aug-2018", "15-Oct-2018");

        //when
        List<CanonicalRate> updateList = rateOverlapHandler.handleOverlapping(incoming, singletonList(existing));

        //then
        assertThat(updateList).hasSize(2);
        CanonicalRate terminated = updateList.get(0);
        CanonicalRate saved = updateList.get(1);
        assertThat(terminated.getEffectiveFrom()).isEqualTo(date("01-Sep-2018"));
        assertThat(terminated.getEffectiveUntil()).isEqualTo(date("14-Aug-2018"));
        assertThat(saved.getEffectiveFrom()).isEqualTo(date("15-Aug-2018"));
        assertThat(saved.getEffectiveUntil()).isEqualTo(date("15-Oct-2018"));
        assertThat(existing).isNotSameAs(terminated);
    }

    @Test
    public void shouldHandleSmallerOverlap() {
        //given
        CanonicalRate existing = createRate("01-Sep-2018", "30-Sep-2018");
        CanonicalRate incoming = createRate("15-Sep-2018", "20-Sep-2018");

        //when
        List<CanonicalRate> updateList = rateOverlapHandler.handleOverlapping(incoming, singletonList(existing));

        //then
        assertThat(updateList).hasSize(2);
        CanonicalRate shortened = updateList.get(0);
        CanonicalRate saved = updateList.get(1);
        assertThat(shortened.getEffectiveFrom()).isEqualTo(date("01-Sep-2018"));
        assertThat(shortened.getEffectiveUntil()).isEqualTo(date("14-Sep-2018"));
        assertThat(saved.getEffectiveFrom()).isEqualTo(date("15-Sep-2018"));
        assertThat(saved.getEffectiveUntil()).isEqualTo(date("20-Sep-2018"));
        assertThat(existing).isNotSameAs(shortened);
    }

    @Test
    public void shouldHandleMultipleOverlapsInBetween() {
        //given
        CanonicalRate existing1 = createRate("01-Sep-2018", "30-Sep-2018");
        CanonicalRate existing2 = createRate("01-Oct-2018", "30-Oct-2018");
        CanonicalRate incoming = createRate("15-Sep-2018", "15-Oct-2018");

        //when
        List<CanonicalRate> updateList = rateOverlapHandler.handleOverlapping(incoming, asList(existing1, existing2));

        //then
        assertThat(updateList).hasSize(3);
        CanonicalRate shortened = updateList.get(0);
        CanonicalRate saved = updateList.get(1);
        CanonicalRate terminated = updateList.get(2);
        assertThat(shortened.getEffectiveFrom()).isEqualTo(date("01-Sep-2018"));
        assertThat(shortened.getEffectiveUntil()).isEqualTo(date("14-Sep-2018"));
        assertThat(terminated.getEffectiveFrom()).isEqualTo(date("01-Oct-2018"));
        assertThat(terminated.getEffectiveUntil()).isEqualTo(date("14-Sep-2018"));
        assertThat(saved.getEffectiveFrom()).isEqualTo(date("15-Sep-2018"));
        assertThat(saved.getEffectiveUntil()).isEqualTo(date("15-Oct-2018"));
    }

    @Test
    public void shouldHandleMultipleOverlapsInCoveringAll() {
        //given
        CanonicalRate existing1 = createRate("01-Sep-2018", "30-Sep-2018");
        CanonicalRate existing2 = createRate("01-Oct-2018", "30-Oct-2018");
        CanonicalRate incoming = createRate("01-Jan-2018", "31-Dec-2018");

        //when
        List<CanonicalRate> updateList = rateOverlapHandler.handleOverlapping(incoming, asList(existing1, existing2));

        //then
        assertThat(updateList).hasSize(3);
        CanonicalRate terminated1 = updateList.get(0);
        CanonicalRate saved = updateList.get(1);
        CanonicalRate terminated2 = updateList.get(2);
        assertThat(terminated1.getEffectiveFrom()).isEqualTo(date("01-Sep-2018"));
        assertThat(terminated1.getEffectiveUntil()).isEqualTo(date("31-Dec-2017"));
        assertThat(terminated2.getEffectiveFrom()).isEqualTo(date("01-Oct-2018"));
        assertThat(terminated2.getEffectiveUntil()).isEqualTo(date("31-Dec-2017"));
        assertThat(saved.getEffectiveFrom()).isEqualTo(date("01-Jan-2018"));
        assertThat(saved.getEffectiveUntil()).isEqualTo(date("31-Dec-2018"));
    }

    private CanonicalRate createRate(String start, String until) {
        return CanonicalRate.builder()
                .effectiveFrom(date(start))
                .effectiveUntil(date(until))
                .build();
    }

    private LocalDate date(String stringDate) {
        return LocalDate.from(DATE_FORMATTER.parse(stringDate));
    }
}