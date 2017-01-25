package com.inttra.mercury.model.networkparticipant.impl;

import static org.junit.Assert.assertEquals;

import java.util.GregorianCalendar;
import org.junit.Test;

public class AddressTest {

  @Test
  public void testAddressConstruction() throws Exception {
    final Address testAddress = new Address.Builder()
    .setCreatedDateUtc(new GregorianCalendar(1967, 11, 29).getTime())
    .setCreatedBy("Created By")
    .setLastModifiedDateUtc(new GregorianCalendar(2017, 11, 29).getTime())
    .setLastModifiedBy("Modified By")
    .setType("My Type")
    .setStreet1("Desire")
    .setStreet2("Where you live")
    .setStreet3("Sesame")
    .setStreet4("Mean")
    .setCity("Parsippany")
    .setSubdivision("Long")
    .setCountry("For Old Men")
    .setLatitude("Dell")
    .setLongitude("Not Dell")
    .setGeoLocationId("It's a GEO!")
    .setUrl("http://www.jeffreygetzin.com")
    .build();

    assertEquals("http://www.jeffreygetzin.com", testAddress.getUrl());
    assertEquals("It's a GEO!", testAddress.getGeoLocationId());
    assertEquals("Not Dell", testAddress.getLongitude());
    assertEquals("Dell", testAddress.getLatitude());
    assertEquals("For Old Men", testAddress.getCountry());
    assertEquals("Long", testAddress.getSubdivision());
    assertEquals("Parsippany", testAddress.getCity());
    assertEquals("Mean", testAddress.getStreet4());
    assertEquals("Sesame", testAddress.getStreet3());
    assertEquals("Where you live", testAddress.getStreet2());
    assertEquals("Desire", testAddress.getStreet1());
    assertEquals("My Type", testAddress.getType());
    assertEquals("Modified By", testAddress.getLastModifiedBy());
    assertEquals(new GregorianCalendar(2017, 11, 29).getTime(), testAddress.getLastModifiedDateUtc());
    assertEquals("Created By", testAddress.getCreatedBy());
    assertEquals(new GregorianCalendar(1967, 11, 29).getTime(), testAddress.getCreatedDateUtc());
  }
}