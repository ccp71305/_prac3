package com.inttra.mercury.providers.ebl.wavebl.connection.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.providers.common.model.ProviderRequest;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Positive;

@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@AllArgsConstructor
@NoArgsConstructor
public class WaveBLConnectRequest extends ProviderRequest {

    @Positive
    private int requestorCompanyId;

    @JsonIgnore
    private String requestId;

    @Override
    @JsonIgnore
    public String getRequestId() {
        return this.requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }
}
