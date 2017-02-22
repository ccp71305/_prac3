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
 *
 */
@DynamoDBTable(tableName="Location")
public class Location {

  @DynamoDBHashKey(attributeName="id")
  private String id;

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

  @DynamoDBAttribute(attributeName = "subdivisionReference")
  private String subdivisionReference;

  @DynamoDBAttribute(attributeName = "countryReference")
  private String countryReference;

  @DynamoDBIgnore
  private List<Identifier<LocationIdentifierType>> identifiers;

  @DynamoDBIgnore
  private List<FunctionOrAka> aka;

  @DynamoDBIgnore
  private List<FunctionOrAka> functions;

  @DynamoDBAttribute(attributeName = "latitude")
  private Double latitude;

  @DynamoDBAttribute(attributeName = "longitude")
  private Double longitude;

  @Size(max = 256)
  @DynamoDBAttribute(attributeName = "standardName")
  private String standardName;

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

  public String getCountryReference() {
    return countryReference;
  }

  public String getId() {
    return id;
  }

  public String getStandardName() {
    return standardName;
  }

  public Double getLatitude() {
    return latitude;
  }

  public Double getLongitude() {
    return longitude;
  }

  public List<Identifier<LocationIdentifierType>> getIdentifiers() {
    return identifiers == null
        ? ImmutableList.<Identifier<LocationIdentifierType>>of()
        : ImmutableList.copyOf(identifiers);
  }

  public List<FunctionOrAka> getAka() {
    return aka == null
        ? ImmutableList.<FunctionOrAka>of()
        : ImmutableList.copyOf(aka);
  }

  public List<FunctionOrAka> getFunctions() {
    return functions == null
        ? ImmutableList.<FunctionOrAka>of()
        : ImmutableList.copyOf(functions);
  }

  public String getStatus() {
    return status;
  }

  public Date getStatusDateUtc() {
    return statusDateUtc;
  }

  public String getStatusBy() {
    return statusBy;
  }

  public Date getCreatedDateUtc() {
    return createdDateUtc;
  }

  public String getCreatedBy() {
    return createdBy;
  }

  public Date getLastModifiedDateUtc() {
    return lastModifiedDateUtc;
  }

  public String getLastModifiedBy() {
    return lastModifiedBy;
  }

  public Location setSubdivisionReference(String subdivisionReference) {
    this.subdivisionReference = subdivisionReference;
    return this;
  }

  public Location setCountryReference(String countryReference) {
    this.countryReference = countryReference;
    return this;
  }

  public Location setId(String id) {
    this.id = id;
    return (Location) this;
  }

  public Location setStandardName(String standardName) {
    this.standardName = standardName;
    return (Location) this;
  }

  public Location setLatitude(Double latitude) {
    this.latitude = latitude;
    return (Location) this;
  }

  public Location setLongitude(Double longitude) {
    this.longitude = longitude;
    return (Location) this;
  }

  public Location setIdentifiers(List<Identifier<LocationIdentifierType>> identifiers) {
    this.identifiers = identifiers;
    return (Location) this;
  }

  public Location setAka(List<FunctionOrAka> aka) {
    this.aka = aka;
    return (Location) this;
  }

  public Location setFunctions(List<FunctionOrAka> functions) {
    this.functions = functions;
    return (Location) this;
  }

  public Location setStatus(String status) {
    this.status = status;
    return this;
  }

  public Location setStatusDateUtc(Date statusDateUtc) {
    this.statusDateUtc = statusDateUtc;
    return this;
  }

  public Location setStatusBy(String statusBy) {
    this.statusBy = statusBy;
    return this;
  }

  public Location setCreatedDateUtc(Date createdDateUtc) {
    this.createdDateUtc = createdDateUtc;
    return this;
  }

  public Location setCreatedBy(String createdBy) {
    this.createdBy = createdBy;
    return this;
  }

  public Location setLastModifiedDateUtc(Date lastModifiedDateUtc) {
    this.lastModifiedDateUtc = lastModifiedDateUtc;
    return this;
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
