package com.inttra.mercury.providers.common.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.inttra.mercury.providers.ebl.testProvider.model.TestProviderResponse;
import com.inttra.mercury.providers.ebl.wavebl.registration.model.WaveBLInttraResponse;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type",
        defaultImpl = WaveBLInttraResponse.class
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = WaveBLInttraResponse.class, name = "waveblresponse"),
        @JsonSubTypes.Type(value = TestProviderResponse.class, name = "testresponse")
})
public interface ProviderResponse {

    @JsonIgnore
    String getResponseId();

    String getErrorText();
}
