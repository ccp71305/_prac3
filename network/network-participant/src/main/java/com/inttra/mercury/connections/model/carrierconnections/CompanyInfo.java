package com.inttra.mercury.connections.model.carrierconnections;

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
public class CompanyInfo {

    private int networkParticipantId;

    private Integer inttraCompanyId;

    private String companyName;

    private String countryName;

    private String cityName;
}
