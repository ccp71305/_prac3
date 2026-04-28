package com.inttra.mercury.alliancepartner.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlliancePartnerExportRequest {
    private List<Integer> alliancePartnerIds;
}
