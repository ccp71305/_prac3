package com.inttra.mercury.oceanschedules.process.inbound.mappers;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.ansi.AnsiSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.ansi.AnsiScheduleWrapper;
import com.inttra.mercury.oceanschedules.process.inbound.util.DateResolver;
import mockit.Deencapsulation;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static junit.framework.Assert.fail;
import static org.junit.Assert.*;
import static org.junit.Assert.assertEquals;

public class AnsiMapperTest {
    private AnsiMapper ansiMapper;
    private String invalidJSON = "{this is invalid json}";

    private String noSchedules = "{\n" +
            " \"schedules\": []\n" +
            "}\n";

    private String emptyContent = "{}";
    private String noContent = "";

    private String simpleValidContent = "{\n" +
            " \"schedules\": [{\n" +
            "  \"interchangeTimestamp\": \"1803122345\",\n" +
            "  \"actionType\": \"9\",\n" +
            "  \"scacCode\": \"CU20\",\n" +
            "  \"conveyanceReferenceNumber\": \"MyCRN\",\n" +
            "  \"vesselOwner\": \"US\",\n" +
            "  \"lloydsNumber\": \"999999\",\n" +
            "  \"vesselName\": \"VSL 101\",\n" +
            "  \"vesselCountryOfOrigin\": \"VSL US\",\n" +
            "  \"voyageNumber\": \"EAST\",\n" +
            "  \"alternateVoyageNumber\": \"WEST\",\n" +
            "  \"serviceName\": \"ServiceName\",\n" +
            "  \"ports\": [{\n" +
            "   \"portTypeId\": \"L\",\n" +
            "   \"unLocCode\": \"USNYC\",\n" +
            "   \"name\": \"NAME\",\n" +
            "   \"countryCode\": \"US\",\n" +
            "   \"dates\": [{\n" +
            "    \"dateType\":\"370\",\n" +
            "    \"dateValue\":\"201803011010\"\n" +
            "   }]\n" +
            "  }]\n" +
            " }]\n" +
            "}\n";

