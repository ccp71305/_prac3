package com.inttra.mercury.booking.model.Common.Artifacts;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class Alias {

    private final String ownerType = "PARTICIPANT";

    private Integer ownerId;

    private Integer refId;

    private String alias;

    private boolean prime;

    private boolean active;

}
