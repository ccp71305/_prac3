package com.inttra.mercury.rates.contract.clients.networkservices.geography.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.model.Aka;
import lombok.Data;

import java.io.Serializable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Geography implements Serializable {

    private int locationId;
    private String locationName;
    private String subdivisionCode;
    private String subdivisionName;
    private int countryId;
    private String countryCode;
    private String countryName;
    private String unLocode;
    private List<GeographyIdentifier> identifiers;
    private List<LocationAssociation> identifierAssociations;
    private List<Aka> aka;
    private List<Geography> portsOfEquivalence;

    /**
     * This method returns a set of UNLOC codes (identifiers), combining previous UNLOC codes and Associated UNLOC codes
     * Previous UNLOC Codes represent historical codes used for a location
     * Associated UNLOC codes are alternate UNLOC codes values representing a location
     *
     * @return Set<String>: Unique list of UNLOC codes
     */
    public Set<String> getIdentifiersAndAssociations() {
        Set<String> unlocs = new HashSet<>();

        List<GeographyIdentifier> idLisr = this.getIdentifiers();
        if (idLisr != null) {
            for (GeographyIdentifier identifier : idLisr) {
                unlocs.add(identifier.getValue());
            }
        }

        List<LocationAssociation> associationsList = this.getIdentifierAssociations();
        if (associationsList != null) {
            for (LocationAssociation locationIdentifierAssociation : associationsList) {
                unlocs.add(locationIdentifierAssociation.getValue());
            }
        }
        return unlocs;
    }
}