    private String complexValid = "{\n" +
            " \"schedules\": [{\n" +
            "  \"interchangeTimestamp\": \"1803122345\",\n" +
            "  \"actionType\": \"9\",\n" +
            "  \"scacCode\": \"CU20\",\n" +
            "  \"conveyanceReferenceNumber\": \"MyCRN\",\n" +
            "  \"vesselOwner\": \"US\",\n" +
            "  \"lloydsNumber\": \"999999\",\n" +
            "  \"vesselName\": \"VSL 101\",\n" +
            "  \"voyageNumber\": \"EAST\",\n" +
            "  \"alternateVoyageNumber\": \"WEST\",\n" +
            "  \"serviceName\": \"ServiceName\",\n" +
            "  \"vesselCountryOfOrigin\": \"VSL US\",\n" +
            "  \"ports\": [{\n" +
            "   \"portTypeId\": \"R\",\n" +
            "   \"unLocCode\": \"USPIT\",\n" +
            "   \"name\": \"NAME 1\",\n" +
            "   \"dates\": [{\n" +
            "    \"dateType\":\"369\",\n" +
            "    \"dateValue\":\"201803011010\"\n" +
            "   },\n" +
            "   {\n" +
            "    \"dateType\":\"371\",\n" +
            "    \"dateValue\":\"201803010000\"\n" +
            "   }]\n" +
            "  },\n" +
            "  {\n" +
            "   \"portTypeId\": \"L\",\n" +
            "   \"unLocCode\": \"USNYC\",\n" +
            "   \"name\": \"NAME 2\",\n" +
            "   \"dates\": [{\n" +
            "    \"dateType\":\"370\",\n" +
            "    \"dateValue\":\"201803060044\"\n" +
            "   },\n" +
            "   {\n" +
            "    \"dateType\":\"372\",\n" +
            "    \"dateValue\":\"201803051234\"\n" +
            "   }]\n" +
            "  },\n" +
            "  {\n" +
            "   \"portTypeId\": \"D\",\n" +
            "   \"unLocCode\": \"DEHAM\",\n" +
            "   \"name\": \"NAME 3\",\n" +
            "   \"dates\": [{\n" +
            "    \"dateType\":\"370\",\n" +
            "    \"dateValue\":\"20180402\"\n" +
            "   },\n" +
            "   {\n" +
            "    \"dateType\":\"371\",\n" +
            "    \"dateValue\":\"20180401\"\n" +
            "   }]\n" +
            "  },\n" +
            "  {\n" +
            "   \"portTypeId\": \"E\",\n" +
            "   \"unLocCode\": \"DEBRM\",\n" +
            "   \"name\": \"NAME 4\",\n" +
            "   \"dates\": [{\n" +
            "    \"dateType\":\"370\",\n" +
            "    \"dateValue\":\"20180407\"\n" +
            "   },\n" +
            "   {\n" +
            "    \"dateType\":\"371\",\n" +
            "    \"dateValue\":\"20180404\"\n" +
            "   }]\n" +
            "  }\n" +
            "  ]\n" +
            " }," +
            " {\n" +
            "  \"interchangeTimestamp\": \"1803122345\",\n" +
            "  \"actionType\": \"9\",\n" +
            "  \"scacCode\": \"CU20\",\n" +
            "  \"conveyanceReferenceNumber\": \"MyCRN\",\n" +
            "  \"vesselOwner\": \"US\",\n" +
            "  \"lloydsNumber\": \"999999\",\n" +
            "  \"vesselName\": \"VSL 101\",\n" +
            "  \"voyageNumber\": \"EAST\",\n" +
            "  \"alternateVoyageNumber\": \"WEST\",\n" +
            "  \"serviceName\": \"ServiceName\",\n" +
            "  \"vesselCountryOfOrigin\": \"VSL US\",\n" +
            "  \"ports\": [{\n" +
            "   \"portTypeId\": \"R\",\n" +
            "   \"unLocCode\": \"USPIT\",\n" +
            "   \"name\": \"NAME 1\",\n" +
            "   \"dates\": [{\n" +
            "    \"dateType\":\"369\",\n" +
            "    \"dateValue\":\"201803011010\"\n" +
            "   },\n" +
            "   {\n" +
            "    \"dateType\":\"371\",\n" +
            "    \"dateValue\":\"201803010000\"\n" +
            "   }]\n" +
            "  },\n" +
            "  {\n" +
            "   \"portTypeId\": \"L\",\n" +
            "   \"unLocCode\": \"USNYC\",\n" +
            "   \"name\": \"NAME 2\",\n" +
            "   \"dates\": [{\n" +
            "    \"dateType\":\"370\",\n" +
            "    \"dateValue\":\"201803060044\"\n" +
            "   },\n" +
            "   {\n" +
            "    \"dateType\":\"372\",\n" +
            "    \"dateValue\":\"201803051234\"\n" +
            "   }]\n" +
            "  },\n" +
            "  {\n" +
            "   \"portTypeId\": \"D\",\n" +
            "   \"unLocCode\": \"DEHAM\",\n" +
            "   \"name\": \"NAME 3\",\n" +
            "   \"dates\": [{\n" +
            "    \"dateType\":\"370\",\n" +
            "    \"dateValue\":\"20180402\"\n" +
            "   },\n" +
            "   {\n" +
            "    \"dateType\":\"371\",\n" +
            "    \"dateValue\":\"20180401\"\n" +
            "   }]\n" +
            "  },\n" +
            "  {\n" +
            "   \"portTypeId\": \"E\",\n" +
            "   \"unLocCode\": \"DEBRM\",\n" +
            "   \"name\": \"NAME 4\",\n" +
            "   \"dates\": [{\n" +
            "    \"dateType\":\"370\",\n" +
            "    \"dateValue\":\"20180407\"\n" +
            "   },\n" +
            "   {\n" +
            "    \"dateType\":\"371\",\n" +
            "    \"dateValue\":\"20180404\"\n" +
            "   }]\n" +
            "  }\n" +
            "  ]\n" +
            " }" +
            " ]\n" +
            "}\n";

    private String invalidInterchangeDate = "{\n" +
            " \"schedules\": [{\n" +
            "  \"interchangeTimestamp\": \"l803122345\",\n" +
            "  \"actionType\": \"9\",\n" +
            "  \"scacCode\": \"CU20\",\n" +
            "  \"conveyanceReferenceNumber\": \"MyCRN\",\n" +
            "  \"vesselOwner\": \"US\",\n" +
            "  \"lloydsNumber\": \"999999\",\n" +
            "  \"vesselName\": \"VSL 101\",\n" +
            "  \"voyageNumber\": \"EAST\",\n" +
            "  \"alternateVoyageNumber\": \"WEST\",\n" +
            "  \"serviceName\": \"ServiceName\",\n" +
            "  \"vesselCountryOfOrigin\": \"VSL US\",\n" +
            "  \"ports\": [{\n" +
            "   \"portTypeId\": \"L\",\n" +
            "   \"unLocCode\": \"USNYC\",\n" +
            "   \"name\": \"NAME\",\n" +
            "   \"dates\": [{\n" +
            "    \"dateType\":\"371\",\n" +
            "    \"dateValue\":\"201803011010\"\n" +
            "   }]\n" +
            "  }]\n" +
            " }]\n" +
            "}\n";

