package com.inttra.mercury.rates.commons.infrastructure.external.geography;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Geography {
    private int locationId;

    private String locationName;

    private String subdivisionName;

    private int countryId;

    private String countryName;

    private String countryCode;

    private String unLocode;
}
