package com.inttra.mercury.providers.common.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.inttra.mercury.providers.ebl.testProvider.model.TestProviderResponse;
import com.inttra.mercury.providers.ebl.wavebl.common.model.WaveBLInttraIntegrationResponse;
import com.inttra.mercury.providers.ebl.wavebl.registration.model.WaveBLInttraResponse;
import lombok.Data;

import java.util.Map;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "messageIdentifier",
        defaultImpl = EmptyResponse.class,
        visible = true
)
/**
 * The values for name should be in the following format.
 * $ProviderType-$ProviderIdentifier-$RequestType-Response
 */
@JsonSubTypes({
        @JsonSubTypes.Type(value = WaveBLInttraResponse.class, name = "EBillOfLadingProvider-WaveBL-Register-Response"),
        @JsonSubTypes.Type(value = WaveBLInttraIntegrationResponse.class, name = "EBillOfLadingProvider-WaveBL-Integration-Response"),
        @JsonSubTypes.Type(value = TestProviderResponse.class, name = "TestProvider-Response"),
        @JsonSubTypes.Type(value = EmptyResponse.class)
})
@Data
public abstract class ProviderResponse {

    @JsonIgnore
    public abstract String getMessageIdentifier();

    @JsonIgnore
    public abstract String getResponseId();

    public abstract String getErrorText();

    public abstract Map<String, String> responseDetails();
}
