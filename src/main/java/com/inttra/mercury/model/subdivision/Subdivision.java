package com.inttra.mercury.model.subdivision;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBVersionAttribute;
import com.google.common.base.MoreObjects;
import com.google.common.base.Objects;
import com.google.common.collect.ImmutableList;
import com.inttra.mercury.model.FunctionOrAka;
import com.inttra.mercury.model.Identifier;

import javax.validation.constraints.Size;
import java.util.Date;
import java.util.List;

/**
 * Subdivision
 * Represents Subdivision in a Country
 */
public class Subdivision {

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
    private List<Identifier<SubdivisionIdentifierType>> identifiers;

    @DynamoDBIgnore
    private List<FunctionOrAka> aka;

    @DynamoDBIgnore
    private List<FunctionOrAka> functions;

    @DynamoDBAttribute(attributeName = "countryReference")
    private String countryReference;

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


    public String getCountryReference() {
        return countryReference;
    }

    public Subdivision setCountryReference(String countryReference) {
        this.countryReference = countryReference;
        return this;
    }

    public String getId() {
        return id;
    }

    public Subdivision setId(String id) {
        this.id = id;
        return (Subdivision) this;
    }

    public String getStandardName() {
        return standardName;
    }

    public Subdivision setStandardName(String standardName) {
        this.standardName = standardName;
        return (Subdivision) this;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Subdivision setLatitude(Double latitude) {
        this.latitude = latitude;
        return (Subdivision) this;
    }

    public Double getLongitude() {
        return longitude;
    }

    public Subdivision setLongitude(Double longitude) {
        this.longitude = longitude;
        return (Subdivision) this;
    }

    public List<Identifier<SubdivisionIdentifierType>> getIdentifiers() {
        return identifiers == null
                ? ImmutableList.<Identifier<SubdivisionIdentifierType>>of()
                : ImmutableList.copyOf(identifiers);
    }

    public Subdivision setIdentifiers(List<Identifier<SubdivisionIdentifierType>> identifiers) {
        this.identifiers = identifiers;
        return (Subdivision) this;
    }

    public List<FunctionOrAka> getAka() {
        return aka == null
                ? ImmutableList.<FunctionOrAka>of()
                : ImmutableList.copyOf(aka);
    }

    public Subdivision setAka(List<FunctionOrAka> aka) {
        this.aka = aka;
        return (Subdivision) this;
    }

    public List<FunctionOrAka> getFunctions() {
        return functions == null
                ? ImmutableList.<FunctionOrAka>of()
                : ImmutableList.copyOf(functions);
    }

    public Subdivision setFunctions(List<FunctionOrAka> functions) {
        this.functions = functions;
        return (Subdivision) this;
    }

    public String getStatus() {
        return status;
    }

    public Subdivision setStatus(String status) {
        this.status = status;
        return this;
    }

    public Date getStatusDateUtc() {
        return statusDateUtc;
    }

    public Subdivision setStatusDateUtc(Date statusDateUtc) {
        this.statusDateUtc = statusDateUtc;
        return this;
    }

    public String getStatusBy() {
        return statusBy;
    }

    public Subdivision setStatusBy(String statusBy) {
        this.statusBy = statusBy;
        return this;
    }

    public Date getCreatedDateUtc() {
        return createdDateUtc;
    }

    public Subdivision setCreatedDateUtc(Date createdDateUtc) {
        this.createdDateUtc = createdDateUtc;
        return this;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public Subdivision setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
        return this;
    }

    public Date getLastModifiedDateUtc() {
        return lastModifiedDateUtc;
    }

    public Subdivision setLastModifiedDateUtc(Date lastModifiedDateUtc) {
        this.lastModifiedDateUtc = lastModifiedDateUtc;
        return this;
    }

    public String getLastModifiedBy() {
        return lastModifiedBy;
    }

    public Subdivision setLastModifiedBy(String lastModifiedBy) {
        this.lastModifiedBy = lastModifiedBy;
        return this;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        } else if (!(o instanceof Subdivision)) {
            return false;
        } else {
            Subdivision that = (Subdivision) o;
            return Objects.equal(status, that.status)
                    && Objects.equal(statusDateUtc, that.statusDateUtc)
                    && Objects.equal(statusBy, that.statusBy)
                    && Objects.equal(createdDateUtc, that.createdDateUtc)
                    && Objects.equal(createdBy, that.createdBy)
                    && Objects.equal(lastModifiedDateUtc, that.lastModifiedDateUtc)
                    && Objects.equal(lastModifiedBy, that.lastModifiedBy)
                    && Objects.equal(countryReference, that.countryReference)
                    && Objects.equal(id, that.id)
                    && Objects.equal(identifiers, that.identifiers)
                    && Objects.equal(aka, that.aka)
                    && Objects.equal(functions, that.functions)
                    && Objects.equal(latitude, that.latitude)
                    && Objects.equal(longitude, that.longitude)
                    && Objects.equal(standardName, that.standardName);
        }
    }

    @Override
    public int hashCode() {
        return Objects
                .hashCode(status, statusDateUtc, statusBy, createdDateUtc, createdBy, lastModifiedDateUtc,
                        lastModifiedBy, countryReference, id, identifiers, aka, functions, latitude,
                        longitude, standardName);
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this)
                .add("status", status)
                .add("statusDateUtc", statusDateUtc)
                .add("statusBy", statusBy)
                .add("createdDateUtc", createdDateUtc)
                .add("createdBy", createdBy)
                .add("lastModifiedDateUtc", lastModifiedDateUtc)
                .add("lastModifiedBy", lastModifiedBy)
                .add("countryReference", countryReference)
                .add("id", id)
                .add("identifiers", identifiers)
                .add("aka", aka)
                .add("functions", functions)
                .add("latitude", latitude)
                .add("longitude", longitude)
                .add("standardName", standardName)
                .toString();
    }
}
