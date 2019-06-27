package com.inttra.mercury.oceanschedules.rto.geography;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// TODO : remove this class duplicate with geography project
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Geography implements Serializable {

    @JsonProperty(value = "locationId")
    private int locationId;

    @JsonProperty(value = "locationName")
    private String locationName;

    @JsonProperty(value = "subdivisionName")
    private String subdivisionName;

    @JsonProperty(value = "countryName")
    private String countryName;

    @JsonProperty(value = "unLocode")
    private String unLocode;

    // TODO remove attribute in favor of named unLocode
    @JsonProperty(value = "identifiers")
    private List<GeographyIdentifier<LocationIdentifierType>> identifiers;

    @JsonProperty(value = "aka")
    private List<Aka> aka;

    @JsonProperty(value = "identifierAssociations")
    private List<LocationIdentifierAssociation> identifierAssociations;

    @Deprecated
    /**
     * @deprecated
     * This method returns a set of UNLOC codes (identifiers), combining previous unloc codes and AKA unloc codes.
     * AKA is no longer used to provide alternate UNLOC codes. So this method should not be used
     * Instead use {@link #getIdentifiersAndAssociations()},
     */
    public Set<String> getIdentifiersAndAKA() {
        Set<String> unlocs = new HashSet<>();

        if (this.getIdentifiers() != null) {
            for (GeographyIdentifier<LocationIdentifierType> identifier : this.getIdentifiers()) {
                unlocs.add(identifier.getValue());
            }
        }

        if (this.getAka() != null) {
            for (Aka aka : this.getAka()) {
                unlocs.add(aka.getValue());
            }
        }
        return unlocs;
    }

    /**
     * This method returns a set of UNLOC codes (identifiers), combining previous UNLOC codes and Associated UNLOC codes
     * Previous UNLOC Codes represent historical codes used for a location
     * Associated UNLOC codes are alternate UNLOC codes values representing a location
     *
     * @return Set<String>: Unique list of UNLOC codes
     */
    public Set<String> getIdentifiersAndAssociations() {
        Set<String> unlocs = new HashSet<>();

        List<GeographyIdentifier<LocationIdentifierType>> idLisr = this.getIdentifiers();
        if (idLisr != null) {
            for (GeographyIdentifier<LocationIdentifierType> identifier : idLisr) {
                unlocs.add(identifier.getValue());
            }
        }

        List<LocationIdentifierAssociation> associationsList = this.getIdentifierAssociations();
        if (associationsList != null) {
            for (LocationIdentifierAssociation locationIdentifierAssociation : associationsList) {
                unlocs.add(locationIdentifierAssociation.getValue());
            }
        }
        return unlocs;
    }
}

enum CountryIdentifierType {
    ISOAlpha2,
    ISOAlpha3,
    ISONumericUNM49
}
