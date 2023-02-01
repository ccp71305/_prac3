package com.inttra.mercury.oceanschedules.portpair.generator.networkservices.geography.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.common.base.Strings;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class Geography {
    private Integer locationId;
    private String locationName;
    private String subdivisionName;
    private Integer countryId;
    private String countryName;
    private String unLocode;
    private List<GeographyIdentifier<LocationIdentifierType>> identifiers;

    private List<LocationIdentifierAssociation> identifierAssociations;

    private List<Aka> aka;

    /**
     * This method returns a set of UNLOC codes (identifiers), combining previous UNLOC codes and Associated UNLOC codes
     * Previous UNLOC Codes represent historical codes used for a location
     * Associated UNLOC codes are alternate UNLOC codes values representing a location
     *
     * @return Set<String>: Unique list of UNLOC codes
     */
    @JsonIgnore
    public Set<String> getIdentifiersAndAssociations() {
        Set<String> unlocs = new HashSet<>();

        if (this.getIdentifiers() != null) {
            this.getIdentifiers().forEach(identifier -> {
                if (identifier != null &&
                        !Strings.isNullOrEmpty(identifier.getValue()) &&
                        (identifier.getEffectiveUntilUtc() == null ||
                                identifier.getEffectiveUntilUtc().after(new Date()))) {
                    unlocs.add(identifier.getValue());
                }
            });
        }

        if (this.getIdentifierAssociations() != null) {
            this.getIdentifierAssociations().forEach(identifier -> {
                if (identifier != null &&
                        !Strings.isNullOrEmpty(identifier.getValue()) &&
                        identifier.isActive()) {
                    unlocs.add(identifier.getValue());
                }
            });
        }

        return unlocs;
    }
}
