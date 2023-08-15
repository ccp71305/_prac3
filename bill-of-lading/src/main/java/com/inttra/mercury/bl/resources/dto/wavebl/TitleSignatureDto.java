package com.inttra.mercury.bl.resources.dto.wavebl;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TitleSignatureDto {
    private String signatoryName;
    private String signatureType;
    private Long signatureTime;
}
