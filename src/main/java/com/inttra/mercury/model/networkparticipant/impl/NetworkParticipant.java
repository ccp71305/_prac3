package com.inttra.mercury.model.networkparticipant.impl;

import com.inttra.mercury.model.networkparticipant.IAddress;
import com.inttra.mercury.model.networkparticipant.IIdentifier;
import com.inttra.mercury.model.networkparticipant.INetworkParticipant;

import java.util.Date;
import java.util.UUID;
import javax.validation.constraints.Size;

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

  public NetworkParticipant() {
    setIdentifier(new Identifier());
    setAddress(new Address());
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

  public void setId(UUID id) {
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

  public void setAddress(IAddress address) {
    this.address = address;
  }

  public void setIdentifier(IIdentifier identifier) {
    this.identifier = identifier;
  }
}
