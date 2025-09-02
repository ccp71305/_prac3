package com.inttra.mercury.externalservice.eori.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EORIDetails {

    @JsonProperty("eori")
    private String eoriNumber;
    @JsonProperty("valid")
    private boolean valid;
    @JsonProperty("message")
    private String errorMessage;
    @JsonIgnore
    private LocalDateTime expirationDate;
    @JsonIgnore
    private LocalDateTime lastModifiedDate;
    @JsonProperty("sourceAvailable")
    private boolean sourceAvailable;

}
