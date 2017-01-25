package com.inttra.mercury.model.networkparticipant.impl;

import com.google.common.base.Objects;
import com.inttra.mercury.model.networkparticipant.IAddress;
import com.inttra.mercury.model.networkparticipant.IIdentifier;
import com.inttra.mercury.model.networkparticipant.INetworkParticipant;

import java.util.Date;
import java.util.UUID;
import javax.validation.constraints.Size;

/**
 *
 */
public class NetworkParticipant implements INetworkParticipant {

  private UUID id;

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

  private IAddress address;

  private IIdentifier identifier;

  private NetworkParticipant() {
    // Only instantiate through builder.
  }

  /**
   *
   * @param builder
   */
  private NetworkParticipant(Builder builder) {
    this.id = builder.id;
    this.type = builder.type;
    this.globalId = builder.globalId;
    this.name = builder.name;
    this.name1 = builder.name1;
    this.name2 = builder.name2;
    this.status = builder.status;
    this.statusDateUtc = builder.statusDateUtc;
    this.createdDateUtc = builder.createdDateUtc;
    this.createdBy = builder.createdBy;
    this.lastModifiedDateUtc = builder.lastModifiedDateUtc;
    this.lastModifiedBy = builder.lastModifiedBy;
    this.address = builder.address;
    this.identifier = builder.identifier;
  }

  public UUID getId() {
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

  public IAddress getAddress() {
    return address;
  }

  public IIdentifier getIdentifier() {
    return identifier;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    NetworkParticipant that = (NetworkParticipant) o;
    return Objects.equal(id, that.id) &&
        Objects.equal(type, that.type) &&
        Objects.equal(globalId, that.globalId) &&
        Objects.equal(name, that.name) &&
        Objects.equal(name1, that.name1) &&
        Objects.equal(name2, that.name2) &&
        Objects.equal(status, that.status) &&
        Objects.equal(statusDateUtc, that.statusDateUtc) &&
        Objects.equal(createdDateUtc, that.createdDateUtc) &&
        Objects.equal(createdBy, that.createdBy) &&
        Objects.equal(lastModifiedDateUtc, that.lastModifiedDateUtc) &&
        Objects.equal(lastModifiedBy, that.lastModifiedBy) &&
        Objects.equal(address, that.address) &&
        Objects.equal(identifier, that.identifier);
  }

  @Override
  public int hashCode() {
    return Objects
        .hashCode(id, type, globalId, name, name1, name2, status, statusDateUtc, createdDateUtc,
            createdBy, lastModifiedDateUtc, lastModifiedBy, address, identifier);
  }

  /**
   *
   */
  public static class Builder {
    private UUID id;
    private String type;
    private String globalId;
    private String name;
    private String name1;
    private String name2;
    private String status;
    private Date statusDateUtc;
    private Date createdDateUtc;
    private String createdBy;
    private Date lastModifiedDateUtc;
    private String lastModifiedBy;
    private IAddress address;
    private IIdentifier identifier;


    public Builder setId(UUID id) {
      this.id = id;
      return this;
    }

    public Builder setType(String type) {
      this.type = type;
      return this;
    }

    public Builder setGlobalId(String globalId) {
      this.globalId = globalId;
      return this;
    }

    public Builder setName(String name) {
      this.name = name;
      return this;
    }

    public Builder setName1(String name1) {
      this.name1 = name1;
      return this;
    }

    public Builder setName2(String name2) {
      this.name2 = name2;
      return this;
    }

    public Builder setStatus(String status) {
      this.status = status;
      return this;
    }

    public Builder setStatusDateUtc(Date statusDateUtc) {
      this.statusDateUtc = statusDateUtc;
      return this;
    }

    public Builder setCreatedDateUtc(Date createdDateUtc) {
      this.createdDateUtc = createdDateUtc;
      return this;
    }

    public Builder setCreatedBy(String createdBy) {
      this.createdBy = createdBy;
      return this;
    }

    public Builder setLastModifiedDateUtc(Date lastModifiedDateUtc) {
      this.lastModifiedDateUtc = lastModifiedDateUtc;
      return this;
    }

    public Builder setLastModifiedBy(String lastModifiedBy) {
      this.lastModifiedBy = lastModifiedBy;
      return this;
    }

    public Builder setAddress(IAddress address) {
      this.address = address;
      return this;
    }

    public Builder setIdentifier(IIdentifier identifier) {
      this.identifier = identifier;
      return this;
    }

    public NetworkParticipant build() {
      return new NetworkParticipant(this);
    }
  }
}
