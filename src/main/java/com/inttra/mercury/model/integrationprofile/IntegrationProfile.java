package com.inttra.mercury.model.integrationprofile;


import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBVersionAttribute;
import com.google.common.base.MoreObjects;
import com.google.common.base.Objects;

import java.util.Date;
import java.util.List;

@DynamoDBTable(tableName = "IntegrationProfile")
public class IntegrationProfile {
    @DynamoDBHashKey(attributeName = "id")
    private String id;

    @DynamoDBAttribute
    private String networkParticipantReference;

    @DynamoDBAttribute
    private String name;

    @DynamoDBAttribute
    private String associatedSecurityIdentifier;

    @DynamoDBAttribute
    private String associatedSecurityIdentifierType;

    @DynamoDBIgnore
    private List<IntegrationProfileAttribute> integrationProfileAttributes;

    @DynamoDBIgnore
    private List<IntegrationProfileFormat> integrationProfileFormats;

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

    public String getNetworkParticipantReference() {
        return networkParticipantReference;
    }

    public void setNetworkParticipantReference(String networkParticipantReference) {
        this.networkParticipantReference = networkParticipantReference;
    }

    public String getName() {
        return name;
    }

    public IntegrationProfile setName(String name) {
        this.name = name;
        return this;
    }

    public String getAssociatedSecurityIdentifier() {
        return associatedSecurityIdentifier;
    }

    public void setAssociatedSecurityIdentifier(String associatedSecurityIdentifier) {
        this.associatedSecurityIdentifier = associatedSecurityIdentifier;
    }

    public String getAssociatedSecurityIdentifierType() {
        return associatedSecurityIdentifierType;
    }

    public void setAssociatedSecurityIdentifierType(String associatedSecurityIdentifierType) {
        this.associatedSecurityIdentifierType = associatedSecurityIdentifierType;
    }

    public List<IntegrationProfileAttribute> getIntegrationProfileAttributes() {
        return integrationProfileAttributes;
    }

    public void setIntegrationProfileAttributes(List<IntegrationProfileAttribute> integrationProfileAttributes) {
        this.integrationProfileAttributes = integrationProfileAttributes;
    }

    public List<IntegrationProfileFormat> getIntegrationProfileFormats() {
        return integrationProfileFormats;
    }

    public void setIntegrationProfileFormats(List<IntegrationProfileFormat> integrationProfileFormats) {
        this.integrationProfileFormats = integrationProfileFormats;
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

    public Date getLastModifiedByDateUtc() {
        return lastModifiedByDateUtc;
    }

    public void setLastModifiedByDateUtc(Date lastModifiedByDateUtc) {
        this.lastModifiedByDateUtc = lastModifiedByDateUtc;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof IntegrationProfile)) return false;
        IntegrationProfile that = (IntegrationProfile) o;
        return Objects.equal(id, that.id) &&
                Objects.equal(networkParticipantReference, that.networkParticipantReference) &&
                Objects.equal(name, that.name) &&
                Objects.equal(associatedSecurityIdentifier, that.associatedSecurityIdentifier) &&
                Objects.equal(associatedSecurityIdentifierType, that.associatedSecurityIdentifierType) &&
                Objects.equal(integrationProfileAttributes, that.integrationProfileAttributes) &&
                Objects.equal(integrationProfileFormats, that.integrationProfileFormats) &&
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
        return Objects.hashCode(id, networkParticipantReference, name, associatedSecurityIdentifier,
                associatedSecurityIdentifierType, integrationProfileAttributes, integrationProfileFormats, status,
                statusBy, statusDateUtc, createdBy, createdDateUtc, lastModifiedBy, lastModifiedByDateUtc,
                version);
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this)
                .add("id", id)
                .add("networkParticipantReference", networkParticipantReference)
                .add("name", name)
                .add("associatedSecurityIdentifier", associatedSecurityIdentifier)
                .add("associatedSecurityIdentifierType", associatedSecurityIdentifierType)
                .add("integrationProfileAttributes", integrationProfileAttributes)
                .add("integrationProfileFormats", integrationProfileFormats)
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
