package com.inttra.mercury.model.country;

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
 * Country
 * Represents Country Data
 */
@DynamoDBTable(tableName = "Country")
public class Country {

    /**
     * id - Unique Identifier of the Country
     */
    @DynamoDBHashKey(attributeName = "id")
    private String id;

    /**
     * standardName - Standard Name of the Country
     */
    @Size(max = 256)
    @DynamoDBAttribute(attributeName = "standardName")
    private String standardName;

    @DynamoDBAttribute(attributeName = "latitude")
    private Double latitude;

    @DynamoDBAttribute(attributeName = "longitude")
    private Double longitude;

    @DynamoDBIgnore
    private List<Identifier<CountryIdentifierType>> identifiers;

    @DynamoDBIgnore
    private List<FunctionOrAka> aka;

    @DynamoDBIgnore
    private List<FunctionOrAka> functions;

    @DynamoDBAttribute(attributeName = "status")
    protected String status;

    @DynamoDBAttribute(attributeName = "statusDateUtc")
    protected Date statusDateUtc;

    @Size(max = 35)
    @DynamoDBAttribute(attributeName = "statusBy")
    protected String statusBy;

    @DynamoDBAttribute(attributeName = "createdDateUtc")
    protected Date createdDateUtc;

    @Size(max = 35)
    @DynamoDBAttribute(attributeName = "createdBy")
    protected String createdBy;

    @DynamoDBAttribute(attributeName = "lastModifiedDateUtc")
    protected Date lastModifiedDateUtc;

    @Size(max = 35)
    @DynamoDBAttribute(attributeName = "lastModifiedBy")
    protected String lastModifiedBy;

    @DynamoDBVersionAttribute(attributeName = "version")
    private Long version;

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        version = version;
    }

    public String getId() {
        return id;
    }

    public Country setId(String id) {
        this.id = id;
        return (Country) this;
    }

    public String getStandardName() {
        return standardName;
    }

    public Country setStandardName(String standardName) {
        this.standardName = standardName;
        return (Country) this;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Country setLatitude(Double latitude) {
        this.latitude = latitude;
        return (Country) this;
    }

    public Double getLongitude() {
        return longitude;
    }

    public Country setLongitude(Double longitude) {
        this.longitude = longitude;
        return (Country) this;
    }

    public List<Identifier<CountryIdentifierType>> getIdentifiers() {
        return identifiers == null
                ? ImmutableList.<Identifier<CountryIdentifierType>>of()
                : ImmutableList.copyOf(identifiers);
    }

    public Country setIdentifiers(List<Identifier<CountryIdentifierType>> identifiers) {
        this.identifiers = identifiers;
        return (Country) this;
    }

    public List<FunctionOrAka> getAka() {
        return aka == null ? ImmutableList.<FunctionOrAka>of() : ImmutableList.copyOf(aka);
    }

    public Country setAka(List<FunctionOrAka> aka) {
        this.aka = aka;
        return (Country) this;
    }

    public List<FunctionOrAka> getFunctions() {
        return functions == null ? ImmutableList.<FunctionOrAka>of() : ImmutableList.copyOf(functions);
    }

    public Country setFunctions(List<FunctionOrAka> functions) {
        this.functions = functions;
        return (Country) this;
    }

    public String getStatus() {
        return status;
    }

    public Country setStatus(String status) {
        this.status = status;
        return this;
    }

    public Date getStatusDateUtc() {
        return statusDateUtc;
    }

    public Country setStatusDateUtc(Date statusDateUtc) {
        this.statusDateUtc = statusDateUtc;
        return this;
    }

    public String getStatusBy() {
        return statusBy;
    }

    public Country setStatusBy(String statusBy) {
        this.statusBy = statusBy;
        return this;
    }

    public Date getCreatedDateUtc() {
        return createdDateUtc;
    }

    public Country setCreatedDateUtc(Date createdDateUtc) {
        this.createdDateUtc = createdDateUtc;
        return this;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public Country setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
        return this;
    }

    public Date getLastModifiedDateUtc() {
        return lastModifiedDateUtc;
    }

    public Country setLastModifiedDateUtc(Date lastModifiedDateUtc) {
        this.lastModifiedDateUtc = lastModifiedDateUtc;
        return this;
    }

    public String getLastModifiedBy() {
        return lastModifiedBy;
    }

    public Country setLastModifiedBy(String lastModifiedBy) {
        this.lastModifiedBy = lastModifiedBy;
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Country)) {
            return false;
        }
        Country that = (Country) o;
        return Objects.equal(id, that.id) &&
                Objects.equal(identifiers, that.identifiers) &&
                Objects.equal(aka, that.aka) &&
                Objects.equal(functions, that.functions) &&
                Objects.equal(latitude, that.latitude) &&
                Objects.equal(longitude, that.longitude) &&
                Objects.equal(standardName, that.standardName) &&
                Objects.equal(version, that.version);
    }

    @Override
    public int hashCode() {
        return Objects
                .hashCode(hashCode(), id, identifiers, aka, functions, latitude, longitude,
                        standardName, version);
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
                .add("id", id)
                .add("identifiers", identifiers)
                .add("aka", aka)
                .add("functions", functions)
                .add("latitude", latitude)
                .add("longitude", longitude)
                .add("standardName", standardName)
                .add("version", version)
                .toString();
    }
}