    private String noPorts = "{\n" +
            " \"schedules\": [{\n" +
            "  \"interchangeTimestamp\": \"1803122345\",\n" +
            "  \"actionType\": \"9\",\n" +
            "  \"scacCode\": \"CU20\",\n" +
            "  \"conveyanceReferenceNumber\": \"MyCRN\",\n" +
            "  \"vesselOwner\": \"US\",\n" +
            "  \"lloydsNumber\": \"999999\",\n" +
            "  \"vesselName\": \"VSL 101\",\n" +
            "  \"voyageNumber\": \"EAST\",\n" +
            "  \"alternateVoyageNumber\": \"WEST\",\n" +
            "  \"serviceName\": \"ServiceName\",\n" +
            "  \"vesselCountryOfOrigin\": \"VSL US\"\n" +
            " }]\n" +
            "}\n";

    private String noPortDates = "{\n" +
            " \"schedules\": [{\n" +
            "  \"interchangeTimestamp\": \"1803122345\",\n" +
            "  \"actionType\": \"9\",\n" +
            "  \"scacCode\": \"CU20\",\n" +
            "  \"conveyanceReferenceNumber\": \"MyCRN\",\n" +
            "  \"vesselOwner\": \"US\",\n" +
            "  \"lloydsNumber\": \"999999\",\n" +
            "  \"vesselName\": \"VSL 101\",\n" +
            "  \"voyageNumber\": \"EAST\",\n" +
            "  \"alternateVoyageNumber\": \"WEST\",\n" +
            "  \"serviceName\": \"ServiceName\",\n" +
            "  \"vesselCountryOfOrigin\": \"VSL US\",\n" +
            "  \"ports\": [{\n" +
            "   \"portTypeId\": \"L\",\n" +
            "   \"unLocCode\": \"USNYC\",\n" +
            "   \"name\": \"NAME\"\n" +
            "  }]\n" +
            " }]\n" +
            "}\n";

    private String invalidPortDatedContent = "{\n" +
            " \"schedules\": [{\n" +
            "  \"interchangeTimestamp\": \"1803122345\",\n" +
            "  \"actionType\": \"9\",\n" +
            "  \"scacCode\": \"CU20\",\n" +
            "  \"conveyanceReferenceNumber\": \"MyCRN\",\n" +
            "  \"vesselOwner\": \"US\",\n" +
            "  \"lloydsNumber\": \"999999\",\n" +
            "  \"vesselName\": \"VSL 101\",\n" +
            "  \"vesselCountryOfOrigin\": \"VSL US\",\n" +
            "  \"voyageNumber\": \"EAST\",\n" +
            "  \"alternateVoyageNumber\": \"WEST\",\n" +
            "  \"serviceName\": \"ServiceName\",\n" +
            "  \"ports\": [{\n" +
            "   \"portTypeId\": \"L\",\n" +
            "   \"unLocCode\": \"USNYC\",\n" +
            "   \"name\": \"NAME\",\n" +
            "   \"countryCode\": \"US\",\n" +
            "   \"dates\": [{\n" +
            "    \"dateType\":\"370\",\n" +
            "    \"dateValue\":\"2018\"\n" +
            "   }]\n" +
            "  }]\n" +
            " }]\n" +
            "}\n";

    private String twoDatesContent = "{\n" +
            " \"schedules\": [{\n" +
            "  \"interchangeTimestamp\": \"1803122345\",\n" +
            "  \"actionType\": \"9\",\n" +
            "  \"scacCode\": \"CU20\",\n" +
            "  \"conveyanceReferenceNumber\": \"MyCRN\",\n" +
            "  \"vesselOwner\": \"US\",\n" +
            "  \"lloydsNumber\": \"999999\",\n" +
            "  \"vesselName\": \"VSL 101\",\n" +
            "  \"vesselCountryOfOrigin\": \"VSL US\",\n" +
            "  \"voyageNumber\": \"EAST\",\n" +
            "  \"alternateVoyageNumber\": \"WEST\",\n" +
            "  \"serviceName\": \"ServiceName\",\n" +
            "  \"ports\": [{\n" +
            "   \"portTypeId\": \"L\",\n" +
            "   \"unLocCode\": \"USNYC\",\n" +
            "   \"name\": \"NAME\",\n" +
            "   \"countryCode\": \"US\",\n" +
            "   \"dates\": [{\n" +
            "    \"dateType\":\"DATE-TYPE-1\",\n" +
            "    \"dateValue\":\"201804072222\"\n" +
            "   },\n" +
            "   {\n" +
            "    \"dateType\":\"DATE-TYPE-2\",\n" +
            "    \"dateValue\":\"201804041111\"\n" +
            "   }]\n" +
            "  }]\n" +
            " }]\n" +
            "}\n";

