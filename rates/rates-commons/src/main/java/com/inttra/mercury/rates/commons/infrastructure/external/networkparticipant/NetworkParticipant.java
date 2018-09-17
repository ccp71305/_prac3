package com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class NetworkParticipant {
    private int id;

    private Integer globalParentId;

    private String name;

    private Integer inttraCompanyId;

    private String alias;

    private String scacCode;
}
