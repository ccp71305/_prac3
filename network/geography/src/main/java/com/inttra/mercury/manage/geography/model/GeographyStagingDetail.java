package com.inttra.mercury.manage.geography.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.common.base.Strings;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.util.CollectionSupport;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Size;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown=true)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class GeographyStagingDetail {

    private int id;

    private GeographyType geographyType;

    private String standardName;

    private String status;

    private GeographyImportStatus importStatus;

    private String importStatusReason;

    private Integer countryId;

    private Integer subdivisionId;

    private Integer locationId;

    private List<GeographyIdentifier> identifiers;

    private List<FunctionCode> functionCodes;

    private List<String> alternateNames;

    private GeographyActionType geographyActionType;

    private String importFileLocation;

    private String fileName;

    private Integer fileId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDate;

    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDate;

    private String lastModifiedBy;

    @Size(max = 512)
    private String comment1;

    @Size(max = 512)
    private String comment2;

    @Size(max = 512)
    private String comment3;

    @Size(max = 512)
    private String comment4;

    @Size(max = 512)
    private String comment5;


    @JsonIgnore
    public boolean isCountryMissingValues() {
        if (geographyActionType != null) {
            switch (this.getGeographyActionType()) {
                case ADD:
                    return isMissingName() || isValidNameLength(70)
                            || isMissingIdentifiers() || isIdentifierTypeValueMissing() || isMissingISOAlpha2Identifiers();
                case UPDATE:
                    return isMissingEntityId() || isMissingName()  || isValidNameLength(70)
                            || isMissingIdentifiers() || isIdentifierTypeValueMissing() || isMissingISOAlpha2Identifiers();
                case DELETE:
                    return isMissingEntityId();
                default:
                    return false;
            }
        } else {
            this.setImportStatus(GeographyImportStatus.FAILED);
            this.setImportStatusReason(Constants.FAILED_REASON_MISSING_ACTION_TYPE);
            return true;
        }
    }

    @JsonIgnore
    public boolean isSubdivisionMissingValues() {
        if (geographyActionType != null) {
            switch (this.getGeographyActionType()) {
                case ADD:
                    return isMissingName() || isValidNameLength(70)
                            || isMissingIdentifiers() || isIdentifierTypeValueMissing() || isMissingCountryId();
                case UPDATE:
                    return isMissingEntityId() || isMissingName() || isValidNameLength(70)
                            || isMissingIdentifiers() || isIdentifierTypeValueMissing() || isMissingCountryId();
                case DELETE:
                    return isMissingEntityId();
                default:
                    return false;
            }
        } else {
            this.setImportStatus(GeographyImportStatus.FAILED);
            this.setImportStatusReason(Constants.FAILED_REASON_MISSING_ACTION_TYPE);
            return true;
        }
    }

    @JsonIgnore
    public boolean isLocationMissingValues() {
        if (geographyActionType != null) {
            switch (this.getGeographyActionType()) {
                case ADD:
                    return isMissingName() || isValidNameLength(256)
                            || isMissingIdentifiers() || isIdentifierTypeValueMissing() || isMissingCountryId();
                case UPDATE:
                    return isMissingEntityId() || isMissingName() || isValidNameLength(256)
                            || isMissingIdentifiers() || isIdentifierTypeValueMissing() || isMissingCountryId();
                case DELETE:
                    return isMissingEntityId();
                default:
                    return false;
            }
        } else {
            this.setImportStatus(GeographyImportStatus.FAILED);
            this.setImportStatusReason(Constants.FAILED_REASON_MISSING_ACTION_TYPE);
            return true;
        }
    }

    @JsonIgnore
    private boolean isMissingName() {
        boolean result = Strings.isNullOrEmpty(this.standardName);
        if (result) {
            this.setImportStatusReason(Constants.FAILED_REASON_MISSING_STANDARD_NAME);
        }
        return result;
    }

    @JsonIgnore
    private boolean isValidNameLength(int validLength) {
        boolean result = this.standardName.length() > validLength;
        if (result) {
            this.setImportStatusReason(String.format(Constants.FAILED_REASON_INVALID_STANDARD_NAME_LENGTH, validLength));
        }
        return result;
    }

    @JsonIgnore
    private boolean isMissingIdentifiers() {
        boolean result =  identifiers == null || identifiers.isEmpty();
        if (result) {
            this.setImportStatusReason(Constants.FAILED_REASON_MISSING_IDENTIFIER);
        }
        return result;
    }

    @JsonIgnore
    private boolean isIdentifierTypeValueMissing() {
        boolean result = false;
        for (GeographyIdentifier identifier: identifiers) {
            if (Strings.isNullOrEmpty(identifier.getType()) || Strings.isNullOrEmpty(identifier.getValue())) {
                result = true;
            }
        }
        if (result) {
            this.setImportStatusReason(Constants.FAILED_REASON_INVALID_IDENTIFIER);
        }
        return result;
    }

    @JsonIgnore
    private boolean isMissingISOAlpha2Identifiers() {
        boolean result = true;
        for (GeographyIdentifier identifier: identifiers) {
            if (identifier.getType().equals("ISOAlpha2")) {
                result = false;
            };
        }
        if (result) {
            this.setImportStatusReason(Constants.FAILED_REASON_MISSING_ISOALPHA2_IDENTIFIER);
        }
        return result;
    }

    @JsonIgnore
    private boolean isMissingEntityId() {
        Integer entityId = getGeographyEntityId();
        boolean result =  entityId == null || entityId == 0;
        if (result) {
            this.setImportStatusReason(Constants.FAILED_REASON_MISSING_ENTITY_ID);
        }
        return result;
    }

    @JsonIgnore
    private boolean isMissingCountryId() {
        boolean result = this.countryId == null || this.countryId == 0;
        if (result) {
            this.setImportStatusReason(Constants.FAILED_REASON_MISSING_COUNTRY_ID);
        }
        return result;
    }

    @JsonIgnore
    public boolean isGeographyEntityMissingValues() {
        switch (this.getGeographyType()) {
            case Country:
                return isCountryMissingValues();
            case Subdivision:
                return isSubdivisionMissingValues();
            case Location:
                return isLocationMissingValues();
            default:
                throw new IllegalArgumentException("Invalid GeographyType");
        }
    }

    @JsonIgnore
    public Integer getGeographyEntityId() {
        switch (this.getGeographyType()) {
            case Country:
                return this.countryId;
            case Subdivision:
                return this.subdivisionId;
            case Location:
                return this.locationId;
            default:
                throw new IllegalArgumentException("Invalid GeographyType");
        }
    }

    @JsonIgnore
    public boolean hasSameGeographyEntityId(GeographyStagingDetail detail) {
        return getGeographyEntityId().equals(detail.getGeographyEntityId());
    }

    @JsonIgnore
    public boolean hasSameGeographyEntityId(Country country) {
        return (getGeographyEntityId() != null) && getGeographyEntityId().equals(country.getId());
    }

    @JsonIgnore
    public boolean hasSameGeographyEntityId(Subdivision subdivision) {
        return (getGeographyEntityId() != null) && getGeographyEntityId().equals(subdivision.getId());
    }

    @JsonIgnore
    public boolean hasSameGeographyEntityId(Location location) {
        return (getGeographyEntityId() != null) && getGeographyEntityId().equals(location.getId());
    }

    @JsonIgnore
    public boolean hasSameGeographyStandardName(GeographyStagingDetail detail) {
        return this.getStandardName().equalsIgnoreCase(detail.getStandardName());
    }

    @JsonIgnore
    public boolean hasSameGeographyStandardName(Country country) {
        return this.getStandardName().equalsIgnoreCase(country.getStandardName());
    }

    @JsonIgnore
    public boolean hasSameGeographyStandardName(Subdivision subdivision) {
        return this.getStandardName().equalsIgnoreCase(subdivision.getStandardName())
                && this.getCountryId().equals(subdivision.getCountryReference());
    }

    @JsonIgnore
    public boolean hasSameGeographyStandardName(Location location) {
        int reqCountryId = this.getCountryId() == null ? 0 : this.getCountryId();
        int locationCountryId = location.getCountryReference();

        int reqSubdivisionId = this.getSubdivisionId() == null ? 0 : this.getSubdivisionId();
        int locationSubdivisionId = location.getSubdivisionReference() == null ? 0 : location.getSubdivisionReference();

        return this.getStandardName().equalsIgnoreCase(location.getStandardName())
                && reqCountryId == locationCountryId
                && reqSubdivisionId == locationSubdivisionId;
    }

    @JsonIgnore
    public boolean hasSameGeographyIdentifiers(GeographyStagingDetail detail) {
        return match(this.getIdentifiers(), detail.getIdentifiers());
    }

    @JsonIgnore
    public boolean hasSameGeographyIdentifiers(Country country) {
        return match(this.getGeographyIdentifier(), country.getIdentifiers());
    }

    @JsonIgnore
    public boolean hasSameGeographyIdentifiers(Subdivision subdivision) {
        return match(this.getGeographyIdentifier(), subdivision.getIdentifiers());
    }

    @JsonIgnore
    public boolean hasSameGeographyIdentifiers(Location location) {
        return match(this.getGeographyIdentifier(), location.getIdentifiers());
    }

    @JsonIgnore
    public boolean hasAtleastOneMatchingIdentifier(GeographyStagingDetail detail) {
        return this.getIdentifiers().stream().anyMatch(identifier -> CollectionSupport.collectionHas(detail.getIdentifiers(), identifier));
    }

    @JsonIgnore
    public boolean hasAtleastOneMatchingIdentifier(Country country) {
        if(country == null || country.getIdentifiers() == null || country.getIdentifiers().isEmpty()) {
            return false;
        }
        return this.getGeographyIdentifier().stream().anyMatch(identifier -> CollectionSupport.collectionHas(country.getIdentifiers(), identifier));
    }

    @JsonIgnore
    public boolean hasAtleastOneMatchingIdentifier(Subdivision subdivision) {
        if(subdivision == null || subdivision.getIdentifiers() == null || subdivision.getIdentifiers().isEmpty()) {
            return false;
        }
        return this.getGeographyIdentifier().stream().anyMatch(identifier -> CollectionSupport.collectionHas(subdivision.getIdentifiers(), identifier));
    }

    @JsonIgnore
    public boolean hasAtleastOneMatchingIdentifier(Location location) {
        return this.getGeographyIdentifier().stream().anyMatch(identifier -> CollectionSupport.collectionHas(location.getIdentifiers(), identifier));
    }

    @JsonIgnore
    public boolean hasSameGeographyAlternateNames(GeographyStagingDetail detail) {
        return this.getAlternateNames().size() == detail.getAlternateNames().size() &&
                this.getAlternateNames().containsAll(detail.getAlternateNames());
    }

    @JsonIgnore
    public boolean hasSameGeographyAlternateNames(Country country) {
        List<String> reqAlternateNames = this.getAlternateNames() == null ? Collections.emptyList() : this.getAlternateNames();
        List<String> countryAlternateNames = country.getAka() == null ? Collections.emptyList() : country.getAka().stream()
                .map(aka -> aka.getValue()).collect(Collectors.toList());
        return match(reqAlternateNames, countryAlternateNames);
    }

    @JsonIgnore
    public boolean hasSameGeographyAlternateNames(Subdivision subdivision) {
        List<String> reqAlternateNames = this.getAlternateNames() == null ? Collections.emptyList() : this.getAlternateNames();
        List<String> subdivisionAlternateNames = subdivision.getAka() == null ? Collections.emptyList() : subdivision.getAka().stream()
                .map(aka -> aka.getValue()).collect(Collectors.toList());
        return match(reqAlternateNames, subdivisionAlternateNames);
    }

    @JsonIgnore
    public boolean hasSameGeographyAlternateNames(Location location) {
        List<String> reqAlternateNames = this.getAlternateNames() == null ? Collections.emptyList() : this.getAlternateNames();
        List<String> locationAlternateNames = location.getAka() == null ? Collections.emptyList() : location.getAka().stream()
                .map(aka -> aka.getValue()).collect(Collectors.toList());
        return match(reqAlternateNames, locationAlternateNames);
    }

    @JsonIgnore
    public List<com.inttra.mercury.geography.model.GeographyIdentifier> getGeographyIdentifier() {

        switch (this.getGeographyType()) {
            case Country:
                return this.getIdentifiers().stream()
                        .map(stgIdentifier -> stgIdentifier.getCountryIdentifier())
                        .filter(Optional::isPresent)
                        .map(Optional::get)
                        .collect(Collectors.toList());

            case Subdivision:
                return this.getIdentifiers().stream()
                        .map(stgIdentifier -> stgIdentifier.getSubdivisionIdentifier())
                        .filter(Optional::isPresent)
                        .map(Optional::get)
                        .collect(Collectors.toList());

            case Location:
                return this.getIdentifiers().stream()
                        .map(stgIdentifier -> stgIdentifier.getLocationIdentifier(getGeographyType()))
                        .filter(Optional::isPresent)
                        .map(Optional::get)
                        .collect(Collectors.toList());

            default:
                throw new IllegalArgumentException("Invalid Geography Type");
        }
    }

    @JsonIgnore
    private boolean match(Collection a , Collection b) {
        return a.size() == b.size() && a.containsAll(b);
    }

    @JsonIgnore
    public boolean importFailed() {
        return GeographyImportStatus.FAILED.equals(this.getImportStatus());
    }

    @JsonIgnore
    public static GeographyStagingDetailBuilder buildWithCountry(Country country) {
        List<GeographyIdentifier> identifiers = null;
        if(country.getIdentifiers() != null && !country.getIdentifiers().isEmpty()) {
            identifiers = country.getIdentifiers().stream()
                    .filter(Objects::nonNull)
                    .map(identifier -> GeographyIdentifier.builder()
                            .type(identifier.getType().name())
                            .value(identifier.getValue()).build())
                    .collect(Collectors.toList());
        } else {
            identifiers = Collections.emptyList();
        }
        return GeographyStagingDetail.builder()
                .countryId(country.getId())
                .standardName(country.getStandardName())
                .identifiers(identifiers)
                .alternateNames(country.getAka().stream().map(aka -> aka.getValue()).collect(Collectors.toList()));
    }

    @JsonIgnore
    public static GeographyStagingDetailBuilder buildWithSubdivision(Subdivision subdivision) {
        List<GeographyIdentifier> identifiers = null;
        if(subdivision.getIdentifiers() != null && !subdivision.getIdentifiers().isEmpty()) {
            identifiers = subdivision.getIdentifiers().stream()
                    .filter(Objects::nonNull)
                    .map(identifier -> GeographyIdentifier.builder()
                            .type(identifier.getType().name())
                            .value(identifier.getValue()).build())
                    .collect(Collectors.toList());
        } else {
            identifiers = Collections.emptyList();
        }
        return GeographyStagingDetail.builder()
                .countryId(subdivision.getCountryReference())
                .subdivisionId(subdivision.getId())
                .standardName(subdivision.getStandardName())
                .identifiers(identifiers)
                .alternateNames(subdivision.getAka().stream().map(aka -> aka.getValue()).collect(Collectors.toList()));
    }

    @JsonIgnore
    public static GeographyStagingDetailBuilder buildWithLocation(Location location) {
        List<GeographyIdentifier> identifiers = null;
        if(location.getIdentifiers() != null && !location.getIdentifiers().isEmpty()) {
            identifiers = location.getIdentifiers().stream()
                                .filter(Objects::nonNull)
                                .map(identifier -> GeographyIdentifier.builder()
                                        .type(identifier.getType().name())
                                        .value(identifier.getValue()).build())
                                .collect(Collectors.toList());
        } else {
            identifiers = Collections.emptyList();
        }

        List<FunctionCode> functionCodes = null;
        if(location.getFunctions() != null && !location.getFunctions().isEmpty()) {
            functionCodes = location.getFunctions().stream()
                                .filter(Objects::nonNull)
                                .map(code -> FunctionCode.fromFunctionCode(code.getFunctionCode()))
                                .collect(Collectors.toList());
        } else {
            functionCodes = Collections.emptyList();
        }
        return GeographyStagingDetail.builder()
                .countryId(location.getCountryReference())
                .subdivisionId(location.getSubdivisionReference())
                .locationId(location.getId())
                .standardName(location.getStandardName())
                .identifiers(identifiers)
                .functionCodes(functionCodes)
                .alternateNames(location.getAka().stream().map(aka -> aka.getValue()).collect(Collectors.toList()));
    }

    /**
     * Validates to see if StandardName and Identifiers has characters within
     * ISO-8859-1 character set.
     * @return
     */
    public boolean hasISO8859Characters() {
       return isISO8859(standardName) && isISO8859CertifiedIdentifiers();
    }

    private boolean isISO8859CertifiedIdentifiers() {
        if (identifiers != null) {
            for (GeographyIdentifier identifier : identifiers) {
                if (!isISO8859(identifier.getValue())) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean isISO8859(String value) {
        if (Strings.isNullOrEmpty(value)) {
            return false;
        } else {
            // iterate each char to check if any character is not in ISO-8859-1 range
            for (char c : value.toCharArray()) {
                if ((int) c > 255 ) {
                    return false;
                }
            }
        }
        // All characters are in ISO-8859-1 range
        return true;
    }
}
