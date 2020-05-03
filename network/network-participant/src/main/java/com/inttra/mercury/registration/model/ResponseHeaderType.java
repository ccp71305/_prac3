
package com.inttra.mercury.registration.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import org.joda.time.DateTime;

import java.math.BigInteger;
import java.util.List;

@Data
@Builder
public class ResponseHeaderType {

    @JsonProperty(value = "SenderId", required = true)
    private String senderId;

    @JsonProperty(value = "ReceiverId", required = true)
    private String receiverId;

    @JsonProperty(value = "CorrelationId", required = true)
    private String correlationId;

    @JsonProperty(value = "ResponseDateTimeStamp", required = true)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private DateTime responseDateTimeStamp;

    @JsonProperty(value = "ResponseMessageVersion", required = true)
    private String responseMessageVersion;

    @JsonProperty(value = "ResponseStatus", required = true)
    private ResponseStatusValue responseStatus;

    @JsonProperty(value = "ResponseId", required = true)
    private String responseId;

    @JsonProperty(value = "RequestXlogID")
    private BigInteger requestXlogID;

    @JsonProperty(value = "ProcessingExceptions")
    private ResponseHeaderType.ProcessingExceptions processingExceptions;


    @Data
    public static class ProcessingExceptions {

        @JsonProperty(value = "ResponsibleParty")
        private ResponsiblePartyValue responsibleParty;

        @JsonProperty(value = "Exception", required = true)
        private List<ExceptionType> exception;

    }

}