    private String twoArrivalDatesContent = "{\n" +
            " \"schedules\": [{\n" +
            "  \"interchangeTimestamp\": \"1803122345\",\n" +
            "  \"actionType\": \"9\",\n" +
            "  \"scacCode\": \"CU20\",\n" +
            "  \"conveyanceReferenceNumber\": \"MyCRN\",\n" +
            "  \"vesselOwner\": \"US\",\n" +
            "  \"lloydsNumber\": \"999999\",\n" +
            "  \"vesselName\": \"VSL 101\",\n" +
            "  \"vesselCountryOfOrigin\": \"VSL US\",\n" +
            "  \"voyageNumber\": \"EAST\",\n" +
            "  \"alternateVoyageNumber\": \"WEST\",\n" +
            "  \"serviceName\": \"ServiceName\",\n" +
            "  \"ports\": [{\n" +
            "   \"portTypeId\": \"L\",\n" +
            "   \"unLocCode\": \"USNYC\",\n" +
            "   \"name\": \"NAME\",\n" +
            "   \"countryCode\": \"US\",\n" +
            "   \"dates\": [{\n" +
            "    \"dateType\":\"371\",\n" +
            "    \"dateValue\":\"201804072222\"\n" +
            "   },\n" +
            "   {\n" +
            "    \"dateType\":\"372\",\n" +
            "    \"dateValue\":\"201804041111\"\n" +
            "   }]\n" +
            "  }]\n" +
            " }]\n" +
            "}\n";

    private String invalidPortType = "{\n" +
            " \"schedules\": [{\n" +
            "  \"interchangeTimestamp\": \"1803122345\",\n" +
            "  \"actionType\": \"9\",\n" +
            "  \"scacCode\": \"CU20\",\n" +
            "  \"conveyanceReferenceNumber\": \"MyCRN\",\n" +
            "  \"vesselOwner\": \"US\",\n" +
            "  \"lloydsNumber\": \"999999\",\n" +
            "  \"vesselName\": \"VSL 101\",\n" +
            "  \"vesselCountryOfOrigin\": \"VSL US\",\n" +
            "  \"voyageNumber\": \"EAST\",\n" +
            "  \"alternateVoyageNumber\": \"WEST\",\n" +
            "  \"serviceName\": \"ServiceName\",\n" +
            "  \"ports\": [{\n" +
            "   \"portTypeId\": \"P\",\n" +
            "   \"unLocCode\": \"USNYC\",\n" +
            "   \"name\": \"NAME\",\n" +
            "   \"countryCode\": \"US\",\n" +
            "   \"dates\": [{\n" +
            "    \"dateType\":\"370\",\n" +
            "    \"dateValue\":\"201803011010\"\n" +
            "   }]\n" +
            "  }]\n" +
            " }]\n" +
            "}\n";

    @Before
    public void setUp() throws Exception {
        ansiMapper = new AnsiMapper();
    }

    /**
     * Test convert of simple schedule
     */
    @Test
    public void simpleMapStringToAnsiSchedules() {
        List<AnsiSchedule> ansiSchedules = ansiMapper.mapStringToAnsiSchedules(simpleValidContent);
        assertNotNull(ansiSchedules);
        assertEquals(ansiSchedules.size(), 1);
    }

    /**
     * Test convert of complex schedule
     */
    @Test
    public void complexMapStringToAnsiSchedules() {
        List<AnsiSchedule> ansiSchedules = ansiMapper.mapStringToAnsiSchedules(complexValid);
        assertNotNull(ansiSchedules);
        assertEquals(ansiSchedules.get(0).getPorts().size(), 4);
    }

    /**
     * Test invalid JSON content
     */
    @Test
    public void invalidJSONMapStringToAnsiSchedules() throws IOException {
        List<AnsiSchedule> ansiSchedules = ansiMapper.mapStringToAnsiSchedules(invalidJSON);
        assertNull(ansiSchedules);
    }

    /**
     * Test no content
     */
    @Test
    public void testNullValueMapStringToAnsiSchedules() throws IOException {
        List<AnsiSchedule> ansiSchedules = ansiMapper.mapStringToAnsiSchedules(null);
        assertNull(ansiSchedules);
    }

    /**
     * Test missing content as null
     */
    @Test
    public void missingContentMapStringToAnsiSchedules() throws IOException {
        List<AnsiSchedule> ansiSchedules = ansiMapper.mapStringToAnsiSchedules(noPorts);
        assertNotNull(ansiSchedules);
        assertNull(ansiSchedules.get(0).getPorts());
    }

