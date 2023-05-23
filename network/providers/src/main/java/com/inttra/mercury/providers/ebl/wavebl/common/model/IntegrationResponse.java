package com.inttra.mercury.providers.ebl.wavebl.common.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.common.base.Strings;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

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

    @JsonIgnore
    public String getErrorMessage() {
        return Strings.nullToEmpty(this.errorMessage);
    }
}
