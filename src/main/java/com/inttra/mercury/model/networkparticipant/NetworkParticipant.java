package com.inttra.mercury.model.networkparticipant;

import com.google.common.base.MoreObjects;
import com.google.common.base.Objects;
import com.inttra.mercury.model.Identifier;
import java.util.Date;
import javax.validation.constraints.Size;


/**
 *
 */
public class NetworkParticipant {
  private String _id;

  private String id;

  @Size(max = 35)
  private String type;

  @Size(max = 35)
  private String globalId;

  @Size(max = 70)
  private String name;

  @Size(max = 35)
  private String name1;

  @Size(max = 35)
  private String name2;

  @Size(max = 35)
  private String status;

  private Date statusDateUtc;

  private Date createdDateUtc;

  @Size(max = 35)
  private String createdBy;

  private Date lastModifiedDateUtc;

  @Size(max = 35)
  private String lastModifiedBy;

  private Address address;

  private Identifier<NetworkParticipantIdentifierType> identifier;

  private Long version;


  public String get_id() {
    return _id;
  }

  public String getId() {
    return id;
  }

  public String getType() {
    return type;
  }

  public String getGlobalId() {
    return globalId;
  }

  public String getName() {
    return name;
  }

  public String getName1() {
    return name1;
  }

  public String getName2() {
    return name2;
  }

  public String getStatus() {
    return status;
  }

  public Date getStatusDateUtc() {
    return statusDateUtc;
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

  public Long getVersion() {
    return version;
  }

  public void setVersion(Long version) {
    this.version = version;
  }

  public Address getAddress() {
    return address;
  }

  public Identifier<NetworkParticipantIdentifierType> getIdentifier() {
    return identifier;
  }


  public void setId(String id) {
    this.id = id;
  }

  public void setType(String type) {
    this.type = type;
  }

  public void setGlobalId(String globalId) {
    this.globalId = globalId;
  }

  public void setName(String name) {
    this.name = name;
  }

  public void setName1(String name1) {
    this.name1 = name1;
  }

  public void setName2(String name2) {
    this.name2 = name2;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public void setStatusDateUtc(Date statusDateUtc) {
    this.statusDateUtc = statusDateUtc;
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

  public void setAddress(Address address) {
    this.address = address;
  }

  public void setIdentifier(Identifier<NetworkParticipantIdentifierType> identifier) {
    this.identifier = identifier;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    } else if (!(o instanceof NetworkParticipant)) {
      return false;
    } else {
      NetworkParticipant that = (NetworkParticipant) o;
      return Objects.equal(_id, that._id)
          && Objects.equal(id, that.id)
          && Objects.equal(type, that.type)
          && Objects.equal(globalId, that.globalId)
          && Objects.equal(name, that.name)
          && Objects.equal(name1, that.name1)
          && Objects.equal(name2, that.name2)
          && Objects.equal(status, that.status)
          && Objects.equal(statusDateUtc, that.statusDateUtc)
          && Objects.equal(createdDateUtc, that.createdDateUtc)
          && Objects.equal(createdBy, that.createdBy)
          && Objects.equal(lastModifiedDateUtc, that.lastModifiedDateUtc)
          && Objects.equal(lastModifiedBy, that.lastModifiedBy)
          && Objects.equal(address, that.address)
          && Objects.equal(identifier, that.identifier)
          && Objects.equal(version, that.version);
    }
  }

  @Override
  public int hashCode() {
    return Objects
        .hashCode(_id, id, type, globalId, name, name1, name2, status, statusDateUtc,
            createdDateUtc, createdBy, lastModifiedDateUtc, lastModifiedBy, address, identifier,
            version);
  }

  @Override
  public String toString() {
    return MoreObjects.toStringHelper(this)
        .add("_id", _id)
        .add("id", id)
        .add("type", type)
        .add("globalId", globalId)
        .add("name", name)
        .add("name1", name1)
        .add("name2", name2)
        .add("status", status)
        .add("statusDateUtc", statusDateUtc)
        .add("createdDateUtc", createdDateUtc)
        .add("createdBy", createdBy)
        .add("lastModifiedDateUtc", lastModifiedDateUtc)
        .add("lastModifiedBy", lastModifiedBy)
        .add("address", address)
        .add("identifier", identifier)
        .add("version", version)
        .toString();
  }
}
