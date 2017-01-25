package com.inttra.mercury.model.networkparticipant.impl;

import static org.junit.Assert.assertEquals;

import java.util.GregorianCalendar;
import org.junit.Test;

public class IdentifierTest {

  @Test
  public void testCreateIdentifier() throws Exception {
    final Identifier instance = new Identifier.Builder()
      .setCreatedDateUtc(new GregorianCalendar(1967, 11, 29).getTime())
      .setCreatedBy("My Creation")
      .setLastModifiedDateUtc(new GregorianCalendar(2017, 11, 29).getTime())
      .setLastModifiedBy("My Modification")
      .setType("Type O-")
      .setEffectiveFromUtc(new GregorianCalendar(2027, 11, 29).getTime())
      .setEffectiveUntilUtc(new GregorianCalendar(2037, 11, 29).getTime())
      .setValue("Value 1")
      .build();

    assertEquals("Value 1", instance.getValue());
    assertEquals(new GregorianCalendar(2037, 11, 29).getTime(), instance.getEffectiveUntilUtc());
    assertEquals(new GregorianCalendar(2027, 11, 29).getTime(), instance.getEffectiveFromUtc());
    assertEquals("Type O-", instance.getType());
    assertEquals("My Modification", instance.getLastModifiedBy());
    assertEquals(new GregorianCalendar(2017, 11, 29).getTime(), instance.getLastModifiedDateUtc());
    assertEquals("My Creation", instance.getCreatedBy());
    assertEquals(new GregorianCalendar(1967, 11, 29).getTime(), instance.getCreatedDateUtc());
  }
}