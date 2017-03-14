package com.inttra.mercury.model.integrationprofile;


import com.amazonaws.services.dynamodbv2.datamodeling.*;
import com.google.common.base.MoreObjects;
import com.google.common.base.Objects;

import java.util.Date;
import java.util.List;

/**
 * Change Log:
 * Removed associatedSecurityIdentifier & Type as discussed with Albert (elements sunset)
 * Removed integrationProfileFormats as well - discussed with Albert -
 * Formats and Profile is going to be mutually exclusive lookup requests
 * Added Integration Protocol related elements
 */
@DynamoDBTable(tableName = "IntegrationProfile")
public class IntegrationProfile {
    @DynamoDBHashKey(attributeName = "id")
    private String id;

    @DynamoDBAttribute
    private String networkParticipantReference;

    @DynamoDBAttribute
    private String name;

    @DynamoDBAttribute
    private String integrationProtocolID;

    @DynamoDBAttribute
    private String integrationProtocolCode;

    @DynamoDBAttribute
    private String integrationProtocolActive;

    @DynamoDBIgnore
    private List<IntegrationProfileAttribute> integrationProfileAttributes;

    @DynamoDBAttribute
    private String status;

    @DynamoDBAttribute
    private String statusBy;

    @DynamoDBAttribute
    private Date statusDateUtc;

    @DynamoDBAttribute
    private String createdBy;

    @DynamoDBAttribute
    private Date createdDateUtc;

    @DynamoDBAttribute
    private String lastModifiedBy;

    @DynamoDBAttribute
    private Date lastModifiedByDateUtc;

    @DynamoDBVersionAttribute
    private Long version;

    public String getId() {
        return id;
    }

    public IntegrationProfile setId(String id) {
        this.id = id;
        return this;
    }

    public String getIntegrationProtocolID() {
        return integrationProtocolID;
    }

    public IntegrationProfile setIntegrationProtocolID(String integrationProtocolID) {
        this.integrationProtocolID = integrationProtocolID;
        return this;
    }

    public String getIntegrationProtocolCode() {
        return integrationProtocolCode;
    }

    public IntegrationProfile setIntegrationProtocolCode(String integrationProtocolCode) {
        this.integrationProtocolCode = integrationProtocolCode;
        return this;
    }

    public String getIntegrationProtocolActive() {
        return integrationProtocolActive;
    }

    public IntegrationProfile setIntegrationProtocolActive(String integrationProtocolActive) {
        this.integrationProtocolActive = integrationProtocolActive;
        return this;
    }

    public String getNetworkParticipantReference() {
        return networkParticipantReference;
    }

    public IntegrationProfile setNetworkParticipantReference(String networkParticipantReference) {
        this.networkParticipantReference = networkParticipantReference;
        return this;
    }

    public String getName() {
        return name;
    }

    public IntegrationProfile setName(String name) {
        this.name = name;
        return this;
    }

    public List<IntegrationProfileAttribute> getIntegrationProfileAttributes() {
        return integrationProfileAttributes;
    }

    public IntegrationProfile setIntegrationProfileAttributes(List<IntegrationProfileAttribute> integrationProfileAttributes) {
        this.integrationProfileAttributes = integrationProfileAttributes;
        return this;
    }

    public String getStatus() {
        return status;
    }

    public IntegrationProfile setStatus(String status) {
        this.status = status;
        return this;
    }

    public String getStatusBy() {
        return statusBy;
    }

    public IntegrationProfile setStatusBy(String statusBy) {
        this.statusBy = statusBy;
        return this;
    }

    public Date getStatusDateUtc() {
        return statusDateUtc;
    }

    public IntegrationProfile setStatusDateUtc(Date statusDateUtc) {
        this.statusDateUtc = statusDateUtc;
        return this;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public IntegrationProfile setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
        return this;
    }

    public Date getCreatedDateUtc() {
        return createdDateUtc;
    }

    public IntegrationProfile setCreatedDateUtc(Date createdDateUtc) {
        this.createdDateUtc = createdDateUtc;
        return this;
    }

    public String getLastModifiedBy() {
        return lastModifiedBy;
    }

    public IntegrationProfile setLastModifiedBy(String lastModifiedBy) {
        this.lastModifiedBy = lastModifiedBy;
        return this;
    }

    public Date getLastModifiedByDateUtc() {
        return lastModifiedByDateUtc;
    }

    public IntegrationProfile setLastModifiedByDateUtc(Date lastModifiedByDateUtc) {
        this.lastModifiedByDateUtc = lastModifiedByDateUtc;
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof IntegrationProfile)) return false;
        IntegrationProfile that = (IntegrationProfile) o;
        return Objects.equal(id, that.id) &&
                Objects.equal(networkParticipantReference, that.networkParticipantReference) &&
                Objects.equal(name, that.name) &&
                Objects.equal(integrationProtocolID, that.integrationProtocolID) &&
                Objects.equal(integrationProtocolCode, that.integrationProtocolCode) &&
                Objects.equal(integrationProtocolActive, that.integrationProtocolActive) &&
                Objects.equal(integrationProfileAttributes, that.integrationProfileAttributes) &&
                Objects.equal(status, that.status) &&
                Objects.equal(statusBy, that.statusBy) &&
                Objects.equal(statusDateUtc, that.statusDateUtc) &&
                Objects.equal(createdBy, that.createdBy) &&
                Objects.equal(createdDateUtc, that.createdDateUtc) &&
                Objects.equal(lastModifiedBy, that.lastModifiedBy) &&
                Objects.equal(lastModifiedByDateUtc, that.lastModifiedByDateUtc) &&
                Objects.equal(version, that.version);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id, networkParticipantReference, name, integrationProtocolID,
                integrationProtocolCode, integrationProfileAttributes, integrationProtocolActive, status,
                statusBy, statusDateUtc, createdBy, createdDateUtc, lastModifiedBy, lastModifiedByDateUtc,
                version);
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this)
                .add("id", id)
                .add("networkParticipantReference", networkParticipantReference)
                .add("name", name)
                .add("integrationProtocolID", integrationProtocolID)
                .add("integrationProtocolCode", integrationProtocolCode)
                .add("integrationProfileAttributes", integrationProfileAttributes)
                .add("integrationProtocolActive", integrationProtocolActive)
                .add("status", status)
                .add("statusBy", statusBy)
                .add("statusDateUtc", statusDateUtc)
                .add("createdBy", createdBy)
                .add("createdDateUtc", createdDateUtc)
                .add("lastModifiedBy", lastModifiedBy)
                .add("lastModifiedByDateUtc", lastModifiedByDateUtc)
                .add("version", version)
                .toString();
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}
