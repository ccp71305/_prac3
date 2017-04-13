package com.inttra.mercury.location.model;

import com.google.common.base.Objects;

import javax.validation.constraints.Size;
import java.util.Date;

/**
 * Location Function Object
 */
public class LocationFunction {

    private String id;

    private String functionCode;

    private Date createdDateUtc;

    @Size(max = 35)
    private String createdBy;

    private Date lastModifiedDateUtc;

    @Size(max = 35)
    private String lastModifiedBy;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFunctionCode() {
        return functionCode;
    }

    public void setFunctionCode(String functionCode) {
        this.functionCode = functionCode;
    }

    public Date getCreatedDateUtc() {
        return createdDateUtc;
    }

    public void setCreatedDateUtc(Date createdDateUtc) {
        this.createdDateUtc = createdDateUtc;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public Date getLastModifiedDateUtc() {
        return lastModifiedDateUtc;
    }

    public void setLastModifiedDateUtc(Date lastModifiedDateUtc) {
        this.lastModifiedDateUtc = lastModifiedDateUtc;
    }

    public String getLastModifiedBy() {
        return lastModifiedBy;
    }

    public void setLastModifiedBy(String lastModifiedBy) {
        this.lastModifiedBy = lastModifiedBy;
    }

    //TODO: For consistency, should use Guava's ToStringHelper class.

    @Override
    public String toString() {
        return "LocationFunction{" +
              "id='" + id + '\'' +
              ", functionCode='" + functionCode + '\'' +
              ", createdDateUtc=" + createdDateUtc +
              ", createdBy='" + createdBy + '\'' +
              ", lastModifiedDateUtc=" + lastModifiedDateUtc +
              ", lastModifiedBy='" + lastModifiedBy + '\'' +
              '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        LocationFunction that = (LocationFunction) o;

        if (id != null ? !id.equals(that.id) : that.id != null) return false;
        if (functionCode != null ? !functionCode.equals(that.functionCode) : that.functionCode != null) return false;
        if (createdDateUtc != null ? !createdDateUtc.equals(that.createdDateUtc) : that.createdDateUtc != null)
            return false;
        if (createdBy != null ? !createdBy.equals(that.createdBy) : that.createdBy != null) return false;
        if (lastModifiedDateUtc != null ? !lastModifiedDateUtc.equals(that.lastModifiedDateUtc) : that.lastModifiedDateUtc != null)
            return false;
        return lastModifiedBy != null ? lastModifiedBy.equals(that.lastModifiedBy) : that.lastModifiedBy == null;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id, functionCode, createdDateUtc, createdBy, lastModifiedDateUtc, lastModifiedBy);
    }

}
