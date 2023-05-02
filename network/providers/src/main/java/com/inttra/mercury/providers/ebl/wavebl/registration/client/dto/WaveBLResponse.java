package com.inttra.mercury.providers.ebl.wavebl.registration.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.providers.common.model.ProviderResponse;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WaveBLResponse implements ProviderResponse {
    private WaveBLRegistrationFormRequestDto result;
    private int errorCode;
    private String errorMessage;
    private String exception;

    @Override
    public String getResponseId() {
        return null;
    }

    @Override
    public String getErrorText() {
        return this.getErrorMessage();
    }
}
