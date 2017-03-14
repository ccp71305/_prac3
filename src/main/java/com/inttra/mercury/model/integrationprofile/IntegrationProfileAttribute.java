package com.inttra.mercury.model.integrationprofile;


import com.google.common.base.MoreObjects;
import com.google.common.base.Objects;
import java.util.Date;

public class IntegrationProfileAttribute {
    private String type;
    private String value;
    private Date effectiveFromUtc; //TODO: might have to be removed
    private Date effectiveUntilUtc; //TODO: might have to be removed
    private String createdBy;
    private Date createdDateUtc;
    private String lastModifiedBy;
    private Date lastModifiedDateUtc;


    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof IntegrationProfileAttribute)) {
            return false;
        }
        IntegrationProfileAttribute that = (IntegrationProfileAttribute) o;
        return Objects.equal(type, that.type) &&
              Objects.equal(value, that.value) &&
              Objects.equal(effectiveFromUtc, that.effectiveFromUtc) &&
              Objects.equal(effectiveUntilUtc, that.effectiveUntilUtc) &&
              Objects.equal(createdBy, that.createdBy) &&
              Objects.equal(createdDateUtc, that.createdDateUtc) &&
              Objects.equal(lastModifiedBy, that.lastModifiedBy) &&
              Objects.equal(lastModifiedDateUtc, that.lastModifiedDateUtc);
    }

    @Override
    public int hashCode() {
        return Objects
              .hashCode(type, value, effectiveFromUtc, effectiveUntilUtc, createdBy, createdDateUtc,
                    lastModifiedBy, lastModifiedDateUtc);
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public Date getEffectiveFromUtc() {
        return effectiveFromUtc;
    }

    public void setEffectiveFromUtc(Date effectiveFromUtc) {
        this.effectiveFromUtc = effectiveFromUtc;
    }

    public Date getEffectiveUntilUtc() {
        return effectiveUntilUtc;
    }

    public void setEffectiveUntilUtc(Date effectiveUntilUtc) {
        this.effectiveUntilUtc = effectiveUntilUtc;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public Date getCreatedDateUtc() {
        return createdDateUtc;
    }

    public void setCreatedDateUtc(Date createdDateUtc) {
        this.createdDateUtc = createdDateUtc;
    }

    public String getLastModifiedBy() {
        return lastModifiedBy;
    }

    public void setLastModifiedBy(String lastModifiedBy) {
        this.lastModifiedBy = lastModifiedBy;
    }

    public Date getLastModifiedDateUtc() {
        return lastModifiedDateUtc;
    }

    public void setLastModifiedDateUtc(Date lastModifiedDateUtc) {
        this.lastModifiedDateUtc = lastModifiedDateUtc;
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this)
              .add("type", type)
              .add("value", value)
              .add("effectiveFromUtc", effectiveFromUtc)
              .add("effectiveUntilUtc", effectiveUntilUtc)
              .add("createdBy", createdBy)
              .add("createdDateUtc", createdDateUtc)
              .add("lastModifiedBy", lastModifiedBy)
              .add("lastModifiedDateUtc", lastModifiedDateUtc)
              .toString();
    }
}
