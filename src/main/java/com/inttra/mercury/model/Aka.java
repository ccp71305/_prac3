package com.inttra.mercury.model;

import com.google.common.base.Objects;

import javax.validation.constraints.Size;
import java.util.Date;

public class Aka {

    private String id;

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

    public String getId() {
        return id;
    }

    public Aka setId(String id) {
        this.id = id;
        return this;
    }

    public boolean isActive() {
        return active;
    }

    public Aka setActive(boolean active) {
        this.active = active;
        return this;
    }

    public String getValue() {
        return value;
    }

    public Aka setValue(String value) {
        this.value = value;
        return this;
    }

    public String getStatus() {
        return status;
    }

    public Aka setStatus(String status) {
        this.status = status;
        return this;
    }

    public Date getStatusDateUtc() {
        return statusDateUtc;
    }

    public Aka setStatusDateUtc(Date statusDateUtc) {
        this.statusDateUtc = statusDateUtc;
        return this;
    }

    public String getStatusBy() {
        return statusBy;
    }

    public Aka setStatusBy(String statusBy) {
        this.statusBy = statusBy;
        return this;
    }

    public Date getCreatedDateUtc() {
        return createdDateUtc;
    }

    public Aka setCreatedDateUtc(Date createdDateUtc) {
        this.createdDateUtc = createdDateUtc;
        return this;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public Aka setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
        return this;
    }

    public Date getLastModifiedDateUtc() {
        return lastModifiedDateUtc;
    }

    public Aka setLastModifiedDateUtc(Date lastModifiedDateUtc) {
        this.lastModifiedDateUtc = lastModifiedDateUtc;
        return this;
    }

    public String getLastModifiedBy() {
        return lastModifiedBy;
    }

    public Aka setLastModifiedBy(String lastModifiedBy) {
        this.lastModifiedBy = lastModifiedBy;
        return this;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        } else if (!(o instanceof Aka)) {
            return false;
        } else {
            final Aka that = (Aka) o;
            return active == that.active
                    && Objects.equal(id, that.id)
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
        return Objects.hashCode(id, status, statusDateUtc, statusBy, createdDateUtc, createdBy,
                lastModifiedDateUtc, lastModifiedBy, value, active);
    }

    @Override
    public String toString() {
        return "Aka{"
              + "id='" + id + '\''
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
