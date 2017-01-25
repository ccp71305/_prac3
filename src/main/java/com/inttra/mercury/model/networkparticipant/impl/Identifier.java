package com.inttra.mercury.model.networkparticipant.impl;

import com.inttra.mercury.model.networkparticipant.IIdentifier;
import java.util.Date;
import javax.validation.constraints.Size;


public class Identifier implements IIdentifier {
  
  private Date createdDateUtc;

  @Size(max = 35)
  private String createdBy;

  private Date lastModifiedDateUtc;

  @Size(max = 35)
  private String lastModifiedBy;
  
  @Size(max = 35)
  private String type;

  private Date effectiveFromUtc;

  private Date effectiveUntilUtc;

  @Size(max = 35)
  private String value;
  
  
  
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

  public String getType() {
    return type;
  }

  public Date getEffectiveFromUtc() {
    return effectiveFromUtc;
  }

  public Date getEffectiveUntilUtc() {
    return effectiveUntilUtc;
  }

  public String getValue() {
    return value;
  }

  void setCreatedDateUtc(Date createdDateUtc) {
    this.createdDateUtc = createdDateUtc;
  }

  void setCreatedBy(String createdBy) {
    this.createdBy = createdBy;
  }

  void setLastModifiedDateUtc(Date lastModifiedDateUtc) {
    this.lastModifiedDateUtc = lastModifiedDateUtc;
  }

  void setLastModifiedBy(String lastModifiedBy) {
    this.lastModifiedBy = lastModifiedBy;
  }

  void setType(String type) {
    this.type = type;
  }

  void setEffectiveFromUtc(Date effectiveFromUtc) {
    this.effectiveFromUtc = effectiveFromUtc;
  }

  void setEffectiveUntilUtc(Date effectiveUntilUtc) {
    this.effectiveUntilUtc = effectiveUntilUtc;
  }

  void setValue(String value) {
    this.value = value;
  }
}
