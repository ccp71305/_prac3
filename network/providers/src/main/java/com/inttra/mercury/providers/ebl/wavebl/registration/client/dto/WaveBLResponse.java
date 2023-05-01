package com.inttra.mercury.providers.ebl.wavebl.registration.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WaveBLResponse {
    private WaveBLRegistrationFormRequestDto result;
    private int errorCode;
    private String errorMessage;
    private String exception;
}
