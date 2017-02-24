package com.inttra.mercury.model.location;

import com.amazonaws.services.dynamodbv2.datamodeling.*;
import com.google.common.base.MoreObjects;
import com.google.common.base.Objects;
import com.google.common.collect.ImmutableList;
import com.inttra.mercury.model.FunctionOrAka;
import com.inttra.mercury.model.Identifier;

import javax.validation.constraints.Size;
import java.util.Date;
import java.util.List;


/**
 * Location
 * Represents a Location in a Subdivision of a Country
 */
@DynamoDBTable(tableName = "Location")
public class Location {

    /**
     * id - Unique Identifier of the Location
     */
    @DynamoDBHashKey(attributeName = "id")
    private String id;

    @Size(max = 256)
    @DynamoDBAttribute(attributeName = "standardName")
    private String standardName;

    @DynamoDBAttribute(attributeName = "latitude")
    private Double latitude;

    @DynamoDBAttribute(attributeName = "longitude")
    private Double longitude;

    @DynamoDBIgnore
    private List<Identifier<LocationIdentifierType>> identifiers;

    @DynamoDBIgnore
    private List<FunctionOrAka> aka;

    @DynamoDBIgnore
    private List<FunctionOrAka> functions;

    @DynamoDBAttribute(attributeName = "countryReference")
    private String countryReference;

    @DynamoDBAttribute(attributeName = "subdivisionReference")
    private String subdivisionReference;

    @DynamoDBAttribute(attributeName = "status")
    private String status;

    @DynamoDBAttribute(attributeName = "statusDateUtc")
    private Date statusDateUtc;

    @Size(max = 35)
    @DynamoDBAttribute(attributeName = "statusBy")
    private String statusBy;

    @DynamoDBAttribute(attributeName = "createdDateUtc")
    private Date createdDateUtc;

    @Size(max = 35)
    @DynamoDBAttribute(attributeName = "createdBy")
    private String createdBy;

    @DynamoDBAttribute(attributeName = "lastModifiedDateUtc")
    private Date lastModifiedDateUtc;

    @Size(max = 35)
    @DynamoDBAttribute(attributeName = "lastModifiedBy")
    private String lastModifiedBy;

    @DynamoDBVersionAttribute(attributeName = "version")
    private Long version;

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        version = version;
    }


    public String getSubdivisionReference() {
        return subdivisionReference;
    }

    public Location setSubdivisionReference(String subdivisionReference) {
        this.subdivisionReference = subdivisionReference;
        return this;
    }

    public String getCountryReference() {
        return countryReference;
    }

    public Location setCountryReference(String countryReference) {
        this.countryReference = countryReference;
        return this;
    }

    public String getId() {
        return id;
    }

    public Location setId(String id) {
        this.id = id;
        return (Location) this;
    }

    public String getStandardName() {
        return standardName;
    }

    public Location setStandardName(String standardName) {
        this.standardName = standardName;
        return (Location) this;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Location setLatitude(Double latitude) {
        this.latitude = latitude;
        return (Location) this;
    }

    public Double getLongitude() {
        return longitude;
    }

    public Location setLongitude(Double longitude) {
        this.longitude = longitude;
        return (Location) this;
    }

    public List<Identifier<LocationIdentifierType>> getIdentifiers() {
        return identifiers == null
                ? ImmutableList.<Identifier<LocationIdentifierType>>of()
                : ImmutableList.copyOf(identifiers);
    }

    public Location setIdentifiers(List<Identifier<LocationIdentifierType>> identifiers) {
        this.identifiers = identifiers;
        return (Location) this;
    }

    public List<FunctionOrAka> getAka() {
        return aka == null
                ? ImmutableList.<FunctionOrAka>of()
                : ImmutableList.copyOf(aka);
    }

    public Location setAka(List<FunctionOrAka> aka) {
        this.aka = aka;
        return (Location) this;
    }

    public List<FunctionOrAka> getFunctions() {
        return functions == null
                ? ImmutableList.<FunctionOrAka>of()
                : ImmutableList.copyOf(functions);
    }

    public Location setFunctions(List<FunctionOrAka> functions) {
        this.functions = functions;
        return (Location) this;
    }

    public String getStatus() {
        return status;
    }

    public Location setStatus(String status) {
        this.status = status;
        return this;
    }

    public Date getStatusDateUtc() {
        return statusDateUtc;
    }

    public Location setStatusDateUtc(Date statusDateUtc) {
        this.statusDateUtc = statusDateUtc;
        return this;
    }

    public String getStatusBy() {
        return statusBy;
    }

    public Location setStatusBy(String statusBy) {
        this.statusBy = statusBy;
        return this;
    }

    public Date getCreatedDateUtc() {
        return createdDateUtc;
    }

    public Location setCreatedDateUtc(Date createdDateUtc) {
        this.createdDateUtc = createdDateUtc;
        return this;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public Location setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
        return this;
    }

    public Date getLastModifiedDateUtc() {
        return lastModifiedDateUtc;
    }

    public Location setLastModifiedDateUtc(Date lastModifiedDateUtc) {
        this.lastModifiedDateUtc = lastModifiedDateUtc;
        return this;
    }

    public String getLastModifiedBy() {
        return lastModifiedBy;
    }

    public Location setLastModifiedBy(String lastModifiedBy) {
        this.lastModifiedBy = lastModifiedBy;
        return this;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        } else if (!(o instanceof Location)) {
            return false;
        } else {
            Location location = (Location) o;
            return Objects.equal(id, location.id)
                    && Objects.equal(status, location.status)
                    && Objects.equal(statusDateUtc, location.statusDateUtc)
                    && Objects.equal(statusBy, location.statusBy)
                    && Objects.equal(createdDateUtc, location.createdDateUtc)
                    && Objects.equal(createdBy, location.createdBy)
                    && Objects.equal(lastModifiedDateUtc, location.lastModifiedDateUtc)
                    && Objects.equal(lastModifiedBy, location.lastModifiedBy)
                    && Objects.equal(subdivisionReference, location.subdivisionReference)
                    && Objects.equal(countryReference, location.countryReference)
                    && Objects.equal(identifiers, location.identifiers)
                    && Objects.equal(aka, location.aka)
                    && Objects.equal(functions, location.functions)
                    && Objects.equal(latitude, location.latitude)
                    && Objects.equal(longitude, location.longitude)
                    && Objects.equal(standardName, location.standardName);
        }
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id, status, statusDateUtc, statusBy, createdDateUtc, createdBy,
                lastModifiedDateUtc, lastModifiedBy, subdivisionReference, countryReference, identifiers,
                aka,
                functions, latitude, longitude, standardName);
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this)
                .add("id", id)
                .add("status", status)
                .add("statusDateUtc", statusDateUtc)
                .add("statusBy", statusBy)
                .add("createdDateUtc", createdDateUtc)
                .add("createdBy", createdBy)
                .add("lastModifiedDateUtc", lastModifiedDateUtc)
                .add("lastModifiedBy", lastModifiedBy)
                .add("subdivisionReference", subdivisionReference)
                .add("countryReference", countryReference)
                .add("identifiers", identifiers)
                .add("aka", aka)
                .add("functions", functions)
                .add("latitude", latitude)
                .add("longitude", longitude)
                .add("standardName", standardName)
                .toString();
    }
}
