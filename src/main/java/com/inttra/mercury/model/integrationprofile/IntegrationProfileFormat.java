package com.inttra.mercury.model.integrationprofile;


import com.google.common.base.MoreObjects;
import com.google.common.base.Objects;
import java.util.Date;
import java.util.List;

public class IntegrationProfileFormat {
    private String format; // TODO: Can this be an enum?
    private String map;
    private boolean active; // TODO: Should this be an enum, too?
    private String createdBy;
    private Date createdDateUtc;
    private String lastModifiedBy;
    private Date lastModifiedDateUtc;
    private List<IntegrationProfileFormatAttribute> integrationProfileFormatAttributes;
    private String status;
    private String statusBy;
    private Date statusDateUtc;

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }

    public String getMap() {
        return map;
    }

    public void setMap(String map) {
        this.map = map;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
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

    public List<IntegrationProfileFormatAttribute> getIntegrationProfileFormatAttributes() {
        return integrationProfileFormatAttributes;
    }

    public void setIntegrationProfileFormatAttributes(
          List<IntegrationProfileFormatAttribute> integrationProfileFormatAttributes) {
        this.integrationProfileFormatAttributes = integrationProfileFormatAttributes;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStatusBy() {
        return statusBy;
    }

    public void setStatusBy(String statusBy) {
        this.statusBy = statusBy;
    }

    public Date getStatusDateUtc() {
        return statusDateUtc;
    }

    public void setStatusDateUtc(Date statusDateUtc) {
        this.statusDateUtc = statusDateUtc;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof IntegrationProfileFormat)) {
            return false;
        }
        IntegrationProfileFormat that = (IntegrationProfileFormat) o;
        return active == that.active &&
              Objects.equal(format, that.format) &&
              Objects.equal(map, that.map) &&
              Objects.equal(createdBy, that.createdBy) &&
              Objects.equal(createdDateUtc, that.createdDateUtc) &&
              Objects.equal(lastModifiedBy, that.lastModifiedBy) &&
              Objects.equal(lastModifiedDateUtc, that.lastModifiedDateUtc) &&
              Objects
                    .equal(integrationProfileFormatAttributes,
                          that.integrationProfileFormatAttributes)
              &&
              Objects.equal(status, that.status) &&
              Objects.equal(statusBy, that.statusBy) &&
              Objects.equal(statusDateUtc, that.statusDateUtc);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(format, map, active, createdBy, createdDateUtc, lastModifiedBy,
              lastModifiedDateUtc, integrationProfileFormatAttributes, status, statusBy,
              statusDateUtc);
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this)
              .add("format", format)
              .add("map", map)
              .add("active", active)
              .add("createdBy", createdBy)
              .add("createdDateUtc", createdDateUtc)
              .add("lastModifiedBy", lastModifiedBy)
              .add("lastModifiedDateUtc", lastModifiedDateUtc)
              .add("integrationProfileFormatAttributes", integrationProfileFormatAttributes)
              .add("status", status)
              .add("statusBy", statusBy)
              .add("statusDateUtc", statusDateUtc)
              .toString();
    }
}
