package com.inttra.mercury.providers.common.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.inttra.mercury.providers.ebl.testProvider.model.TestProviderRequest;
import com.inttra.mercury.providers.ebl.wavebl.connection.model.WaveBLInttraConnectRequest;
import com.inttra.mercury.providers.ebl.wavebl.registration.model.WaveBLInttraRegisterRequest;
import lombok.Data;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.EXISTING_PROPERTY,
        property = "messageIdentifier",
        visible = true
)
/**
 * The values for name should be in the following format.
 * $ProviderType-$ProviderIdentifier-$RequestType-Request
 */
@JsonSubTypes({
        @JsonSubTypes.Type(value = WaveBLInttraRegisterRequest.class, name = "EBillOfLadingProvider|WaveBL|Register|Request"),
        @JsonSubTypes.Type(value = WaveBLInttraConnectRequest.class, name = "EBillOfLadingProvider|WaveBL|Connect|Request"),
        @JsonSubTypes.Type(value = TestProviderRequest.class, name = "EBillOfLadingProvider|TestProvider|Register|Request")
})
@Data
public abstract class ProviderRequest {

    protected String messageIdentifier;

    @JsonIgnore
    public abstract String getRequestId();

    protected int providerNetworkParticipantId;

    protected int requestorNetworkParticipantId;
}
