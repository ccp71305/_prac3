package com.inttra.mercury.bl.resources.dto.wavebl;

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
public class IdentifyingCodeDto {
    private String DCSAResponsibleAgencyCode;
    private String partyCode;
}