    /**
     * Simple payload, positive test
     */
    @Test
    public void sampleMapAnsiToCanonical() {
        List<AnsiSchedule> ansiSchedules = ansiMapper.mapStringToAnsiSchedules(simpleValidContent);
        List<CanonicalSchedule> canonicalSchedules = ansiMapper.mapAnsiToCanonical(ansiSchedules);
        assertNotNull(canonicalSchedules);
        assertEquals(canonicalSchedules.size(),1);
        assertEquals(canonicalSchedules.get(0).getActionType(),ansiSchedules.get(0).getActionType());
        assertEquals(canonicalSchedules.get(0).getAlternateVoyageNumber(),ansiSchedules.get(0).getAlternateVoyageNumber());
        assertEquals(canonicalSchedules.get(0).getConveyanceReferenceNumber(),ansiSchedules.get(0).getConveyanceReferenceNumber());
        assertEquals(canonicalSchedules.get(0).getLloydsNumber(),ansiSchedules.get(0).getLloydsNumber());
        DateTimeFormatter df = DateTimeFormatter.ofPattern(DateResolver.INTERCHANGE_DATE_TIME_PATTERN.getAttribute());
        assertEquals(df.format(canonicalSchedules.get(0).getDocumentTimestamp()),ansiSchedules.get(0).getInterchangeTimestamp());
        assertEquals(canonicalSchedules.get(0).getScacCode(),ansiSchedules.get(0).getScacCode());
        assertEquals(canonicalSchedules.get(0).getServiceName(),ansiSchedules.get(0).getServiceName());
        assertEquals(canonicalSchedules.get(0).getVesselName(),ansiSchedules.get(0).getVesselName());
        assertEquals(canonicalSchedules.get(0).getVesselOwner(),ansiSchedules.get(0).getVesselOwner());
        assertEquals(canonicalSchedules.get(0).getVoyageNumber(),ansiSchedules.get(0).getVoyageNumber());
        assertEquals(canonicalSchedules.get(0).getPorts().size(),1);
        assertEquals(canonicalSchedules.get(0).getPorts().get(0).getName(),ansiSchedules.get(0).getPorts().get(0).getName());
        assertEquals(canonicalSchedules.get(0).getPorts().get(0).getUnLocCode(),ansiSchedules.get(0).getPorts().get(0).getUnLocCode());

        String ansiPortType = ansiSchedules.get(0).getPorts().get(0).getPortTypeId();
        String canonicalPortType = Deencapsulation.invoke(ansiMapper,
                "getCanonicalPortType", ansiPortType);
        assertEquals(canonicalSchedules.get(0).getPorts().get(0).getPortType(),canonicalPortType);

        df = DateTimeFormatter.ofPattern(DateResolver.DATE_TIME_PATTERN.getAttribute());
        assertEquals(df.format(canonicalSchedules.get(0).getPorts().get(0).getDepartureDate()),ansiSchedules.get(0).getPorts().get(0).getDates().get(0).getDateValue());

        assertTrue(canonicalSchedules.get(0).getPorts().get(0).getActualDepartureIndicator());

    }

    /**
     * Test private method for valid conversion of location date
     */
    @Test
    public void locationDateTest() {
        String locationDateString = "201801010000";

        DateTimeFormatter df = DateTimeFormatter.ofPattern(DateResolver.DATE_TIME_PATTERN.getAttribute());
        LocalDateTime locationDatetime = Deencapsulation.invoke(ansiMapper,
                "convertLocationDatetime", locationDateString);
        assertEquals(df.format(locationDatetime), locationDateString);
    }

    /**
     * Test private method for valid conversion of location date (long date)
     */
    @Test
    public void longDateLocationDateTest() {
        String locationDateString = "20180101000099.999";

        DateTimeFormatter df = DateTimeFormatter.ofPattern(DateResolver.DATE_TIME_PATTERN.getAttribute());
        LocalDateTime locationDatetime = Deencapsulation.invoke(ansiMapper,
                "convertLocationDatetime", locationDateString);
        assertEquals(df.format(locationDatetime), locationDateString.substring(0,Integer.valueOf(DateResolver.DATE_LENGTH_UPPER_LIMIT.getAttribute())));
    }

    /**
     * Test private method for invalid conversion of location date
     */
    @Test
    public void invalidLocationDateTest() {
        String locationDateString = "201801019999";

        LocalDateTime locationDatetime = Deencapsulation.invoke(ansiMapper,
                "convertLocationDatetime", locationDateString);
        assertNull(locationDatetime);
    }

    /**
     * Test null location date
     */
    @Test
    public void nullLocationDateTest() {
        String locationDateString = "";

        LocalDateTime locationDatetime = Deencapsulation.invoke(ansiMapper,
                "convertLocationDatetime", locationDateString);
        assertNull(locationDatetime);
    }

    /**
     * Test private method for invalid conversion of location date
     */
    @Test
    public void invalidLocationDateTest2() {
        String locationDateString = "2018";

        LocalDateTime locationDatetime = Deencapsulation.invoke(ansiMapper,
                "convertLocationDatetime", locationDateString);
        assertNull(locationDatetime);
    }

