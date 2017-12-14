package com.inttra.mercury.booking.model.Common.Artifacts;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class NetworkParticipant {

    private int id;

    private String name;

    private String inttraCompanyId;

    private Integer globalParentId;

}
