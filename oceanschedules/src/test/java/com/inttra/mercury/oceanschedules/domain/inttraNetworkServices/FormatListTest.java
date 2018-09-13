package com.inttra.mercury.oceanschedules.domain.inttraNetworkServices;

import mockit.Deencapsulation;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

@RunWith(JMockit.class)
public class FormatListTest {
    private FormatList formatList;
    private List<Format> formats;

    @Before
    public void setUp() {
        formatList = new FormatList();
        formats = new ArrayList<>();
        Format format = new Format();
        format.setId(1);
        format.setActive(true);
        format.setFormat("format");
        formats.add(format);
        formatList.setFormats(formats);
    }
    
    @Test
    public void getIntegrationProfileFormats() {
        List<Format> expectedValue = formatList.getFormats();
        assertEquals(expectedValue, formats);
    }

    @Test
    public void setIntegrationProfileFormats() {
        List<Format> newFormatList = new ArrayList<>();
        newFormatList.add(new Format());
        formatList.setFormats(newFormatList);
        List<Format> actualValue = Deencapsulation.getField(formatList, "formats");
        assertEquals(newFormatList, actualValue);
    }
    
    @Test
    public void testEquals() {
        FormatList formatList2 = new FormatList();
        formatList2.setFormats(formats);
        assertTrue(formatList.equals(formatList2));

        List<Format> formats2 = new ArrayList<>();
        formats2.add(new Format());
        formatList2.setFormats(formats2);
        assertFalse(formatList.equals(formatList2));
    }

    @Test
    public void testHashCode() {
        Integer hashCode = formatList.hashCode();

        FormatList formatList2 = new FormatList();
        formatList2.setFormats(formats);
        Integer hashCode2 = formatList2.hashCode();
        assertEquals(hashCode, hashCode2);

        List<Format> formats2 = new ArrayList<>();
        formats2.add(new Format());
        formatList2.setFormats(formats2);
        hashCode2 = formatList2.hashCode();
        assertNotEquals(hashCode, hashCode2);
    }

}