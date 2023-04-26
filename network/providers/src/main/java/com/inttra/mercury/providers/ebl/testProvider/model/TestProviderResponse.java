package com.inttra.mercury.providers.ebl.testProvider.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.providers.common.model.ProviderResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@Builder
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class TestProviderResponse implements ProviderResponse {

    private String status;

    private String responseReferenceId;

    @Override
    public String getResponseId() {
        return responseReferenceId;
    }

    @Override
    public String getErrorText() {
        return null;
    }
}
