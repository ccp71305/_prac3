package com.inttra.mercury.providers.ebl.testProvider.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.providers.common.model.ProviderResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@AllArgsConstructor
@NoArgsConstructor
public class TestProviderResponse extends ProviderResponse {

    private String status;

    private String responseReferenceId;

    @Override
    public String getMessageIdentifier() {
        return "TestProvider-Response";
    }

    @Override
    public String getResponseId() {
        return responseReferenceId;
    }

    @Override
    public String getErrorText() {
        return null;
    }

    @Override
    public Map<String, String> responseDetails() {
        return new HashMap<>();
    }
}