    /**
     * Test private method for empty interchange date
     */
    @Test
    public void emptyInterchangeDateTest() {
        String dateString = "";

        LocalDateTime datetime = Deencapsulation.invoke(ansiMapper,
                "convertInterchangeTimestamp", dateString);
        assertNull(datetime);
    }

    /**
     * Complex payload, positive test
     */
    @Test
    public void complexMapAnsiToCanonical() {
        List<AnsiSchedule> ansiSchedules = ansiMapper.mapStringToAnsiSchedules(complexValid);
        List<CanonicalSchedule> canonicalSchedules = ansiMapper.mapAnsiToCanonical(ansiSchedules);
        assertNotNull(canonicalSchedules);
        assertEquals(canonicalSchedules.size(),2);
    }

    /**
     * No ports  positive test
     */
    @Test
    public void noPortsMapAnsiToCanonical() {
        List<AnsiSchedule> ansiSchedules = ansiMapper.mapStringToAnsiSchedules(noPorts);
        List<CanonicalSchedule> canonicalSchedules = ansiMapper.mapAnsiToCanonical(ansiSchedules);
        assertNotNull(canonicalSchedules);
        assertEquals(canonicalSchedules.size(),1);
        assertNull(canonicalSchedules.get(0).getPorts());
    }

    /**
     * No port dates  positive test
     */
    @Test
    public void noPortDatesMapAnsiToCanonical() {
        List<AnsiSchedule> ansiSchedules = ansiMapper.mapStringToAnsiSchedules(noPortDates);
        List<CanonicalSchedule> canonicalSchedules = ansiMapper.mapAnsiToCanonical(ansiSchedules);
        assertNotNull(canonicalSchedules);
        assertEquals(canonicalSchedules.size(),1);
        assertEquals(canonicalSchedules.get(0).getPorts().size(),1);
        assertNull(canonicalSchedules.get(0).getPorts().get(0).getDepartureDate());
        assertNull(canonicalSchedules.get(0).getPorts().get(0).getArrivalDate());
    }

    /**
     * invalid interchange
     */
    @Test
    public void invalidInterchangeDateMapAnsiToCanonical() {
        List<AnsiSchedule> ansiSchedules = ansiMapper.mapStringToAnsiSchedules(invalidInterchangeDate);
        List<CanonicalSchedule> canonicalSchedules = ansiMapper.mapAnsiToCanonical(ansiSchedules);
        assertNotNull(canonicalSchedules);
        assertEquals(canonicalSchedules.size(),1);
        assertNull(canonicalSchedules.get(0).getDocumentTimestamp());
    }

    /**
     * invalid port date
     */
    @Test
    public void invalidPortDateMapAnsiToCanonical() {
        List<AnsiSchedule> ansiSchedules = ansiMapper.mapStringToAnsiSchedules(invalidPortDatedContent);
        List<CanonicalSchedule> canonicalSchedules = ansiMapper.mapAnsiToCanonical(ansiSchedules);
        assertNotNull(canonicalSchedules);
        assertEquals(canonicalSchedules.size(),1);
        assertNull(canonicalSchedules.get(0).getPorts().get(0).getDepartureDate());
        assertNull(canonicalSchedules.get(0).getPorts().get(0).getArrivalDate());
    }

