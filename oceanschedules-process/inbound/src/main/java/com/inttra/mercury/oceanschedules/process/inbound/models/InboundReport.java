package com.inttra.mercury.oceanschedules.process.inbound.models;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Getter
@Setter
@Builder
@JsonPropertyOrder({"carrier",
        "processDate",
        "interchangeDate",
        "interchangeId",
        "conveyanceReferenceNumber",
        "actionType",
        "voyageErrorCounts",
        "errorMessage"})
public class InboundReport {
    private static final CsvMapper csvMapper = new CsvMapper();
    private static final CsvSchema csvSchema = csvMapper.schemaFor(InboundReport.class);
    private static final ObjectWriter inboundReportWriter = csvMapper.writer(csvSchema);

    private String carrier;
    private String processDate;
    private String interchangeDate;
    private String interchangeId;
    private String conveyanceReferenceNumber;
    private String actionType;
    private String voyageErrorCounts = "0";
    private String errorMessage;

    private static String createReport(String processDate, CanonicalSchedule canonicalSchedule) {
        final InboundReport inboundReport = InboundReport.builder()
                .carrier(canonicalSchedule.getScacCode())
                .processDate(processDate)
                .interchangeDate(canonicalSchedule.getInterchangeTimestamp().format(ObjectMapperUtil.LOCAL_DATE_TIME_FORMATTER))
                .interchangeId(canonicalSchedule.getInterchangeId())
                .conveyanceReferenceNumber(canonicalSchedule.getConveyanceReferenceNumber())
                .actionType(canonicalSchedule.getActionType())
                .voyageErrorCounts("0")
                .build();
        return canonicalSchedule.getErrors()
                .stream()
                .map(error -> {
                    inboundReport.setErrorMessage(error);
                    return inboundReport.toString();
                })
                .collect(Collectors.joining("\n"));
    }

    private static String createReport(String processDate, CanonicalSchedule canonicalSchedule, String... errorMessages) {
        final InboundReport inboundReport = InboundReport.builder()
                .carrier(canonicalSchedule.getScacCode())
                .processDate(processDate)
                .interchangeDate(canonicalSchedule.getInterchangeTimestamp().format(ObjectMapperUtil.LOCAL_DATE_TIME_FORMATTER))
                .interchangeId(canonicalSchedule.getInterchangeId())
                .conveyanceReferenceNumber(canonicalSchedule.getConveyanceReferenceNumber())
                .actionType(canonicalSchedule.getActionType())
                .voyageErrorCounts("0")
                .build();
        return Arrays.asList(errorMessages)
                .stream()
                .map(error -> {
                    inboundReport.setErrorMessage(error);
                    return inboundReport.toString();
                })
                .collect(Collectors.joining("\n"));
    }

    public static void writeReport(String processDate, CanonicalSchedule canonicalSchedule, InformationLogger informationLogger, String... errors) {
        String reportLines;
        if (errors == null) {
            reportLines = createReport(processDate, canonicalSchedule);
        } else {
            reportLines = createReport(processDate, canonicalSchedule, errors);
        }
        try {
            informationLogger.appendToReport(InboundReport.createReport(processDate, canonicalSchedule, reportLines));
        } catch (IOException e) {
            log.error("Could not write to log file", e);
        }
    }

    @Override
    public String toString() {
        try {
            return inboundReportWriter.writeValueAsString(this);
        } catch (JsonProcessingException e) {
            log.error("Error creating CSV report line for {}", this, e);
            return "ERROR CREATING CVS REPORT LINE";
        }
    }
}
