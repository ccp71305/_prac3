package com.inttra.mercury.txtracking.service;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.time.Clock;
import java.time.Instant;

import static java.time.ZoneOffset.UTC;
import static org.assertj.core.api.Assertions.assertThat;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
public class IndexPatternBuilderTest {
    Clock currentDate = Clock.fixed(Instant.parse("2020-01-20T23:15:30.00Z"), UTC);

    @Test
    public void shouldReturnMultipleIndexList() {
        String datePattern = new IndexPatternBuilder(currentDate).getEventIndexNamePattern("2020-01-15 23:15:30");
        assertThat(datePattern).isEqualTo("txtrack-event-2020-01-15,txtrack-event-2020-01-16,txtrack-event-2020-01-17,txtrack-event-2020-01-18,txtrack-event-2020-01-19,txtrack-event-2020-01-20");
    }

    @Test
    public void shouldReturnOneIndex() {
        String datePattern = new IndexPatternBuilder(currentDate).getEventIndexNamePattern("2020-01-20 00:15:30");
        assertThat(datePattern).isEqualTo("txtrack-event-2020-01-20");
    }

    @Test
    public void shouldReturnDefaultPatternGreaterThan7Days() {
        String datePattern = new IndexPatternBuilder(currentDate).getEventIndexNamePattern("2020-01-01 00:15:30");
        assertThat(datePattern).isEqualTo("txtrack-event-*");
    }
}