    /**
     * Simple schedule test using convenience method
     */
    @Test
    public void mapStringToAnsiSchedules() {
        List<AnsiSchedule> ansiSchedules = ansiMapper.mapStringToAnsiSchedules(simpleValidContent);
        List<CanonicalSchedule> canonicalSchedules = ansiMapper.getCanonicalSchedules(simpleValidContent);
        assertNotNull(canonicalSchedules);
        assertEquals(canonicalSchedules.size(),1);
        assertEquals(canonicalSchedules.get(0).getActionType(),ansiSchedules.get(0).getActionType());
        assertEquals(canonicalSchedules.get(0).getAlternateVoyageNumber(),ansiSchedules.get(0).getAlternateVoyageNumber());
        assertEquals(canonicalSchedules.get(0).getConveyanceReferenceNumber(),ansiSchedules.get(0).getConveyanceReferenceNumber());
        assertEquals(canonicalSchedules.get(0).getLloydsNumber(),ansiSchedules.get(0).getLloydsNumber());
        DateTimeFormatter df = DateTimeFormatter.ofPattern(DateResolver.INTERCHANGE_DATE_TIME_PATTERN.getAttribute());
        assertEquals(df.format(canonicalSchedules.get(0).getDocumentTimestamp()),ansiSchedules.get(0).getInterchangeTimestamp());
        assertEquals(canonicalSchedules.get(0).getScacCode(),ansiSchedules.get(0).getScacCode());
        assertEquals(canonicalSchedules.get(0).getServiceName(),ansiSchedules.get(0).getServiceName());
        assertEquals(canonicalSchedules.get(0).getVesselName(),ansiSchedules.get(0).getVesselName());
        assertEquals(canonicalSchedules.get(0).getVesselOwner(),ansiSchedules.get(0).getVesselOwner());
        assertEquals(canonicalSchedules.get(0).getVoyageNumber(),ansiSchedules.get(0).getVoyageNumber());
        assertEquals(canonicalSchedules.get(0).getPorts().size(),1);
        assertEquals(canonicalSchedules.get(0).getPorts().get(0).getName(),ansiSchedules.get(0).getPorts().get(0).getName());
        assertEquals(canonicalSchedules.get(0).getPorts().get(0).getUnLocCode(),ansiSchedules.get(0).getPorts().get(0).getUnLocCode());

        String ansiPortType = ansiSchedules.get(0).getPorts().get(0).getPortTypeId();
        String canonicalPortType = Deencapsulation.invoke(ansiMapper,
                "getCanonicalPortType", ansiPortType);
        assertEquals(canonicalSchedules.get(0).getPorts().get(0).getPortType(),canonicalPortType);

        df = DateTimeFormatter.ofPattern(DateResolver.DATE_TIME_PATTERN.getAttribute());
        assertEquals(df.format(canonicalSchedules.get(0).getPorts().get(0).getDepartureDate()),ansiSchedules.get(0).getPorts().get(0).getDates().get(0).getDateValue());

        assertTrue(canonicalSchedules.get(0).getPorts().get(0).getActualDepartureIndicator());
    }

    /**
     * Invalid content test using convenience method
     */
    @Test
    public void invalidContentMapStringToAnsiSchedules() {
        List<CanonicalSchedule> canonicalSchedules = ansiMapper.getCanonicalSchedules(invalidJSON);
        assertNull(canonicalSchedules);
    }

    /**
     * Test no schedules in content
     */
    @Test
    public void noSchedulesMapStringToAnsiSchedules() {
        List<AnsiSchedule> ansiSchedules = ansiMapper.mapStringToAnsiSchedules(noSchedules);
        assertNotNull(ansiSchedules);
        assertEquals(ansiSchedules.size(), 0);
    }

    /**
     * Test empty schedule content
     */
    @Test
    public void emptyScheduleContentMapStringToAnsiSchedules() {
        List<AnsiSchedule> ansiSchedules = ansiMapper.mapStringToAnsiSchedules(emptyContent);
        assertNull(ansiSchedules);
    }

    /**
     * Test no content
     */
    @Test
    public void testNoContentMapStringToAnsiSchedules() {
        List<AnsiSchedule> ansiSchedules = ansiMapper.mapStringToAnsiSchedules(noContent);
        assertNull(ansiSchedules);
    }

    /**
     * Test two estimated departure dates
     */
    @Test
    public void twoEstimatedDepartureDateTypes() {
        String content = twoDatesContent.replace("DATE-TYPE-1", "369").replace("DATE-TYPE-2", "369");
        List<CanonicalSchedule> canonicalSchedules = ansiMapper.getCanonicalSchedules(content);

        DateTimeFormatter df = DateTimeFormatter.ofPattern(DateResolver.DATE_TIME_PATTERN.getAttribute());
        assertEquals(df.format(canonicalSchedules.get(0).getPorts().get(0).getDepartureDate()),"201804041111");

        assertFalse(canonicalSchedules.get(0).getPorts().get(0).getActualDepartureIndicator());
    }

    /**
     * Test estimated and then actual dates
     */
    @Test
    public void estimatedThenActualDepartureDateTypes() {
        String content = twoDatesContent.replace("DATE-TYPE-1", "369").replace("DATE-TYPE-2", "370");
        List<CanonicalSchedule> canonicalSchedules = ansiMapper.getCanonicalSchedules(content);

        DateTimeFormatter df = DateTimeFormatter.ofPattern(DateResolver.DATE_TIME_PATTERN.getAttribute());
        assertEquals(df.format(canonicalSchedules.get(0).getPorts().get(0).getDepartureDate()),"201804041111");

        assertTrue(canonicalSchedules.get(0).getPorts().get(0).getActualDepartureIndicator());
    }

    /**
     * Test actual, then estimated departure dates
     */
    @Test
    public void actualThenEstimatedDepartureDateTypes() {
        String content = twoDatesContent.replace("DATE-TYPE-1", "370").replace("DATE-TYPE-2", "369");
        List<CanonicalSchedule> canonicalSchedules = ansiMapper.getCanonicalSchedules(content);

        DateTimeFormatter df = DateTimeFormatter.ofPattern(DateResolver.DATE_TIME_PATTERN.getAttribute());
        assertEquals(df.format(canonicalSchedules.get(0).getPorts().get(0).getDepartureDate()),"201804072222");

        assertTrue(canonicalSchedules.get(0).getPorts().get(0).getActualDepartureIndicator());
    }

