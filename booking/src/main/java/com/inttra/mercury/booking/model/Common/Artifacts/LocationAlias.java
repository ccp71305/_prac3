package com.inttra.mercury.booking.model.Common.Artifacts;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@lombok.Data
@lombok.NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class LocationAlias {

    private Integer ownerId;

    private Integer refId;

    private String alias;

    private boolean prime;

    private boolean active;

}
