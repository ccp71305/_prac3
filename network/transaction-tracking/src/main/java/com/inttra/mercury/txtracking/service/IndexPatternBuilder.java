package com.inttra.mercury.txtracking.service;

import com.google.inject.Inject;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class IndexPatternBuilder {

    private static final String TX_TRACKING_EVENT_INDEX = "txtrack-event";
    private static final String TX_TRACKING_AGG_INDEX = "txtrack-agg";
    private final Clock clock;

    @Inject
    public IndexPatternBuilder(Clock clock) {
        this.clock = clock;
    }

    public String getEventIndexNamePattern(String workflowDateTime) {
        if (workflowDateTime != null) {
            String[] workflowDateStr = workflowDateTime.split("\\s+");
            LocalDate workflowDate = LocalDate.parse(workflowDateStr[0]);
            LocalDate today = LocalDate.now(clock);
            long numOfDaysBetween = ChronoUnit.DAYS.between(workflowDate, today);
            if (numOfDaysBetween < 7) {
                return getConcatDatePatterns(workflowDate, numOfDaysBetween);
            }
        }
        return TX_TRACKING_EVENT_INDEX + "-*";
    }

    private String getConcatDatePatterns(LocalDate startDate, long numOfDaysBetween) {
        List datePatterns = IntStream.iterate(0, i -> i + 1)
                .limit(numOfDaysBetween + 1)
                .mapToObj(i -> TX_TRACKING_EVENT_INDEX + "-" + startDate.plusDays(i))
                .collect(Collectors.toList());
        return String.join(",", datePatterns);
    }

    public String getEventIndexNamePattern() {
        return TX_TRACKING_EVENT_INDEX + "-*";
    }

    public String getAggIndexNamePattern() {
        return TX_TRACKING_AGG_INDEX + "-*";
    }
}
