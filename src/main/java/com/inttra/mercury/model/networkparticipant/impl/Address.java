package com.inttra.mercury.model.networkparticipant.impl;

import com.inttra.mercury.model.networkparticipant.IAddress;
import java.util.Date;
import javax.validation.constraints.Size;


public class Address implements IAddress {
  private Date createdDateUtc;

  @Size(max = 35)
  private String createdBy;

  private Date lastModifiedDateUtc;

  @Size(max = 35)
  private String lastModifiedBy;

  @Size(max = 35)
  private String type;

  @Size(max = 35)
  private String street1;

  @Size(max = 35)
  private String street2;

  @Size(max = 35)
  private String street3;

  @Size(max = 35)
  private String street4;

  @Size(max = 35)
  private String city;

  @Size(max = 35)
  private String subdivision;

  @Size(max = 35)
  private String country;

  private String latitude;

  private String longitude;

  @Size(max = 35)
  private String geoLocationId;

  @Size(max = 256)
  private String url;
  
  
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

  public void setCreatedBy(String createdBy) {
    this.createdBy = createdBy;
  }

  public void setLastModifiedDateUtc(Date lastModifiedDateUtc) {
    this.lastModifiedDateUtc = lastModifiedDateUtc;
  }

  public void setLastModifiedBy(String lastModifiedBy) {
    this.lastModifiedBy = lastModifiedBy;
  }

  public void setType(String type) {
    this.type = type;
  }

  public void setStreet1(String street1) {
    this.street1 = street1;
  }

  public void setStreet2(String street2) {
    this.street2 = street2;
  }

  public void setStreet3(String street3) {
    this.street3 = street3;
  }

  public void setStreet4(String street4) {
    this.street4 = street4;
  }

  public void setCity(String city) {
    this.city = city;
  }

  public void setSubdivision(String subdivision) {
    this.subdivision = subdivision;
  }

  public void setCountry(String country) {
    this.country = country;
  }

  public void setLatitude(String latitude) {
    this.latitude = latitude;
  }

  public void setLongitude(String longitude) {
    this.longitude = longitude;
  }

  public void setGeoLocationId(String geoLocationId) {
    this.geoLocationId = geoLocationId;
  }

  public void setUrl(String url) {
    this.url = url;
  }
}
