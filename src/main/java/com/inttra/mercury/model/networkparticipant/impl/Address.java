package com.inttra.mercury.model.networkparticipant.impl;

import com.google.common.base.Objects;
import com.inttra.mercury.model.networkparticipant.IAddress;
import java.util.Date;
import javax.validation.constraints.Size;


/**
 *
 */
public class Address implements IAddress {
  private final Date createdDateUtc;

  @Size(max = 35)
  private final String createdBy;

  private final Date lastModifiedDateUtc;

  @Size(max = 35)
  private final String lastModifiedBy;

  @Size(max = 35)
  private final String type;

  @Size(max = 35)
  private final String street1;

  @Size(max = 35)
  private final String street2;

  @Size(max = 35)
  private final String street3;

  @Size(max = 35)
  private final String street4;

  @Size(max = 35)
  private final String city;

  @Size(max = 35)
  private final String subdivision;

  @Size(max = 35)
  private final String country;

  private final String latitude;

  private final String longitude;

  @Size(max = 35)
  private final String geoLocationId;

  @Size(max = 256)
  private final String url;

  private Address(Builder builder) {
    this.createdDateUtc = builder.createdDateUtc;
    this.createdBy = builder.createdBy;
    this.lastModifiedDateUtc = builder.lastModifiedDateUtc;
    this.lastModifiedBy = builder.lastModifiedBy;
    this.type = builder.type;
    this.street1 = builder.street1;
    this.street2 = builder.street2;
    this.street3 = builder.street3;
    this.street4 = builder.street4;
    this.city = builder.city;
    this.subdivision = builder.subdivision;
    this.country = builder.country;
    this.latitude = builder.latitude;
    this.longitude = builder.longitude;
    this.geoLocationId = builder.geoLocationId;
    this.url = builder.url;
  }
  
  public Date getCreatedDateUtc() {
    return createdDateUtc;
  }

  public String getCreatedBy() {
    return createdBy;
  }

  public Date getLastModifiedDateUtc() {
    return lastModifiedDateUtc;
  }

  public String getLastModifiedBy() {
    return lastModifiedBy;
  }

  public String getType() {
    return type;
  }

  public String getStreet1() {
    return street1;
  }

  public String getStreet2() {
    return street2;
  }

  public String getStreet3() {
    return street3;
  }

  public String getStreet4() {
    return street4;
  }

  public String getCity() {
    return city;
  }

  public String getSubdivision() {
    return subdivision;
  }

  public String getCountry() {
    return country;
  }

  public String getLatitude() {
    return latitude;
  }

  public String getLongitude() {
    return longitude;
  }

  public String getGeoLocationId() {
    return geoLocationId;
  }

  public String getUrl() {
    return url;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Address address = (Address) o;
    return Objects.equal(createdDateUtc, address.createdDateUtc) &&
        Objects.equal(createdBy, address.createdBy) &&
        Objects.equal(lastModifiedDateUtc, address.lastModifiedDateUtc) &&
        Objects.equal(lastModifiedBy, address.lastModifiedBy) &&
        Objects.equal(type, address.type) &&
        Objects.equal(street1, address.street1) &&
        Objects.equal(street2, address.street2) &&
        Objects.equal(street3, address.street3) &&
        Objects.equal(street4, address.street4) &&
        Objects.equal(city, address.city) &&
        Objects.equal(subdivision, address.subdivision) &&
        Objects.equal(country, address.country) &&
        Objects.equal(latitude, address.latitude) &&
        Objects.equal(longitude, address.longitude) &&
        Objects.equal(geoLocationId, address.geoLocationId) &&
        Objects.equal(url, address.url);
  }

  @Override
  public int hashCode() {
    return Objects
        .hashCode(createdDateUtc, createdBy, lastModifiedDateUtc, lastModifiedBy, type, street1,
            street2, street3, street4, city, subdivision, country, latitude, longitude,
            geoLocationId,
            url);
  }

  public static class Builder {
    private Date createdDateUtc;
    private String createdBy;
    private Date lastModifiedDateUtc;
    private String lastModifiedBy;
    private String type;
    private String street1;
    private String street2;
    private String street3;
    private String street4;
    private String city;
    private String subdivision;
    private String country;
    private String latitude;
    private String longitude;
    private String geoLocationId;
    private String url;

    public Builder setCreatedBy(String createdBy) {
      this.createdBy = createdBy;
      return this;
    }

    public Builder setCreatedDateUtc(Date createdDateUtc) {
      this.createdDateUtc = createdDateUtc;
      return this;
    }

    public Builder setLastModifiedDateUtc(Date lastModifiedDateUtc) {
      this.lastModifiedDateUtc = lastModifiedDateUtc;
      return this;
    }

    public Builder setLastModifiedBy(String lastModifiedBy) {
      this.lastModifiedBy = lastModifiedBy;
      return this;
    }

    public Builder setType(String type) {
      this.type = type;
      return this;
    }

    public Builder setStreet1(String street1) {
      this.street1 = street1;
      return this;
    }

    public Builder setStreet2(String street2) {
      this.street2 = street2;
      return this;
    }

    public Builder setStreet3(String street3) {
      this.street3 = street3;
      return this;
    }

    public Builder setStreet4(String street4) {
      this.street4 = street4;
      return this;
    }

    public Builder setCity(String city) {
      this.city = city;
      return this;
    }

    public Builder setSubdivision(String subdivision) {
      this.subdivision = subdivision;
      return this;
    }

    public Builder setCountry(String country) {
      this.country = country;
      return this;
    }

    public Builder setLatitude(String latitude) {
      this.latitude = latitude;
      return this;
    }

    public Builder setLongitude(String longitude) {
      this.longitude = longitude;
      return this;
    }

    public Builder setGeoLocationId(String geoLocationId) {
      this.geoLocationId = geoLocationId;
      return this;
    }

    public Builder setUrl(String url) {
      this.url = url;
      return this;
    }
    
    public Address build() {
      return new Address(this);
    }
  }
}
