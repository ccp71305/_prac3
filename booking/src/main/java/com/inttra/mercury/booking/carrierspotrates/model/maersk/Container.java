package com.inttra.mercury.booking.carrierspotrates.model.maersk;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Container {

    @JsonProperty
    private String size;

    @JsonProperty
    private String height;

    @JsonProperty
    private ContainerType type;

    @JsonProperty
    private String iso;

    @JsonProperty
    private String name;

    @JsonProperty
    private String label;

    @JsonProperty
    private boolean isOperational;

    @JsonProperty
    private String groupCode;
}
