package com.inttra.mercury.oceanschedules.domain.inttraNetworkServices;

import mockit.Deencapsulation;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Calendar;
import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

@RunWith(JMockit.class)
public class FormatTest {
    private Format format;

    @Before
    public void setUp() {
        format = new Format();
    }

    @Test
    public void getId() {
        int expectedValue = 1;
        format.setId(expectedValue);
        assertEquals(expectedValue, format.getId());
    }

    @Test
    public void setId() {
        int expectedValue = 1;
        format.setId(expectedValue);
        int actualValue = Deencapsulation.getField(format, "id");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void getCode() {
        String expectedValue = "code";
        format.setCode(expectedValue);
        assertEquals(expectedValue, format.getCode());
    }

    @Test
    public void setCode() {
        String expectedValue = "code";
        format.setCode(expectedValue);
        String actualValue = Deencapsulation.getField(format, "code");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void getFormat() {
        String expectedValue = "format";
        format.setFormat(expectedValue);
        assertEquals(expectedValue, format.getFormat());
    }

    @Test
    public void setFormat() {
        String expectedValue = "format";
        format.setFormat(expectedValue);
        String actualValue = Deencapsulation.getField(format, "format");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void getDirectionCode() {
        String expectedValue = "directionCode";
        format.setDirectionCode(expectedValue);
        assertEquals(expectedValue, format.getDirectionCode());
    }

    @Test
    public void setDirectionCode() {
        String expectedValue = "directionCode";
        format.setDirectionCode(expectedValue);
        String actualValue = Deencapsulation.getField(format, "directionCode");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void getEnvelopeCode() {
        String expectedValue = "envelopeCode";
        format.setEnvelopeCode(expectedValue);
        assertEquals(expectedValue, format.getEnvelopeCode());
    }

    @Test
    public void setEnvelopeCode() {
        String expectedValue = "envelopeCode";
        format.setEnvelopeCode(expectedValue);
        String actualValue = Deencapsulation.getField(format, "envelopeCode");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void getContextCode() {
        String expectedValue = "contextCode";
        format.setContextCode(expectedValue);
        assertEquals(expectedValue, format.getContextCode());
    }

    @Test
    public void setContextCode() {
        String expectedValue = "contextCode";
        format.setContextCode(expectedValue);
        String actualValue = Deencapsulation.getField(format, "contextCode");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void getDescription() {
        String expectedValue = "description";
        format.setDescription(expectedValue);
        assertEquals(expectedValue, format.getDescription());
    }

    @Test
    public void setDescription() {
        String expectedValue = "description";
        format.setDescription(expectedValue);
        String actualValue = Deencapsulation.getField(format, "description");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void getEnvelopeVersion() {
        String expectedValue = "envelopeVersion";
        format.setEnvelopeVersion(expectedValue);
        assertEquals(expectedValue, format.getEnvelopeVersion());
    }

    @Test
    public void setEnvelopeVersion() {
        String expectedValue = "envelopeVersion";
        format.setEnvelopeVersion(expectedValue);
        String actualValue = Deencapsulation.getField(format, "envelopeVersion");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void getInttraVersion() {
        String expectedValue = "inttraVersion";
        format.setInttraVersion(expectedValue);
        assertEquals(expectedValue, format.getInttraVersion());
    }

    @Test
    public void setInttraVersion() {
        String expectedValue = "inttraVersion";
        format.setInttraVersion(expectedValue);
        String actualValue = Deencapsulation.getField(format, "inttraVersion");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void getGrouped() {
        boolean expectedValue = true;
        format.setGrouped(expectedValue);
        assertEquals(expectedValue, format.isGrouped());
    }

    @Test
    public void setGrouped() {
        boolean expectedValue = true;
        format.setGrouped(expectedValue);
        boolean actualValue = Deencapsulation.getField(format, "grouped");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void getActive() {
        boolean expectedValue = true;
        format.setActive(expectedValue);
        assertEquals(expectedValue, format.isActive());
    }

    @Test
    public void setActive() {
        boolean expectedValue = true;
        format.setActive(expectedValue);
        boolean actualValue = Deencapsulation.getField(format, "active");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void getCreatedBy() {
        String expectedValue = "Created";
        format.setCreatedBy(expectedValue);
        assertEquals(expectedValue, format.getCreatedBy());
    }

    @Test
    public void setCreatedBy() {
        String expectedValue = "Created";
        format.setCreatedBy(expectedValue);
        String actualValue = Deencapsulation.getField(format, "createdBy");
        assertEquals(expectedValue, actualValue);
    }


    @Test
    public void getCreatedDateUtc() {
        Date expectedValue = Calendar.getInstance().getTime();
        format.setCreatedDateUtc(expectedValue);
        assertEquals(expectedValue, format.getCreatedDateUtc());
    }

    @Test
    public void setCreatedDateUtc() {
        Date expectedValue = Calendar.getInstance().getTime();
        format.setCreatedDateUtc(expectedValue);
        Date actualValue = Deencapsulation.getField(format, "createdDateUtc");
        assertEquals(expectedValue, actualValue);
    }


    @Test
    public void getLastModifiedBy() {
        String expectedValue = "LastModified";
        format.setLastModifiedBy(expectedValue);
        assertEquals(expectedValue, format.getLastModifiedBy());
    }

    @Test
    public void setLastModifiedBy() {
        String expectedValue = "LastModified";
        format.setLastModifiedBy(expectedValue);
        String actualValue = Deencapsulation.getField(format, "lastModifiedBy");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void getLastModifiedDateUtc() {
        Date expectedValue = Calendar.getInstance().getTime();
        format.setLastModifiedDateUtc(expectedValue);
        assertEquals(expectedValue, format.getLastModifiedDateUtc());
    }

    @Test
    public void setLastModifiedDateUtc() {
        Date expectedValue = Calendar.getInstance().getTime();
        format.setLastModifiedDateUtc(expectedValue);
        Date actualValue = Deencapsulation.getField(format, "lastModifiedDateUtc");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void testEquals() {
        Date now = Calendar.getInstance().getTime();
        format.setId(1);
        format.setCode("code");
        format.setFormat("format");
        format.setDirectionCode("directionCode");
        format.setEnvelopeCode("envelopeCode");
        format.setContextCode("contextCode");
        format.setDescription("description");
        format.setEnvelopeVersion("envelopeVersion");
        format.setInttraVersion("inttraVersion");
        format.setGrouped(true);
        format.setActive(true);
        format.setCreatedBy("createdBy");
        format.setCreatedDateUtc(now);
        format.setLastModifiedBy("lastModifiedBy");
        format.setLastModifiedDateUtc(now);

        Format format2 = new Format();
        format2.setId(1);
        format2.setCode("code");
        format2.setFormat("format");
        format2.setDirectionCode("directionCode");
        format2.setEnvelopeCode("envelopeCode");
        format2.setContextCode("contextCode");
        format2.setDescription("description");
        format2.setEnvelopeVersion("envelopeVersion");
        format2.setInttraVersion("inttraVersion");
        format2.setGrouped(true);
        format2.setActive(true);
        format2.setCreatedBy("createdBy");
        format2.setCreatedDateUtc(now);
        format2.setLastModifiedBy("lastModifiedBy");
        format2.setLastModifiedDateUtc(now);

        assertTrue(format.equals(format2));

        now = Calendar.getInstance().getTime();
        format2.setId(2);
        format2.setCode("code2");
        format2.setFormat("format2");
        format2.setDirectionCode("directionCode2");
        format2.setEnvelopeCode("envelopeCode2");
        format2.setContextCode("contextCode2");
        format2.setDescription("description2");
        format2.setEnvelopeVersion("envelopeVersion2");
        format2.setInttraVersion("inttraVersion2");
        format2.setGrouped(false);
        format2.setActive(false);
        format2.setCreatedBy("createdBy2");
        format2.setCreatedDateUtc(now);
        format2.setLastModifiedBy("lastModifiedBy2");
        format2.setLastModifiedDateUtc(now);
        assertFalse(format.equals(format2));
    }

    @Test
    public void testHashCode() {
        Date now = Calendar.getInstance().getTime();
        format.setId(1);
        format.setCode("code");
        format.setFormat("format");
        format.setDirectionCode("directionCode");
        format.setEnvelopeCode("envelopeCode");
        format.setContextCode("contextCode");
        format.setDescription("description");
        format.setEnvelopeVersion("envelopeVersion");
        format.setInttraVersion("inttraVersion");
        format.setGrouped(true);
        format.setActive(true);
        format.setCreatedBy("createdBy");
        format.setCreatedDateUtc(now);
        format.setLastModifiedBy("lastModifiedBy");
        format.setLastModifiedDateUtc(now);
        Integer hashCode = format.hashCode();

        Format format2 = new Format();
        format2.setId(1);
        format2.setCode("code");
        format2.setFormat("format");
        format2.setDirectionCode("directionCode");
        format2.setEnvelopeCode("envelopeCode");
        format2.setContextCode("contextCode");
        format2.setDescription("description");
        format2.setEnvelopeVersion("envelopeVersion");
        format2.setInttraVersion("inttraVersion");
        format2.setGrouped(true);
        format2.setActive(true);
        format2.setCreatedBy("createdBy");
        format2.setCreatedDateUtc(now);
        format2.setLastModifiedBy("lastModifiedBy");
        format2.setLastModifiedDateUtc(now);
        Integer hashCode2 = format2.hashCode();
        assertEquals(hashCode, hashCode2);

        now = Calendar.getInstance().getTime();
        format2.setId(2);
        format2.setCode("code2");
        format2.setFormat("format2");
        format2.setDirectionCode("directionCode2");
        format2.setEnvelopeCode("envelopeCode2");
        format2.setContextCode("contextCode2");
        format2.setDescription("description2");
        format2.setEnvelopeVersion("envelopeVersion2");
        format2.setInttraVersion("inttraVersion2");
        format2.setGrouped(false);
        format2.setActive(false);
        format2.setCreatedBy("createdBy2");
        format2.setCreatedDateUtc(now);
        format2.setLastModifiedBy("lastModifiedBy2");
        format2.setLastModifiedDateUtc(now);
        hashCode2 = format2.hashCode();
        assertNotEquals(hashCode, hashCode2);
    }

}