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
    private boolean valid;
    private String message;
    @JsonIgnore
    private LocalDateTime expirationDate;
    @JsonIgnore
    private LocalDateTime createdDate;
    @Builder.Default
    private boolean sourceAvailable =  true;

}
