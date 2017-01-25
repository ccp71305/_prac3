package com.inttra.mercury.model.networkparticipant.impl;

import com.inttra.mercury.model.networkparticipant.IIdentifier;
import java.util.Date;
import javax.validation.constraints.Size;


/**
 *
 */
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

  private Identifier() {
  }

  private Identifier(Builder builder) {
    this.createdDateUtc = builder.createdDateUtc;
    this.createdBy = builder.createdBy;
    this.lastModifiedDateUtc = builder.lastModifiedDateUtc;
    this.lastModifiedBy = builder.lastModifiedBy;
    this.type = builder.type;
    this.effectiveFromUtc = builder.effectiveFromUtc;
    this.effectiveUntilUtc = builder.effectiveUntilUtc;
    this.value = builder.value;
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

  public static class Builder {
    private Date createdDateUtc;
    private String createdBy;
    private Date lastModifiedDateUtc;
    private String lastModifiedBy;
    private String type;
    private Date effectiveFromUtc;
    private Date effectiveUntilUtc;
    private String value;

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

    public Builder setType(String type) {
      this.type = type;
      return this;
    }

    public Builder setEffectiveFromUtc(Date effectiveFromUtc) {
      this.effectiveFromUtc = effectiveFromUtc;
      return this;
    }

    public Builder setEffectiveUntilUtc(Date effectiveUntilUtc) {
      this.effectiveUntilUtc = effectiveUntilUtc;
      return this;
    }

    public Builder setValue(String value) {
      this.value = value;
      return this;
    }

    public Identifier build() {
      return new Identifier(this);
    }
  }
}
