package com.inttra.mercury.providers.ebl.wavebl.registration.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.providers.common.model.ProviderResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class WaveBLInttraResponse implements ProviderResponse {
    @Override
    public String getResponseId() {
        // Todo: TO be implemented
        return null;
    }

    @Override
    public String getErrorText() {
        // Todo: To be implemented
        return null;
    }
}
