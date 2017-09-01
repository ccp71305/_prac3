package com.inttra.mercury.connections.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class Alias {
    private final String ownerType = "PARTICIPANT";
    private int ownerId;
    private final String refType = "PARTICIPANT";
    private int refId;
    private String alias;
    private boolean prime;
    private boolean active;
}
