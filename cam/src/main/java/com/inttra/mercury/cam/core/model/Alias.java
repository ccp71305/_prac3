package com.inttra.mercury.cam.core.model;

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
    private Integer ownerId;
    private Integer refId;
    private String alias;
    private boolean prime;
    private boolean active;
}
