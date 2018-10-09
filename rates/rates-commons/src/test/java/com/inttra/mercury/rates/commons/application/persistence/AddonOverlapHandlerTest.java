package com.inttra.mercury.rates.commons.application.persistence;


import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;
import org.junit.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;

public class AddonOverlapHandlerTest {
    private static final DateTimeFormatter DATE_FORMATTER = new DateTimeFormatterBuilder()
            .parseCaseInsensitive()
            .appendPattern("dd-MMM-yyyy")
            .toFormatter(Locale.ENGLISH);

    private final AddonOverlapHandler addonOverlapHandler = new AddonOverlapHandler();

    @Test
    public void shouldIgnoreNonOverlappingAddons() {
        //given
        CanonicalAddon incoming = createAddon("01-Sep-2018", "30-Sep-2018");
        CanonicalAddon overlapping1 = createAddon("01-Aug-2018", "31-Aug-2018");
        CanonicalAddon overlapping2 = createAddon("01-Oct-2018", "30-Oct-2018");

        //when
        List<CanonicalAddon> updateList = addonOverlapHandler.handleOverlapping(incoming, asList(overlapping1, overlapping2));

        //then
        assertThat(updateList).isEmpty();
    }

    @Test
    public void shouldHandleExactOverlap() {
        //given
        CanonicalAddon incoming = createAddon("01-Sep-2018", "30-Sep-2018");
        incoming.setComments("Hello!");
        CanonicalAddon overlapping1 = createAddon("01-Sep-2018", "30-Sep-2018");

        //when
        List<CanonicalAddon> updateList = addonOverlapHandler.handleOverlapping(incoming, Collections.singletonList(overlapping1));

        //then
        assertThat(updateList).hasSize(1);
        assertThat(updateList.get(0).getComments()).isEqualTo(incoming.getComments());
        assertThat(updateList.get(0)).isNotSameAs(incoming);
    }

    @Test
    public void shouldHandleEndingOverlap() {
        //given
        CanonicalAddon existing = createAddon("01-Sep-2018", "30-Sep-2018");
        CanonicalAddon incoming = createAddon("15-Sep-2018", "15-Oct-2018");

        //when
        List<CanonicalAddon> updateList = addonOverlapHandler.handleOverlapping(incoming, Collections.singletonList(existing));

        //then
        assertThat(updateList).hasSize(2);
        CanonicalAddon shortened = updateList.get(0);
        CanonicalAddon saved = updateList.get(1);
        assertThat(shortened.getEffectiveFrom()).isEqualTo(date("01-Sep-2018"));
        assertThat(shortened.getEffectiveUntil()).isEqualTo(date("14-Sep-2018"));
        assertThat(saved.getEffectiveFrom()).isEqualTo(date("15-Sep-2018"));
        assertThat(saved.getEffectiveUntil()).isEqualTo(date("15-Oct-2018"));
        assertThat(existing).isNotSameAs(shortened);
    }

    @Test
    public void shouldHandleBeginningOverlap() {
        //given
        CanonicalAddon existing = createAddon("01-Sep-2018", "30-Sep-2018");
        CanonicalAddon incoming = createAddon("15-Aug-2018", "15-Sep-2018");

        //when
        List<CanonicalAddon> updateList = addonOverlapHandler.handleOverlapping(incoming, Collections.singletonList(existing));

        //then
        assertThat(updateList).hasSize(2);
        CanonicalAddon terminated = updateList.get(0);
        CanonicalAddon saved = updateList.get(1);
        assertThat(terminated.getEffectiveFrom()).isEqualTo(date("01-Sep-2018"));
        assertThat(terminated.getEffectiveUntil()).isEqualTo(date("14-Aug-2018"));
        assertThat(saved.getEffectiveFrom()).isEqualTo(date("15-Aug-2018"));
        assertThat(saved.getEffectiveUntil()).isEqualTo(date("15-Sep-2018"));
        assertThat(existing).isNotSameAs(terminated);
    }

    @Test
    public void shouldHandleTerminatingOverlap() {
        //given
        CanonicalAddon existing = createAddon("01-Sep-2018", "30-Sep-2018");
        CanonicalAddon terminating = createAddon("14-Sep-2018", "13-Sep-2018");

        //when
        List<CanonicalAddon> updateList = addonOverlapHandler.handleOverlapping(terminating, Collections.singletonList(existing));

        //then
        assertThat(updateList).hasSize(1);
        CanonicalAddon terminated = updateList.get(0);
        assertThat(terminated.getEffectiveFrom()).isEqualTo(date("01-Sep-2018"));
        assertThat(terminated.getEffectiveUntil()).isEqualTo(date("31-Aug-2018"));
        assertThat(existing).isNotSameAs(terminated);
    }

