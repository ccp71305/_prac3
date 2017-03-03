package com.inttra.mercury.model.networkparticipant;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.document.Item;
import com.google.common.base.MoreObjects;
import com.google.common.base.Objects;

import javax.validation.constraints.Size;
import java.util.Date;


/**
 * Represents Address of a Network Participant
 */
@DynamoDBDocument
public class Address {

    @DynamoDBAttribute(attributeName = "id")
    private String id;

    @DynamoDBAttribute(attributeName = "type")
    @Size(max = 35)
    private String type;

    @DynamoDBAttribute(attributeName = "street1")
    @Size(max = 35)
    private String street1;

    @DynamoDBAttribute(attributeName = "street2")
    @Size(max = 35)
    private String street2;

    @DynamoDBAttribute(attributeName = "street3")
    @Size(max = 35)
    private String street3;

    @DynamoDBAttribute(attributeName = "street4")
    @Size(max = 35)
    private String street4;

    @DynamoDBAttribute(attributeName = "city")
    @Size(max = 35)
    private String city;

    @DynamoDBAttribute(attributeName = "subdivision")
    @Size(max = 35)
    private String subdivision;

    @DynamoDBAttribute(attributeName = "country")
    @Size(max = 35)
    private String country;

    @DynamoDBAttribute(attributeName = "latitude")
    private String latitude;

    @DynamoDBAttribute(attributeName = "longitude")
    private String longitude;

    @DynamoDBAttribute(attributeName = "geoLocationId")
    @Size(max = 35)
    private String geoLocationId;

    @DynamoDBAttribute(attributeName = "url")
    @Size(max = 256)
    private String url;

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

    public String getId() {
        return id;
    }

    public Address setId(String id) {
        this.id = id;
        return this;
    }

    public Date getCreatedDateUtc() {
        return createdDateUtc;
    }

    public Address setCreatedDateUtc(Date createdDateUtc) {
        this.createdDateUtc = createdDateUtc;
        return this;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public Address setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
        return this;
    }

    public Date getLastModifiedDateUtc() {
        return lastModifiedDateUtc;
    }

    public Address setLastModifiedDateUtc(Date lastModifiedDateUtc) {
        this.lastModifiedDateUtc = lastModifiedDateUtc;
        return this;
    }

    public String getLastModifiedBy() {
        return lastModifiedBy;
    }

    public Address setLastModifiedBy(String lastModifiedBy) {
        this.lastModifiedBy = lastModifiedBy;
        return this;
    }

    public String getType() {
        return type;
    }

    public Address setType(String type) {
        this.type = type;
        return this;
    }

    public String getStreet1() {
        return street1;
    }

    public Address setStreet1(String street1) {
        this.street1 = street1;
        return this;
    }

    public String getStreet2() {
        return street2;
    }

    public Address setStreet2(String street2) {
        this.street2 = street2;
        return this;
    }

    public String getStreet3() {
        return street3;
    }

    public Address setStreet3(String street3) {
        this.street3 = street3;
        return this;
    }

    public String getStreet4() {
        return street4;
    }

    public Address setStreet4(String street4) {
        this.street4 = street4;
        return this;
    }

    public String getCity() {
        return city;
    }

    public Address setCity(String city) {
        this.city = city;
        return this;
    }

    public String getSubdivision() {
        return subdivision;
    }

    public Address setSubdivision(String subdivision) {
        this.subdivision = subdivision;
        return this;
    }

    public String getCountry() {
        return country;
    }

    public Address setCountry(String country) {
        this.country = country;
        return this;
    }

    public String getLatitude() {
        return latitude;
    }

    public Address setLatitude(String latitude) {
        this.latitude = latitude;
        return this;
    }

    public String getLongitude() {
        return longitude;
    }

    public Address setLongitude(String longitude) {
        this.longitude = longitude;
        return this;
    }

    public String getGeoLocationId() {
        return geoLocationId;
    }

    public Address setGeoLocationId(String geoLocationId) {
        this.geoLocationId = geoLocationId;
        return this;
    }

    public String getUrl() {
        return url;
    }

    public Address setUrl(String url) {
        this.url = url;
        return this;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        } else if (!(o instanceof Address)) {
            return false;
        } else {
            Address address = (Address) o;
            return Objects.equal(createdDateUtc, address.createdDateUtc)
                    && Objects.equal(createdBy, address.createdBy)
                    && Objects.equal(lastModifiedDateUtc, address.lastModifiedDateUtc)
                    && Objects.equal(lastModifiedBy, address.lastModifiedBy)
                    && Objects.equal(type, address.type)
                    && Objects.equal(street1, address.street1)
                    && Objects.equal(street2, address.street2)
                    && Objects.equal(street3, address.street3)
                    && Objects.equal(street4, address.street4)
                    && Objects.equal(city, address.city)
                    && Objects.equal(subdivision, address.subdivision)
                    && Objects.equal(country, address.country)
                    && Objects.equal(latitude, address.latitude)
                    && Objects.equal(longitude, address.longitude)
                    && Objects.equal(geoLocationId, address.geoLocationId)
                    && Objects.equal(url, address.url);
        }
    }

    @Override
    public int hashCode() {
        return Objects
                .hashCode(createdDateUtc, createdBy, lastModifiedDateUtc, lastModifiedBy, type, street1,
                        street2, street3, street4, city, subdivision, country, latitude, longitude,
                        geoLocationId, url);
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this)
                .add("createdDateUtc", createdDateUtc)
                .add("createdBy", createdBy)
                .add("lastModifiedDateUtc", lastModifiedDateUtc)
                .add("lastModifiedBy", lastModifiedBy)
                .add("type", type)
                .add("street1", street1)
                .add("street2", street2)
                .add("street3", street3)
                .add("street4", street4)
                .add("city", city)
                .add("subdivision", subdivision)
                .add("country", country)
                .add("latitude", latitude)
                .add("longitude", longitude)
                .add("geoLocationId", geoLocationId)
                .add("url", url)
                .toString();
    }

    public Item buildItem() {
        return new Item()
                .withString("createdDateUtc", this.createdDateUtc.toString())
                .withString("createdBy", this.createdBy)
                .withString("lastModifiedDateUtc", this.lastModifiedDateUtc.toString())
                .withString("lastModifiedBy", this.lastModifiedBy)
                .withString("type", this.type)
                .withString("street1", this.street1)
                .withString("street2", this.street2)
                .withString("street3", this.street3)
                .withString("street4", this.street4)
                .withString("city", this.city)
                .withString("subdivision", this.subdivision)
                .withString("country", this.country)
                .withString("latitude", this.latitude)
                .withString("longitude", this.longitude)
                .withString("geoLocationId", this.geoLocationId)
                .withString("url", this.url);
    }
}
