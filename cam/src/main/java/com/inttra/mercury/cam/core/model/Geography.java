package com.inttra.mercury.cam.core.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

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

    private String unLocode;

    private List<LocationFunction> functions;

    private List<LocationIdentifier> identifiers;

    private List<LocationIdentifierAssociation> identifierAssociations;

    @JsonIgnore
    public String getFormattedName() {
        return (StringUtils.isNotBlank(locationName) ? locationName.trim() : "")
                + (StringUtils.isNotBlank(subdivisionName) ? ", " + subdivisionName.trim() : "")
                + (StringUtils.isNotBlank(countryName) ? ", " + countryName.trim() : "")
                + (StringUtils.isNotBlank(unLocode) ? " (" + unLocode.trim() + ")" : "");
    }
}
