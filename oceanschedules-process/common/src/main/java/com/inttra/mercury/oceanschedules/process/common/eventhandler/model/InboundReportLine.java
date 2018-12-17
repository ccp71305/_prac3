package com.inttra.mercury.oceanschedules.process.common.eventhandler.model;

import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Arrays;

import static com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil.LOCAL_DATE_TIME_FORMATTER;
import static com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil.UTC_DATE_TIME_FORMATTER;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InboundReportLine {

    private String carrierName;
    private String inboundFile;
    private LocalDateTime interchangeTimestamp;
    private String interchangeId;
    private String conveyanceReferenceNumber;
    private String responseTypeCode;

    public String createReportLine(String errorMessage) {
        return String.join("\t",
                Arrays.asList(carrierName,
                        inboundFile,
                        ObjectMapperUtil.LOCAL_DATE_TIME_FORMATTER.format(ZonedDateTime.now(ZoneId.of("UTC"))),
                        interchangeTimestamp.format(LOCAL_DATE_TIME_FORMATTER),
                        interchangeId,
                        conveyanceReferenceNumber,
                        responseTypeCode,
                        errorMessage
                )
        );
    }
}
