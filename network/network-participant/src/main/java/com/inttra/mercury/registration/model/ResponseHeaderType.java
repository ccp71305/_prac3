
package com.inttra.mercury.registration.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import javax.xml.datatype.XMLGregorianCalendar;
import java.math.BigInteger;
import java.util.List;

@Data
public class ResponseHeaderType {

    @JsonProperty(value = "SenderId", required = true)
    private String senderId;
    @JsonProperty(value = "ReceiverId", required = true)
    private String receiverId;
    @JsonProperty(value = "CorrelationId", required = true)
    private String correlationId;
    @JsonProperty(value = "ResponseDateTimeStamp", required = true)
    private XMLGregorianCalendar responseDateTimeStamp;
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
