package com.inttra.mercury.model.country;

import com.google.common.base.MoreObjects;
import com.google.common.base.Objects;
import com.google.common.collect.ImmutableList;
import com.inttra.mercury.model.FunctionOrAka;
import com.inttra.mercury.model.Identifier;

import javax.validation.constraints.Size;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class Country {
  protected String status;

  protected Date statusDateUtc;

  @Size(max = 35)
  protected String statusBy;

  protected Date createdDateUtc;

  @Size(max = 35)
  protected String createdBy;

  protected Date lastModifiedDateUtc;

  @Size(max = 35)
  protected String lastModifiedBy;

  private String _id;

  private UUID id;

  private List<Identifier<CountryIdentifierType>> identifiers;

  private List<FunctionOrAka> aka;

  private List<FunctionOrAka> functions;

  private Double latitude;

  private Double longitude;

  @Size(max = 256)
  private String standardName;

  public String get_id() {
    return _id;
  }

  public UUID getId() {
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

  public List<Identifier<CountryIdentifierType>> getIdentifiers() {
    return identifiers == null
        ? ImmutableList.<Identifier<CountryIdentifierType>>of()
        : ImmutableList.copyOf(identifiers);
  }

  public List<FunctionOrAka> getAka() {
    return aka == null ? ImmutableList.<FunctionOrAka>of() : ImmutableList.copyOf(aka);
  }

  public List<FunctionOrAka> getFunctions() {
    return functions == null ? ImmutableList.<FunctionOrAka>of() : ImmutableList.copyOf(functions);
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

  public Country setId(UUID id) {
    this.id = id;
    return (Country) this;
  }

  public Country setStandardName(String standardName) {
    this.standardName = standardName;
    return (Country) this;
  }

  public Country setLatitude(Double latitude) {
    this.latitude = latitude;
    return (Country) this;
  }

  public Country setLongitude(Double longitude) {
    this.longitude = longitude;
    return (Country) this;
  }

  public Country setIdentifiers(List<Identifier<CountryIdentifierType>> identifiers) {
    this.identifiers = identifiers;
    return (Country) this;
  }

  public Country setAka(List<FunctionOrAka> aka) {
    this.aka = aka;
    return (Country) this;
  }

  public Country setFunctions(List<FunctionOrAka> functions) {
    this.functions = functions;
    return (Country) this;
  }

  public Country setStatus(String status) {
    this.status = status;
    return this;
  }

  public Country setStatusDateUtc(Date statusDateUtc) {
    this.statusDateUtc = statusDateUtc;
    return this;
  }

  public Country setStatusBy(String statusBy) {
    this.statusBy = statusBy;
    return this;
  }

  public Country setCreatedDateUtc(Date createdDateUtc) {
    this.createdDateUtc = createdDateUtc;
    return this;
  }

  public Country setCreatedBy(String createdBy) {
    this.createdBy = createdBy;
    return this;
  }

  public Country setLastModifiedDateUtc(Date lastModifiedDateUtc) {
    this.lastModifiedDateUtc = lastModifiedDateUtc;
    return this;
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
    return Objects.equal(_id, that._id) &&
        Objects.equal(id, that.id) &&
        Objects.equal(identifiers, that.identifiers) &&
        Objects.equal(aka, that.aka) &&
        Objects.equal(functions, that.functions) &&
        Objects.equal(latitude, that.latitude) &&
        Objects.equal(longitude, that.longitude) &&
        Objects.equal(standardName, that.standardName);
  }

  @Override
  public int hashCode() {
    return Objects
        .hashCode(hashCode(), _id, id, identifiers, aka, functions, latitude, longitude,
            standardName);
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
        .add("_id", _id)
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
