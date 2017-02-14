package com.inttra.mercury.model.subdivision;

import com.google.common.base.MoreObjects;
import com.google.common.base.Objects;
import com.google.common.collect.ImmutableList;
import com.inttra.mercury.model.FunctionOrAka;
import com.inttra.mercury.model.Identifier;

import javax.validation.constraints.Size;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class Subdivision {
  private String _id;

  private UUID id;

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

  private UUID countryReference;

  private List<Identifier<SubdivisionIdentifierType>> identifiers;

  private List<FunctionOrAka> aka;

  private List<FunctionOrAka> functions;

  private Double latitude;

  private Double longitude;

  @Size(max = 256)
  private String standardName;


  public UUID getCountryReference() {
    return countryReference;
  }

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

  public List<Identifier<SubdivisionIdentifierType>> getIdentifiers() {
    return identifiers == null
        ? ImmutableList.<Identifier<SubdivisionIdentifierType>>of()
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

  public Subdivision setId(UUID id) {
    this.id = id;
    return (Subdivision) this;
  }

  public Subdivision setCountryReference(UUID countryReference) {
    this.countryReference = countryReference;
    return this;
  }

  public Subdivision setStandardName(String standardName) {
    this.standardName = standardName;
    return (Subdivision) this;
  }

  public Subdivision setLatitude(Double latitude) {
    this.latitude = latitude;
    return (Subdivision) this;
  }

  public Subdivision setLongitude(Double longitude) {
    this.longitude = longitude;
    return (Subdivision) this;
  }

  public Subdivision setIdentifiers(List<Identifier<SubdivisionIdentifierType>> identifiers) {
    this.identifiers = identifiers;
    return (Subdivision) this;
  }

  public Subdivision setAka(List<FunctionOrAka> aka) {
    this.aka = aka;
    return (Subdivision) this;
  }

  public Subdivision setFunctions(List<FunctionOrAka> functions) {
    this.functions = functions;
    return (Subdivision) this;
  }

  public Subdivision setStatus(String status) {
    this.status = status;
    return this;
  }

  public Subdivision setStatusDateUtc(Date statusDateUtc) {
    this.statusDateUtc = statusDateUtc;
    return this;
  }

  public Subdivision setStatusBy(String statusBy) {
    this.statusBy = statusBy;
    return this;
  }

  public Subdivision setCreatedDateUtc(Date createdDateUtc) {
    this.createdDateUtc = createdDateUtc;
    return this;
  }

  public Subdivision setCreatedBy(String createdBy) {
    this.createdBy = createdBy;
    return this;
  }

  public Subdivision setLastModifiedDateUtc(Date lastModifiedDateUtc) {
    this.lastModifiedDateUtc = lastModifiedDateUtc;
    return this;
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
          && Objects.equal(_id, that._id)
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
            lastModifiedBy, countryReference, _id, id, identifiers, aka, functions, latitude,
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
