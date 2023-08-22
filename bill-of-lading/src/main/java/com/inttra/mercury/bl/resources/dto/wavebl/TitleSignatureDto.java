package com.inttra.mercury.bl.resources.dto.wavebl;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public class TitleSignatureDto {
    private String signatoryName;
    private String signatureType;
    private String endoredToName;
    private Long signatureTime;
}
