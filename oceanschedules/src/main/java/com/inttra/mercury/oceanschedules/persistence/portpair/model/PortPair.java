package com.inttra.mercury.oceanschedules.persistence.portpair.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PortPair {
    private int id;
    private String scac;
    private String loadPortUnCode;
    private String destinationPortUnCode;
    private boolean supportedByCarrier;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdDate;
    private String createdBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastModifiedDate;
    private String lastModifiedBy;
    private String requestPayload;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate processDate;
    private String processStatus;
    private String errorMessage;

}
