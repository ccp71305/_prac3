package com.inttra.mercury.model.country;

import com.google.common.base.MoreObjects;
import com.google.common.base.Objects;
import com.google.common.collect.ImmutableList;
import com.inttra.mercury.model.FunctionOrAka;
import com.inttra.mercury.model.Identifier;
import java.util.Date;
import java.util.List;
import javax.validation.constraints.Size;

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

  private String id;

  private List<Identifier<CountryIdentifierType>> identifiers;

  private List<FunctionOrAka> aka;

  private List<FunctionOrAka> functions;

  private Double latitude;

  private Double longitude;

  private Long version;

  @Size(max = 256)
  private String standardName;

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

  public Long getVersion() {
    return version;
  }

  public void setVersion(Long version) {
    this.version = version;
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

  public void setIdentifiers(List<Identifier<CountryIdentifierType>> identifiers) {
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

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    } else if (!(o instanceof Country)) {
      return false;
    } else {
      final Country that = (Country) o;
      return Objects.equal(_id, that._id)
          && Objects.equal(id, that.id)
          && Objects.equal(identifiers, that.identifiers)
          && Objects.equal(aka, that.aka)
          && Objects.equal(functions, that.functions)
          && Objects.equal(latitude, that.latitude)
          && Objects.equal(longitude, that.longitude)
          && Objects.equal(standardName, that.standardName)
          && Objects.equal(version, that.version);
    }
  }

  @Override
  public int hashCode() {
    return Objects
        .hashCode(hashCode(), _id, id, identifiers, aka, functions, latitude, longitude,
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
        .add("_id", _id)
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
