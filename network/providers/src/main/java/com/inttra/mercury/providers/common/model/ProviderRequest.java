package com.inttra.mercury.providers.common.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.inttra.mercury.providers.ebl.testProvider.model.TestProviderRequest;
import com.inttra.mercury.providers.ebl.wavebl.registration.model.WaveBLInttraRequest;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type",
        defaultImpl = WaveBLInttraRequest.class
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = WaveBLInttraRequest.class, name = "waveblrequest"),
        @JsonSubTypes.Type(value = TestProviderRequest.class, name = "testrequest")
})
public interface ProviderRequest {

    @JsonIgnore
    String getRequestId();
}
