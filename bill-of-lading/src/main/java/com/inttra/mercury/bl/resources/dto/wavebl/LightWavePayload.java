package com.inttra.mercury.bl.resources.dto.wavebl;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LightWavePayload {
    private String thirdParty;
    private String thirdPartyId;
    private String documentId;
    private String externalUserId;
    private String accessToken;
    private String userEmail;
    private String timestamp; // millisecond
}
