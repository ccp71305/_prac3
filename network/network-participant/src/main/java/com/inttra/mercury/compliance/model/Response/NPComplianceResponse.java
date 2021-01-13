package com.inttra.mercury.compliance.model.Response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.rps.model.RpsStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class NPComplianceResponse {

    private String inttraCompanyId;

    private RpsStatus rpsStatus;

    private String error;
}
