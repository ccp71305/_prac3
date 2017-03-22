package com.inttra.mercury.model.networkparticipant;

import com.amazonaws.services.dynamodbv2.datamodeling.*;
import com.google.common.base.MoreObjects;
import com.google.common.base.Objects;
import com.inttra.mercury.model.Identifier;

import javax.validation.constraints.Size;
import java.util.Date;


/**
 * NetworkParticipant
 */
@DynamoDBTable(tableName = "NetworkParticipant")
public class NetworkParticipant {

    @DynamoDBHashKey(attributeName = "id")
    private String id;

    @DynamoDBAttribute(attributeName = "type")
    @Size(max = 35)
    private String type;

    @DynamoDBAttribute(attributeName = "globalId")
    @Size(max = 35)
    private String globalId;

    @DynamoDBAttribute(attributeName = "name")
    @Size(max = 70)
    private String name;

    @DynamoDBAttribute(attributeName = "name1")
    @Size(max = 35)
    private String name1;

    @DynamoDBAttribute(attributeName = "name2")
    @Size(max = 35)
    private String name2;

    @DynamoDBAttribute(attributeName = "address")
    private Address address;

    @DynamoDBIgnore
    private Identifier<NetworkParticipantIdentifierType> identifier;

    @DynamoDBAttribute(attributeName = "status")
    @Size(max = 35)
    private String status;

    @DynamoDBAttribute(attributeName = "statusDateUtc")
    private Date statusDateUtc;

    @DynamoDBAttribute(attributeName = "statusBy")
    @Size(max = 35)
    private String statusBy;

    @DynamoDBAttribute(attributeName = "createdDateUtc")
    private Date createdDateUtc;

    @DynamoDBAttribute(attributeName = "createdBy")
    @Size(max = 35)
    private String createdBy;

    @DynamoDBAttribute(attributeName = "lastModifiedDateUtc")
    private Date lastModifiedDateUtc;

    @DynamoDBAttribute(attributeName = "lastModifiedBy")
    @Size(max = 35)
    private String lastModifiedBy;

    @DynamoDBVersionAttribute
    private Long version;

    public String getId() {
        return id;
    }

    public NetworkParticipant setId(String id) {
        this.id = id;
        return this;
    }

    public String getType() {
        return type;
    }

    public NetworkParticipant setType(String type) {
        this.type = type;
        return this;
    }

    public String getGlobalId() {
        return globalId;
    }

    public NetworkParticipant setGlobalId(String globalId) {
        this.globalId = globalId;
        return this;
    }

    public String getName() {
        return name;
    }

    public NetworkParticipant setName(String name) {
        this.name = name;
        return this;
    }

    public String getName1() {
        return name1;
    }

    public NetworkParticipant setName1(String name1) {
        this.name1 = name1;
        return this;
    }

    public String getName2() {
        return name2;
    }

    public NetworkParticipant setName2(String name2) {
        this.name2 = name2;
        return this;
    }

    public String getStatus() {
        return status;
    }

    public NetworkParticipant setStatus(String status) {
        this.status = status;
        return this;
    }

    public Date getStatusDateUtc() {
        return statusDateUtc;
    }

    public NetworkParticipant setStatusDateUtc(Date statusDateUtc) {
        this.statusDateUtc = statusDateUtc;
        return this;
    }

    public Date getCreatedDateUtc() {
        return createdDateUtc;
    }

    public NetworkParticipant setCreatedDateUtc(Date createdDateUtc) {
        this.createdDateUtc = createdDateUtc;
        return this;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public NetworkParticipant setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
        return this;
    }

    public Date getLastModifiedDateUtc() {
        return lastModifiedDateUtc;
    }

    public NetworkParticipant setLastModifiedDateUtc(Date lastModifiedDateUtc) {
        this.lastModifiedDateUtc = lastModifiedDateUtc;
        return this;
    }

    public String getLastModifiedBy() {
        return lastModifiedBy;
    }

    public NetworkParticipant setLastModifiedBy(String lastModifiedBy) {
        this.lastModifiedBy = lastModifiedBy;
        return this;
    }

    public Long getVersion() {
        return version;
    }

    public NetworkParticipant setVersion(Long version) {
        this.version = version;
        return this;
    }

    public Address getAddress() {
        return address;
    }

    public NetworkParticipant setAddress(Address address) {
        this.address = address;
        return this;
    }

    public Identifier<NetworkParticipantIdentifierType> getIdentifier() {
        return identifier;
    }

    public NetworkParticipant setIdentifier(Identifier<NetworkParticipantIdentifierType> identifier) {
        this.identifier = identifier;
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        } else if (!(o instanceof NetworkParticipant)) {
            return false;
        } else {
            NetworkParticipant that = (NetworkParticipant) o;
            return Objects.equal(id, that.id)
                    && Objects.equal(type, that.type)
                    && Objects.equal(globalId, that.globalId)
                    && Objects.equal(name, that.name)
                    && Objects.equal(name1, that.name1)
                    && Objects.equal(name2, that.name2)
                    && Objects.equal(status, that.status)
                    && Objects.equal(statusDateUtc, that.statusDateUtc)
                    && Objects.equal(statusBy, that.statusBy)
                    && Objects.equal(createdDateUtc, that.createdDateUtc)
                    && Objects.equal(createdBy, that.createdBy)
                    && Objects.equal(lastModifiedDateUtc, that.lastModifiedDateUtc)
                    && Objects.equal(lastModifiedBy, that.lastModifiedBy)
                    && Objects.equal(address, that.address)
                    && Objects.equal(identifier, that.identifier)
                    && Objects.equal(version, that.version);
        }
    }

    @Override
    public int hashCode() {
        return Objects
                .hashCode(id, type, globalId, name, name1, name2, status, statusDateUtc, statusBy,
                        createdDateUtc, createdBy, lastModifiedDateUtc, lastModifiedBy, address, identifier,
                        version);
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this)
                .add("id", id)
                .add("type", type)
                .add("globalId", globalId)
                .add("name", name)
                .add("name1", name1)
                .add("name2", name2)
                .add("status", status)
                .add("statusDateUtc", statusDateUtc)
                .add("statusBy", statusBy)
                .add("createdDateUtc", createdDateUtc)
                .add("createdBy", createdBy)
                .add("lastModifiedDateUtc", lastModifiedDateUtc)
                .add("lastModifiedBy", lastModifiedBy)
                .add("address", address)
                .add("identifier", identifier)
                .add("version", version)
                .toString();
    }

    public String getStatusBy() {
        return statusBy;
    }

    public void setStatusBy(String statusBy) {
        this.statusBy = statusBy;
    }
}
