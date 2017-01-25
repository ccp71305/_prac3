package com.inttra.mercury.model.networkparticipant;

import javax.validation.constraints.Size;

/**
 *
 */
public interface IAddress extends IHasTimestamps {

  @Size(max = 35)
  String getType();

  @Size(max = 35)
  String getStreet1();

  @Size(max = 35)
  String getStreet2();

  @Size(max = 35)
  String getStreet3();

  @Size(max = 35)
  String getStreet4();

  @Size(max = 35)
  String getCity();

  @Size(max = 35)
  String getSubdivision();

  @Size(max = 35)
  String getCountry();

  String getLatitude();

  String getLongitude();

  @Size(max = 35)
  String getGeoLocationId();

  @Size(max = 256)
  String getUrl();
}
