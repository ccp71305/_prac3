package com.inttra.mercury.alliancepartner.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlliancePartnerStagingDetails {
    private int totalCount;
    private int resultsCount;
    private List<AlliancePartnerStagingDetail> results;
}
