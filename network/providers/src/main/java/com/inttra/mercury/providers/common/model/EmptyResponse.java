package com.inttra.mercury.providers.common.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@AllArgsConstructor
@Builder
public class EmptyResponse extends ProviderResponse{

    @Override
    public String getMessageIdentifier() {
        return null;
    }

    @Override
    public String getResponseId() {
        return null;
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