    @Test
    public void shouldHandleTotalOverlap() {
        //given
        CanonicalAddon existing = createAddon("01-Sep-2018", "30-Sep-2018");
        CanonicalAddon incoming = createAddon("15-Aug-2018", "15-Oct-2018");

        //when
        List<CanonicalAddon> updateList = addonOverlapHandler.handleOverlapping(incoming, Collections.singletonList(existing));

        //then
        assertThat(updateList).hasSize(2);
        CanonicalAddon terminated = updateList.get(0);
        CanonicalAddon saved = updateList.get(1);
        assertThat(terminated.getEffectiveFrom()).isEqualTo(date("01-Sep-2018"));
        assertThat(terminated.getEffectiveUntil()).isEqualTo(date("14-Aug-2018"));
        assertThat(saved.getEffectiveFrom()).isEqualTo(date("15-Aug-2018"));
        assertThat(saved.getEffectiveUntil()).isEqualTo(date("15-Oct-2018"));
        assertThat(existing).isNotSameAs(terminated);
    }

    @Test
    public void shouldHandleSmallerOverlap() {
        //given
        CanonicalAddon existing = createAddon("01-Sep-2018", "30-Sep-2018");
        CanonicalAddon incoming = createAddon("15-Sep-2018", "20-Sep-2018");

        //when
        List<CanonicalAddon> updateList = addonOverlapHandler.handleOverlapping(incoming, Collections.singletonList(existing));

        //then
        assertThat(updateList).hasSize(2);
        CanonicalAddon shortened = updateList.get(0);
        CanonicalAddon saved = updateList.get(1);
        assertThat(shortened.getEffectiveFrom()).isEqualTo(date("01-Sep-2018"));
        assertThat(shortened.getEffectiveUntil()).isEqualTo(date("14-Sep-2018"));
        assertThat(saved.getEffectiveFrom()).isEqualTo(date("15-Sep-2018"));
        assertThat(saved.getEffectiveUntil()).isEqualTo(date("20-Sep-2018"));
        assertThat(existing).isNotSameAs(shortened);
    }

    @Test
    public void shouldHandleMultipleOverlapsInBetween() {
        //given
        CanonicalAddon existing1 = createAddon("01-Sep-2018", "30-Sep-2018");
        CanonicalAddon existing2 = createAddon("01-Oct-2018", "30-Oct-2018");
        CanonicalAddon incoming = createAddon("15-Sep-2018", "15-Oct-2018");

        //when
        List<CanonicalAddon> updateList = addonOverlapHandler.handleOverlapping(incoming, asList(existing1, existing2));

        //then
        assertThat(updateList).hasSize(3);
        CanonicalAddon shortened = updateList.get(0);
        CanonicalAddon saved = updateList.get(1);
        CanonicalAddon terminated = updateList.get(2);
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
        CanonicalAddon existing1 = createAddon("01-Sep-2018", "30-Sep-2018");
        CanonicalAddon existing2 = createAddon("01-Oct-2018", "30-Oct-2018");
        CanonicalAddon incoming = createAddon("01-Jan-2018", "31-Dec-2018");

        //when
        List<CanonicalAddon> updateList = addonOverlapHandler.handleOverlapping(incoming, asList(existing1, existing2));

        //then
        assertThat(updateList).hasSize(3);
        CanonicalAddon terminated1 = updateList.get(0);
        CanonicalAddon saved = updateList.get(1);
        CanonicalAddon terminated2 = updateList.get(2);
        assertThat(terminated1.getEffectiveFrom()).isEqualTo(date("01-Sep-2018"));
        assertThat(terminated1.getEffectiveUntil()).isEqualTo(date("31-Dec-2017"));
        assertThat(terminated2.getEffectiveFrom()).isEqualTo(date("01-Oct-2018"));
        assertThat(terminated2.getEffectiveUntil()).isEqualTo(date("31-Dec-2017"));
        assertThat(saved.getEffectiveFrom()).isEqualTo(date("01-Jan-2018"));
        assertThat(saved.getEffectiveUntil()).isEqualTo(date("31-Dec-2018"));
    }

    private CanonicalAddon createAddon(String start, String until) {
        return CanonicalAddon.builder()
                .effectiveFrom(date(start))
                .effectiveUntil(date(until))
                .build();
    }

    private LocalDate date(String stringDate) {
        return LocalDate.from(DATE_FORMATTER.parse(stringDate));
    }
}