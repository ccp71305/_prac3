package com.inttra.mercury.model;

import com.google.common.base.Objects;

import javax.validation.constraints.Size;
import java.util.Date;

public class FunctionOrAka {

    private String value;

    private boolean active;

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

    public boolean isActive() {
        return active;
    }

    public FunctionOrAka setActive(boolean active) {
        this.active = active;
        return this;
    }

    public String getValue() {
        return value;
    }

    public FunctionOrAka setValue(String value) {
        this.value = value;
        return this;
    }

    public String getStatus() {
        return status;
    }

    public FunctionOrAka setStatus(String status) {
        this.status = status;
        return this;
    }

    public Date getStatusDateUtc() {
        return statusDateUtc;
    }

    public FunctionOrAka setStatusDateUtc(Date statusDateUtc) {
        this.statusDateUtc = statusDateUtc;
        return this;
    }

    public String getStatusBy() {
        return statusBy;
    }

    public FunctionOrAka setStatusBy(String statusBy) {
        this.statusBy = statusBy;
        return this;
    }

    public Date getCreatedDateUtc() {
        return createdDateUtc;
    }

    public FunctionOrAka setCreatedDateUtc(Date createdDateUtc) {
        this.createdDateUtc = createdDateUtc;
        return this;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public FunctionOrAka setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
        return this;
    }

    public Date getLastModifiedDateUtc() {
        return lastModifiedDateUtc;
    }

    public FunctionOrAka setLastModifiedDateUtc(Date lastModifiedDateUtc) {
        this.lastModifiedDateUtc = lastModifiedDateUtc;
        return this;
    }

    public String getLastModifiedBy() {
        return lastModifiedBy;
    }

    public FunctionOrAka setLastModifiedBy(String lastModifiedBy) {
        this.lastModifiedBy = lastModifiedBy;
        return this;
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
                    && Objects.equal(value, that.value);
        }
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(status, statusDateUtc, statusBy, createdDateUtc, createdBy,
                lastModifiedDateUtc, lastModifiedBy, value, active);
    }

    @Override
    public String toString() {
        return "FunctionOrAka{"
                + "status='" + status + '\''
                + ", statusDateUtc=" + statusDateUtc
                + ", statusBy='" + statusBy + '\''
                + ", createdDateUtc=" + createdDateUtc
                + ", createdBy='" + createdBy + '\''
                + ", lastModifiedDateUtc=" + lastModifiedDateUtc
                + ", lastModifiedBy='" + lastModifiedBy + '\''
                + ", value='" + value + '\''
                + ", active=" + active
                + '}';
    }
}
