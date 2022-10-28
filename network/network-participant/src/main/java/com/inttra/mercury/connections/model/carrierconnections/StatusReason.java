package com.inttra.mercury.connections.model.carrierconnections;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class StatusReason {

    @NotNull
    private ConnectionRequestStatusType mappingStatus;
    @Positive
    private int mappingStatusId;
    @Positive
    private int reasonId;
    @NotBlank
    private String reasonDescription;
}