    /**
     * Test two actual departure dates
     */
    @Test
    public void twoActualDepartureDateTypes() {
        String content = twoDatesContent.replace("DATE-TYPE-1", "370").replace("DATE-TYPE-2", "370");
        List<CanonicalSchedule> canonicalSchedules = ansiMapper.getCanonicalSchedules(content);

        DateTimeFormatter df = DateTimeFormatter.ofPattern(DateResolver.DATE_TIME_PATTERN.getAttribute());
        assertEquals(df.format(canonicalSchedules.get(0).getPorts().get(0).getDepartureDate()),"201804041111");

        assertTrue(canonicalSchedules.get(0).getPorts().get(0).getActualDepartureIndicator());
    }



    /**
     * Test two estimated arrival dates
     */
    @Test
    public void twoEstimatedArrivalDateTypes() {
        String content = twoDatesContent.replace("DATE-TYPE-1", "371").replace("DATE-TYPE-2", "371");
        List<CanonicalSchedule> canonicalSchedules = ansiMapper.getCanonicalSchedules(content);

        DateTimeFormatter df = DateTimeFormatter.ofPattern(DateResolver.DATE_TIME_PATTERN.getAttribute());
        assertEquals(df.format(canonicalSchedules.get(0).getPorts().get(0).getArrivalDate()),"201804041111");

        assertFalse(canonicalSchedules.get(0).getPorts().get(0).getActualArrivalIndicator());
    }

    /**
     * Test estimated then actual arrival dates
     */
    @Test
    public void estimatedThenActualArrivalDateTypes() {
        String content = twoDatesContent.replace("DATE-TYPE-1", "371").replace("DATE-TYPE-2", "372");
        List<CanonicalSchedule> canonicalSchedules = ansiMapper.getCanonicalSchedules(content);

        DateTimeFormatter df = DateTimeFormatter.ofPattern(DateResolver.DATE_TIME_PATTERN.getAttribute());
        assertEquals(df.format(canonicalSchedules.get(0).getPorts().get(0).getArrivalDate()),"201804041111");

        assertTrue(canonicalSchedules.get(0).getPorts().get(0).getActualArrivalIndicator());
    }

    /**
     * Test actual, then estimated arrival dates
     */
    @Test
    public void actualThenEstimatedArrivalDateTypes() {
        String content = twoDatesContent.replace("DATE-TYPE-1", "372").replace("DATE-TYPE-2", "371");
        List<CanonicalSchedule> canonicalSchedules = ansiMapper.getCanonicalSchedules(content);

        DateTimeFormatter df = DateTimeFormatter.ofPattern(DateResolver.DATE_TIME_PATTERN.getAttribute());
        assertEquals(df.format(canonicalSchedules.get(0).getPorts().get(0).getArrivalDate()),"201804072222");

        assertTrue(canonicalSchedules.get(0).getPorts().get(0).getActualArrivalIndicator());
    }

    /**
     * Test two actual arrival dates
     */
    @Test
    public void twoActualArrivalDateTypes() {
        String content = twoDatesContent.replace("DATE-TYPE-1", "372").replace("DATE-TYPE-2", "372");
        List<CanonicalSchedule> canonicalSchedules = ansiMapper.getCanonicalSchedules(content);

        DateTimeFormatter df = DateTimeFormatter.ofPattern(DateResolver.DATE_TIME_PATTERN.getAttribute());
        assertEquals(df.format(canonicalSchedules.get(0).getPorts().get(0).getArrivalDate()),"201804041111");

        assertTrue(canonicalSchedules.get(0).getPorts().get(0).getActualArrivalIndicator());
    }

    /**
     * Test invalid dat types
     */
    @Test
    public void twoInvalidDateTypes() {
        String content = twoDatesContent.replace("DATE-TYPE-1", "444").replace("DATE-TYPE-2", "555");
        List<CanonicalSchedule> canonicalSchedules = ansiMapper.getCanonicalSchedules(content);

        assertNull(canonicalSchedules.get(0).getPorts().get(0).getArrivalDate());
        assertNull(canonicalSchedules.get(0).getPorts().get(0).getDepartureDate());
    }

    /**
     * Test invalid port type
     */
    @Test
    public void testInvalidPortType() {
        List<CanonicalSchedule> canonicalSchedules = ansiMapper.getCanonicalSchedules(invalidPortType);

        assertNull(canonicalSchedules.get(0).getPorts().get(0).getPortType());
    }

}
