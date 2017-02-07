package com.inttra.mercury.model.location;

import com.google.common.base.MoreObjects;
import com.google.common.base.Objects;
import com.google.common.collect.ImmutableList;
import com.inttra.mercury.model.FunctionOrAka;
import com.inttra.mercury.model.Identifier;
import java.util.Date;
import java.util.List;
import javax.validation.constraints.Size;


/**
 *
 */
public class Location {

  private String _id;

  private String id;

  private String status;

  private Date statusDateUtc;

  @Size(max = 35)
  private String statusBy;

  private Date createdDateUtc;

  @Size(max = 35)
  private String createdBy;

  private Date lastModifiedDateUtc;

  @Size(max = 35)
  private String lastModifiedBy;

  private String subdivisionReference;

  private String countryReference;

  private List<Identifier<LocationIdentifierType>> identifiers;

  private List<FunctionOrAka> aka;

  private List<FunctionOrAka> functions;

  private Double latitude;

  private Double longitude;

  @Size(max = 256)
  private String standardName;

  private Long version;


  public String getSubdivisionReference() {
    return subdivisionReference;
  }

  public String getCountryReference() {
    return countryReference;
  }

  public String get_id() {
    return _id;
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

  public void setSubdivisionReference(String subdivisionReference) {
    this.subdivisionReference = subdivisionReference;
  }

  public void setCountryReference(String countryReference) {
    this.countryReference = countryReference;
  }

  public void setId(String id) {
    this.id = id;
  }

  public void setStandardName(String standardName) {
    this.standardName = standardName;
  }

  public void setLatitude(Double latitude) {
    this.latitude = latitude;
  }

  public void setLongitude(Double longitude) {
    this.longitude = longitude;
  }

  public void setIdentifiers(List<Identifier<LocationIdentifierType>> identifiers) {
    this.identifiers = identifiers;
  }

  public void setAka(List<FunctionOrAka> aka) {
    this.aka = aka;
  }

  public void setFunctions(List<FunctionOrAka> functions) {
    this.functions = functions;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public void setStatusDateUtc(Date statusDateUtc) {
    this.statusDateUtc = statusDateUtc;
  }

  public void setStatusBy(String statusBy) {
    this.statusBy = statusBy;
  }

  public void setCreatedDateUtc(Date createdDateUtc) {
    this.createdDateUtc = createdDateUtc;
  }

  public void setCreatedBy(String createdBy) {
    this.createdBy = createdBy;
  }

  public void setLastModifiedDateUtc(Date lastModifiedDateUtc) {
    this.lastModifiedDateUtc = lastModifiedDateUtc;
  }

  public void setLastModifiedBy(String lastModifiedBy) {
    this.lastModifiedBy = lastModifiedBy;
  }

  public Long getVersion() {
    return version;
  }

  public void setVersion(Long version) {
    this.version = version;
  }


  @Override
  public boolean equals(final Object o) {
    if (this == o) {
      return true;
    } else if (!(o instanceof Location)) {
      return false;
    } else {
      Location location = (Location) o;
      return Objects.equal(_id, location._id)
          && Objects.equal(id, location.id)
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
          && Objects.equal(standardName, location.standardName)
          && Objects.equal(version, location.version);
    }
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(_id, id, status, statusDateUtc, statusBy, createdDateUtc, createdBy,
        lastModifiedDateUtc, lastModifiedBy, subdivisionReference, countryReference, identifiers,
        aka, functions, latitude, longitude, standardName, version);
  }

  @Override
  public String toString() {
    return MoreObjects.toStringHelper(this)
        .add("_id", _id)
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
        .add("version", version)
        .toString();
  }
}
