package com.inttra.mercury.model;

import com.google.common.base.MoreObjects;
import com.google.common.base.Objects;

import javax.validation.constraints.Size;
import java.util.Date;

public class Identifier<T extends Enum<T>> {

    private String id;

    private T type;

    private String value;

    private Date effectiveFromUtc;

    private Date effectiveUntilUtc;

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

    public Identifier<T> setId(String id) {
        this.id = id;
        return this;
    }

    public Date getEffectiveFromUtc() {
        return effectiveFromUtc;
    }

    public Identifier<T> setEffectiveFromUtc(Date effectiveFromUtc) {
        this.effectiveFromUtc = effectiveFromUtc;
        return this;
    }

    public Date getEffectiveUntilUtc() {
        return effectiveUntilUtc;
    }

    public Identifier<T> setEffectiveUntilUtc(Date effectiveUntilUtc) {
        this.effectiveUntilUtc = effectiveUntilUtc;
        return this;
    }

    public T getType() {
        return type;
    }

    public Identifier<T> setType(T type) {
        this.type = type;
        return this;
    }

    public String getValue() {
        return value;
    }

    public Identifier<T> setValue(String value) {
        this.value = value;
        return this;
    }

    public String getStatus() {
        return status;
    }

    public Identifier<T> setStatus(String status) {
        this.status = status;
        return this;
    }

    public Date getStatusDateUtc() {
        return statusDateUtc;
    }

    public Identifier<T> setStatusDateUtc(Date statusDateUtc) {
        this.statusDateUtc = statusDateUtc;
        return this;
    }

    public String getStatusBy() {
        return statusBy;
    }

    public Identifier<T> setStatusBy(String statusBy) {
        this.statusBy = statusBy;
        return this;
    }

    public Date getCreatedDateUtc() {
        return createdDateUtc;
    }

    public Identifier<T> setCreatedDateUtc(Date createdDateUtc) {
        this.createdDateUtc = createdDateUtc;
        return this;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public Identifier<T> setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
        return this;
    }

    public Date getLastModifiedDateUtc() {
        return lastModifiedDateUtc;
    }

    public Identifier<T> setLastModifiedDateUtc(Date lastModifiedDateUtc) {
        this.lastModifiedDateUtc = lastModifiedDateUtc;
        return this;
    }

    public String getLastModifiedBy() {
        return lastModifiedBy;
    }

    public Identifier<T> setLastModifiedBy(String lastModifiedBy) {
        this.lastModifiedBy = lastModifiedBy;
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        } else if (!(o instanceof Identifier)) {
            return false;
        } else {
            final Identifier<?> that = (Identifier<?>) o;
            return Objects.equal(status, that.status)
                    && Objects.equal(statusDateUtc, that.statusDateUtc)
                    && Objects.equal(statusBy, that.statusBy)
                    && Objects.equal(createdDateUtc, that.createdDateUtc)
                    && Objects.equal(createdBy, that.createdBy)
                    && Objects.equal(lastModifiedDateUtc, that.lastModifiedDateUtc)
                    && Objects.equal(lastModifiedBy, that.lastModifiedBy)
                    && Objects.equal(type, that.type)
                    && Objects.equal(value, that.value)
                    && Objects.equal(effectiveFromUtc, that.effectiveFromUtc)
                    && Objects.equal(effectiveUntilUtc, that.effectiveUntilUtc);
        }
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(status, statusDateUtc, statusBy, createdDateUtc, createdBy,
                lastModifiedDateUtc, lastModifiedBy, type, value, effectiveFromUtc, effectiveUntilUtc);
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
                .add("type", type)
                .add("value", value)
                .add("effectiveFromUtc", effectiveFromUtc)
                .add("effectiveFromUtc", effectiveFromUtc)
                .toString();
    }

}
