package com.inttra.mercury.providers.ebl.wavebl.common.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
public class IntegrationResponse {

    @NotNull
    private IntegratedBusinessUnitDto registration;

    @NotNull
    private Integer errorCode;

    private String errorMessage;


    @JsonIgnore
    public boolean isSuccess() {
        return errorCode == 0;
    }
}
