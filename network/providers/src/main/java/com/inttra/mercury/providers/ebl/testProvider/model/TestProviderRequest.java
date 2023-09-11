package com.inttra.mercury.providers.ebl.testProvider.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.providers.common.model.ProviderRequest;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class TestProviderRequest extends ProviderRequest {

    private String firstName;

    private String lastName;

    private String country;

    @Override
    public int getProviderNetworkParticipantId() {
        return this.providerNetworkParticipantId;
    }

    public String getMessageIdentifier() {
        return this.messageIdentifier;
    }

    @Override
    public String getRequestId() {
        return null;
    }
}
