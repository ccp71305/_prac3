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
    private static final ObjectWriter csvReportWriter = csvMapper.writer(csvSchema);

    private String carrier;
    private String processDate;
    private String interchangeDate;
    private String interchangeId;
    private String conveyanceReferenceNumber;
    private String actionType;
    private String voyageErrorCounts = "0";
    private String errorMessage;

    private static String createReport(String processDate, CanonicalSchedule canonicalSchedule, List<String> errorMessages) {
        String interchangeDate;
        if (canonicalSchedule.getInterchangeTimestamp() != null) {
            interchangeDate = canonicalSchedule.getInterchangeTimestamp().format(ObjectMapperUtil.LOCAL_DATE_TIME_FORMATTER);
        } else {
            interchangeDate = "";
        }
        final InboundReport inboundReport = InboundReport.builder()
                .carrier(canonicalSchedule.getScacCode())
                .processDate(processDate)
                .interchangeDate(interchangeDate)
                .interchangeId(canonicalSchedule.getInterchangeId())
                .conveyanceReferenceNumber(canonicalSchedule.getConveyanceReferenceNumber())
                .actionType(canonicalSchedule.getActionType())
                .voyageErrorCounts("0")
                .build();
        return errorMessages
                .stream()
                .map(error -> {
                    inboundReport.setErrorMessage(error);
                    return inboundReport.toString();
                })
                .collect(Collectors.joining(""));
    }

    public static void writeReport(String processDate, CanonicalSchedule canonicalSchedule, InformationLogger informationLogger, String errors) {
        if (errors != null ) {
            writeReport(processDate, canonicalSchedule, informationLogger, Arrays.asList(errors));
        }
    }

    public static void writeReport(String processDate, CanonicalSchedule canonicalSchedule, InformationLogger informationLogger, List<String> errors) {
        try {
            informationLogger.appendToReport(createReport(processDate, canonicalSchedule, errors));
        } catch (IOException e) {
            log.error("Could not write to log file", ObjectMapperUtil.removeLineBreaks(e));
        }
    }

    @Override
    public String toString() {
        try {
            return csvReportWriter.writeValueAsString(this);
        } catch (JsonProcessingException e) {
            log.error("Error creating CSV report line for {}", this, ObjectMapperUtil.removeLineBreaks(e));
            return "ERROR CREATING CSV REPORT LINE";
        }
    }
}
