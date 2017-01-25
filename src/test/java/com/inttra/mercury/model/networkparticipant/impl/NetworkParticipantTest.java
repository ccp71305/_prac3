package com.inttra.mercury.model.networkparticipant.impl;

import static org.junit.Assert.assertEquals;

import com.inttra.mercury.model.networkparticipant.INetworkParticipant;
import java.util.GregorianCalendar;
import java.util.UUID;
import org.junit.Test;

public class NetworkParticipantTest {

  @Test
  public void testNetworkParticipantBuilding() throws Exception {
    final INetworkParticipant instance = new NetworkParticipant.Builder()
        .setId(UUID.fromString("9705c61e-6152-46f0-9904-f2d05d1ad866"))
        .setType("Type 1")
        .setGlobalId("Globe Theater")
        .setName("Name")
        .setName1("Name 1")
        .setName2("Name 2")
        .setStatus("Status")
        .setStatusDateUtc(new GregorianCalendar(1967, 11, 29).getTime())
        .setCreatedDateUtc(new GregorianCalendar(2017, 11, 29).getTime())
        .setCreatedBy("Created By")
        .setLastModifiedDateUtc(new GregorianCalendar(2027, 11, 29).getTime())
        .setLastModifiedBy("Modified By")
        .setAddress(new Address.Builder().setStreet1("1313 Mockingbird Lane").build())
        .setIdentifier(new Identifier.Builder().setValue("[a-zA-Z][a-zA-Z0-9]?").build())
        .build();

    assertEquals("[a-zA-Z][a-zA-Z0-9]?", instance.getIdentifier().getValue());
    assertEquals("1313 Mockingbird Lane", instance.getAddress().getStreet1());
    assertEquals("Modified By", instance.getLastModifiedBy());
    assertEquals(new GregorianCalendar(2027, 11, 29).getTime(), instance.getLastModifiedDateUtc());
    assertEquals("Created By", instance.getCreatedBy());
    assertEquals(new GregorianCalendar(2017, 11, 29).getTime(), instance.getCreatedDateUtc());
    assertEquals(new GregorianCalendar(1967, 11, 29).getTime(), instance.getStatusDateUtc());
    assertEquals("Status", instance.getStatus());
    assertEquals("Name 2", instance.getName2());
    assertEquals("Name 1", instance.getName1());
    assertEquals("Name", instance.getName());
    assertEquals("Globe Theater", instance.getGlobalId());
    assertEquals("Type 1", instance.getType());
    assertEquals(UUID.fromString("9705c61e-6152-46f0-9904-f2d05d1ad866"), instance.getId());
  }
}