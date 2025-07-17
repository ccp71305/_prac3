package com.inttra.mercury.oceanschedules.client.external.neptune.model.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.oceanschedules.client.external.swire.model.request.SwireRequestValues;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class NeptuneRequest {
    @JsonProperty("values")
    private NeptuneRequestValues values;
}
