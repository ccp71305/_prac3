package com.inttra.mercury.model;

import com.google.common.base.MoreObjects;
import com.google.common.base.Objects;
import java.util.Date;
import javax.validation.constraints.Size;

public class FunctionOrAka {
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

  private String value;

  private boolean active;

  private Long version;


  public boolean isActive() {
    return active;
  }

  public String getValue() {
    return value;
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

  public void setActive(boolean active) {
    this.active = active;
  }

  public void setValue(String value) {
    this.value = value;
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
    } else if (!(o instanceof FunctionOrAka)) {
      return false;
    } else {
      final FunctionOrAka that = (FunctionOrAka) o;
      return active == that.active
          && Objects.equal(status, that.status)
          && Objects.equal(statusDateUtc, that.statusDateUtc)
          && Objects.equal(statusBy, that.statusBy)
          && Objects.equal(createdDateUtc, that.createdDateUtc)
          && Objects.equal(createdBy, that.createdBy)
          && Objects.equal(lastModifiedDateUtc, that.lastModifiedDateUtc)
          && Objects.equal(lastModifiedBy, that.lastModifiedBy)
          && Objects.equal(value, that.value)
          && Objects.equal(version, that.version);
    }
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(status, statusDateUtc, statusBy, createdDateUtc, createdBy,
        lastModifiedDateUtc, lastModifiedBy, value, active, version);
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
        .add("value", value)
        .add("active", active)
        .add("version", version)
        .toString();
  }
}
