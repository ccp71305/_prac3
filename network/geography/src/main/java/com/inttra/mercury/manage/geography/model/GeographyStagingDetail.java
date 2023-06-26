package com.inttra.mercury.manage.geography.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.common.base.Strings;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.util.CollectionSupport;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown=true)
public class GeographyStagingDetail {

    private int id;

    private GeographyType geographyType;

    private String standardName;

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

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDate;

    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDate;

    private String lastModifiedBy;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public String getImportFileDownloadLink() {
        // Todo: to be implemented
        return  null;
    }

    @JsonIgnore
    public boolean isCountryMissingValues() {
        return this.countryId == null || this.countryId > 0 || Strings.isNullOrEmpty(this.standardName) || this.geographyActionType == null;
    }

    @JsonIgnore
    public boolean isSubdivisionMissingValues() {
        return this.subdivisionId == null || this.subdivisionId > 0 || Strings.isNullOrEmpty(this.standardName) || this.geographyActionType == null;
    }

    @JsonIgnore
    public boolean isLocationMissingValues() {
        return this.locationId == null || this.locationId > 0 || Strings.isNullOrEmpty(this.standardName) || this.geographyActionType == null;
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
    public boolean hasSameGeographyStandardName(GeographyStagingDetail detail) {
        return this.getStandardName().equalsIgnoreCase(detail.getStandardName());
    }

    @JsonIgnore
    public boolean hasSameGeographyIdentifiers(GeographyStagingDetail detail) {
        return this.getIdentifiers().size() == detail.getIdentifiers().size() &&
                this.getIdentifiers().containsAll(detail.getIdentifiers());
    }

    @JsonIgnore
    public boolean hasAtleastOneMatchingIdentifier(GeographyStagingDetail detail) {
        return this.getIdentifiers().stream().anyMatch(identifier -> CollectionSupport.collectionHas(detail.getIdentifiers(), identifier));
    }

    @JsonIgnore
    public boolean hasSameGeographyAlternateNames(GeographyStagingDetail detail) {
        return this.getAlternateNames().size() == detail.getAlternateNames().size() &&
                this.getAlternateNames().containsAll(detail.getAlternateNames());
    }

    @JsonIgnore
    public boolean matches(Country country) {

        // has Same entityID;
        if()
    }

}
