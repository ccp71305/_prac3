package com.inttra.mercury.commercialentity.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Paginated wrapper for CommercialEntityStagingDetail results.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CommercialEntityStagingDetails {

    private int totalCount;
    private int resultsCount;
    private List<CommercialEntityStagingDetail> results;
}





