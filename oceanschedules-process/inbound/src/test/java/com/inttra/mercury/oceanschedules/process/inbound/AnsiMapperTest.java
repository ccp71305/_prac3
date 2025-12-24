package com.inttra.mercury.oceanschedules.process.inbound;

import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.GeographyService;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.Identifier;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.ansi.AnsiSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.util.CanonicalActionType;
import com.inttra.mercury.oceanschedules.process.inbound.util.DateResolver;
import com.inttra.mercury.oceanschedules.process.inbound.mappers.AnsiMapper;
import com.inttra.mercury.oceanschedules.process.inbound.mappers.InboundToCanonicalMapper;
import java.lang.reflect.Method;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@ExtendWith(MockitoExtension.class)
public class AnsiMapperTest {

    private AnsiMapper ansiMapper;
    private String invalidJSON = "{this is invalid json}";

    @Mock
    private InformationLogger informationLogger;

    @Mock
    private NetworkParticipantServiceImpl networkParticipantServiceImpl;

    @Mock
    private GeographyService geographyService;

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

    private Optional<NetworkParticipant> networkParticipantOptional;
    private NetworkParticipant networkParticipant;

    private Optional<Geography> geographyOptional;
    private Geography geography;

    private String CARRIER_ID = "carrierId";
    private Integer validCarrierId = 100;
    private Integer validGeographyId = 113;

    @BeforeEach
    public void setUp() throws Exception {
        ansiMapper = new AnsiMapper(networkParticipantServiceImpl, geographyService);
    }

    private void addLookups() {
        networkParticipant = new NetworkParticipant();
        networkParticipant.setId(1);
        List<Identifier> identifiers = new ArrayList<>();
        Identifier carrierId = new Identifier();
        carrierId.setType(CARRIER_ID);
        carrierId.setValue(validCarrierId.toString());
        identifiers.add(carrierId);
        networkParticipant.setIdentifier(identifiers);
        networkParticipantOptional = Optional.of(networkParticipant);

        geography = new Geography();
        geography.setLocationId(validGeographyId);
        geography.setLocationName("NAME");
        geographyOptional = Optional.of(geography);

        Mockito.when(networkParticipantServiceImpl.getByScacCode(Mockito.anyString()))
                .thenReturn(networkParticipantOptional);
        Mockito.when(geographyService.getByLocationCode(Mockito.anyString()))
                .thenReturn(geographyOptional);

    }

    /**
     * Test convert of simple schedule
     */
    @Test
    public void simpleMapStringToAnsiSchedules() throws Exception {
        Method stringToInboundSchedulesMethod = InboundToCanonicalMapper.class.getDeclaredMethod("stringToInboundSchedules", String.class, Class.class);
        stringToInboundSchedulesMethod.setAccessible(true);
        List<AnsiSchedule> ansiSchedules = (List<AnsiSchedule>) stringToInboundSchedulesMethod.invoke(ansiMapper, simpleValidContent, AnsiSchedule.class);

        assertNotNull(ansiSchedules);
        assertEquals(ansiSchedules.size(), 1);
    }

    /**
     * Test convert of complex schedule
     */
    @Test
    public void complexMapStringToAnsiSchedules() throws Exception {
        Method stringToInboundSchedulesMethod = InboundToCanonicalMapper.class.getDeclaredMethod("stringToInboundSchedules", String.class, Class.class);
        stringToInboundSchedulesMethod.setAccessible(true);
        List<AnsiSchedule> ansiSchedules = (List<AnsiSchedule>) stringToInboundSchedulesMethod.invoke(ansiMapper, complexValid, AnsiSchedule.class);

        assertNotNull(ansiSchedules);
        assertEquals(ansiSchedules.get(0).getPorts().size(), 4);
    }

    /**
     * Test invalid JSON content
     */
    @Test
    public void invalidJSONMapStringToAnsiSchedules() throws Exception {
        assertThrows(Exception.class, () -> {
            Method stringToInboundSchedulesMethod = InboundToCanonicalMapper.class.getDeclaredMethod("stringToInboundSchedules", String.class, Class.class);
            stringToInboundSchedulesMethod.setAccessible(true); 
            stringToInboundSchedulesMethod.invoke(ansiMapper, invalidJSON, AnsiSchedule.class);
        });
    }

    /**
     * Test no content
     */
    @Test
    public void testNullValueMapStringToAnsiSchedules() throws Exception {
        Method stringToInboundSchedulesMethod = InboundToCanonicalMapper.class.getDeclaredMethod("stringToInboundSchedules", String.class, Class.class);
        stringToInboundSchedulesMethod.setAccessible(true);
        assertThrows(Exception.class, () -> stringToInboundSchedulesMethod.invoke(ansiMapper, "", AnsiSchedule.class));
    }

    /**
     * Test missing content as null
     */
    @Test
    public void missingContentMapStringToAnsiSchedules() throws Exception {
        Method stringToInboundSchedulesMethod = InboundToCanonicalMapper.class.getDeclaredMethod("stringToInboundSchedules", String.class, Class.class);
        stringToInboundSchedulesMethod.setAccessible(true);
        List<AnsiSchedule> ansiSchedules = (List<AnsiSchedule>) stringToInboundSchedulesMethod.invoke(ansiMapper, noPorts, AnsiSchedule.class);

        assertNotNull(ansiSchedules);
        assertNull(ansiSchedules.get(0).getPorts());
    }

    /**
     * Simple payload, positive test
     */
    @Test
    public void sampleMapAnsiToCanonical() throws Exception {
        addLookups();
        Method stringToInboundSchedulesMethod = InboundToCanonicalMapper.class.getDeclaredMethod("stringToInboundSchedules", String.class, Class.class);
        stringToInboundSchedulesMethod.setAccessible(true);
        List<AnsiSchedule> ansiSchedules = (List<AnsiSchedule>) stringToInboundSchedulesMethod.invoke(ansiMapper, simpleValidContent, AnsiSchedule.class);

        List<CanonicalSchedule> canonicalSchedules = ansiMapper.mapStringToCanonical(simpleValidContent, "id");

        assertNotNull(canonicalSchedules);
        assertEquals(canonicalSchedules.size(), 1);
        assertEquals(canonicalSchedules.get(0).getActionType(), CanonicalActionType.ORIGINAL.getAttribute());
        assertEquals(canonicalSchedules.get(0).getAlternateVoyageNumber(), ansiSchedules.get(0).getAlternateVoyageNumber());
        assertEquals(canonicalSchedules.get(0).getConveyanceReferenceNumber(), ansiSchedules.get(0).getConveyanceReferenceNumber());
        assertEquals(canonicalSchedules.get(0).getLloydsNumber(), ansiSchedules.get(0).getLloydsNumber());
        DateTimeFormatter df = DateTimeFormatter.ofPattern(DateResolver.INTERCHANGE_DATE_TIME_PATTERN.getAttribute());
        assertEquals(df.format(canonicalSchedules.get(0).getDocumentTimestamp()), ansiSchedules.get(0).getInterchangeTimestamp());
        assertEquals(canonicalSchedules.get(0).getScacCode(), ansiSchedules.get(0).getScacCode());
        assertEquals(canonicalSchedules.get(0).getServiceName(), ansiSchedules.get(0).getServiceName());
        assertEquals(canonicalSchedules.get(0).getVesselName(), ansiSchedules.get(0).getVesselName());
        assertEquals(canonicalSchedules.get(0).getVesselOwner(), ansiSchedules.get(0).getVesselOwner());
        assertEquals(canonicalSchedules.get(0).getVoyageNumber(), ansiSchedules.get(0).getVoyageNumber());
        assertEquals(canonicalSchedules.get(0).getPorts().size(), 1);
        assertEquals(canonicalSchedules.get(0).getPorts().get(0).getName(), geography.getLocationName());
        assertEquals(canonicalSchedules.get(0).getPorts().get(0).getUnLocCode(), ansiSchedules.get(0).getPorts().get(0).getUnLocCode());

        df = DateTimeFormatter.ofPattern(DateResolver.DATE_TIME_PATTERN.getAttribute());
        assertEquals(df.format(canonicalSchedules.get(0).getPorts().get(0).getDepartureDate()), ansiSchedules.get(0).getPorts().get(0).getDates().get(0).
                getDateValue());

        assertTrue(canonicalSchedules.get(0).getPorts().get(0).getActualDepartureIndicator());

    }

    /**
     * Complex payload, positive test
     */
    @Test
    public void complexMapAnsiToCanonical() throws IOException {
        List<CanonicalSchedule> canonicalSchedules = ansiMapper.mapStringToCanonical(complexValid, "id");

        assertNotNull(canonicalSchedules);
        assertEquals(canonicalSchedules.size(), 2);
    }

    /**
     * No ports positive test
     */
    @Test
    public void noPortsMapAnsiToCanonical() throws IOException {
        List<CanonicalSchedule> canonicalSchedules = ansiMapper.mapStringToCanonical(noPorts, "id");

        assertNotNull(canonicalSchedules);
        assertEquals(canonicalSchedules.size(), 1);
        assertNull(canonicalSchedules.get(0).getPorts());
    }

    /**
     * No port dates positive test
     */
    @Test
    public void noPortDatesMapAnsiToCanonical() throws IOException {
        List<CanonicalSchedule> canonicalSchedules = ansiMapper.mapStringToCanonical(noPortDates, "id");

        assertNotNull(canonicalSchedules);
        assertEquals(canonicalSchedules.size(), 1);
        assertEquals(canonicalSchedules.get(0).getPorts().size(), 1);
        assertNull(canonicalSchedules.get(0).getPorts().get(0).getDepartureDate());
        assertNull(canonicalSchedules.get(0).getPorts().get(0).getArrivalDate());
    }

    /**
     * invalid interchange
     */
    @Test
    public void invalidInterchangeDateMapAnsiToCanonical() throws IOException {
        List<CanonicalSchedule> canonicalSchedules = ansiMapper.mapStringToCanonical(invalidInterchangeDate, "id");

        assertNotNull(canonicalSchedules);
        assertEquals(canonicalSchedules.size(), 1);
        assertNull(canonicalSchedules.get(0).getDocumentTimestamp());
    }

    /**
     * invalid port date
     */
    @Test
    public void invalidPortDateMapAnsiToCanonical() throws IOException {
        List<CanonicalSchedule> canonicalSchedules = ansiMapper.mapStringToCanonical(invalidPortDatedContent, "id");

        assertNotNull(canonicalSchedules);
        assertEquals(canonicalSchedules.size(), 1);
        assertNull(canonicalSchedules.get(0).getPorts().get(0).getDepartureDate());
        assertNull(canonicalSchedules.get(0).getPorts().get(0).getArrivalDate());
    }

    /**
     * Simple schedule test using convenience method
     */
    @Test
    public void mapStringToAnsiSchedules() throws Exception {
        addLookups();
        Method stringToInboundSchedulesMethod = InboundToCanonicalMapper.class.getDeclaredMethod("stringToInboundSchedules", String.class, Class.class); stringToInboundSchedulesMethod.setAccessible(true); List<AnsiSchedule> ansiSchedules = (List<AnsiSchedule>) stringToInboundSchedulesMethod.invoke(ansiMapper, simpleValidContent, AnsiSchedule.class);

        List<CanonicalSchedule> canonicalSchedules = ansiMapper.mapStringToCanonical(simpleValidContent, "id");

        assertNotNull(canonicalSchedules);
        assertEquals(canonicalSchedules.size(), 1);
        assertEquals(canonicalSchedules.get(0).getActionType(), CanonicalActionType.ORIGINAL.getAttribute());
        assertEquals(canonicalSchedules.get(0).getAlternateVoyageNumber(), ansiSchedules.get(0).getAlternateVoyageNumber());
        assertEquals(canonicalSchedules.get(0).getConveyanceReferenceNumber(), ansiSchedules.get(0).getConveyanceReferenceNumber());
        assertEquals(canonicalSchedules.get(0).getLloydsNumber(), ansiSchedules.get(0).getLloydsNumber());
        DateTimeFormatter df = DateTimeFormatter.ofPattern(DateResolver.INTERCHANGE_DATE_TIME_PATTERN.getAttribute());
        assertEquals(df.format(canonicalSchedules.get(0).getDocumentTimestamp()), ansiSchedules.get(0).getInterchangeTimestamp());
        assertEquals(canonicalSchedules.get(0).getScacCode(), ansiSchedules.get(0).getScacCode());
        assertEquals(canonicalSchedules.get(0).getServiceName(), ansiSchedules.get(0).getServiceName());
        assertEquals(canonicalSchedules.get(0).getVesselName(), ansiSchedules.get(0).getVesselName());
        assertEquals(canonicalSchedules.get(0).getVesselOwner(), ansiSchedules.get(0).getVesselOwner());
        assertEquals(canonicalSchedules.get(0).getVoyageNumber(), ansiSchedules.get(0).getVoyageNumber());
        assertEquals(canonicalSchedules.get(0).getPorts().size(), 1);
        assertEquals(canonicalSchedules.get(0).getPorts().get(0).getName(), ansiSchedules.get(0).getPorts().get(0).getName());
        assertEquals(canonicalSchedules.get(0).getPorts().get(0).getUnLocCode(), ansiSchedules.get(0).getPorts().get(0).getUnLocCode());

        df = DateTimeFormatter.ofPattern(DateResolver.DATE_TIME_PATTERN.getAttribute());
        assertEquals(df.format(canonicalSchedules.get(0).getPorts().get(0).getDepartureDate()), ansiSchedules.get(0).getPorts().get(0).getDates().get(0).
                getDateValue());

        assertTrue(canonicalSchedules.get(0).getPorts().get(0).getActualDepartureIndicator());
    }

    /**
     * Invalid content test using convenience method
     */
    @Test
    public void invalidContentMapStringToAnsiSchedules() {
        assertThrows(Exception.class, () -> ansiMapper.mapStringToCanonical(invalidJSON, "id"));
    }

    /**
     * Test no schedules in content
     */
    @Test
    public void noSchedulesMapStringToAnsiSchedules() throws Exception {
        Method stringToInboundSchedulesMethod = InboundToCanonicalMapper.class.getDeclaredMethod("stringToInboundSchedules", String.class, Class.class);
        stringToInboundSchedulesMethod.setAccessible(true);
        assertThrows(Exception.class, () -> stringToInboundSchedulesMethod.invoke(ansiMapper, noSchedules, AnsiSchedule.class));
    }

    /**
     * Test empty schedule content
     */
    @Test
    public void emptyScheduleContentMapStringToAnsiSchedules() throws Exception {
        Method stringToInboundSchedulesMethod = InboundToCanonicalMapper.class.getDeclaredMethod("stringToInboundSchedules", String.class, Class.class);
        stringToInboundSchedulesMethod.setAccessible(true);
        assertThrows(Exception.class, () -> stringToInboundSchedulesMethod.invoke(ansiMapper, emptyContent, AnsiSchedule.class));
    }

    /**
     * Test no content
     */
    @Test
    public void testNoContentMapStringToAnsiSchedules() throws Exception {
        Method stringToInboundSchedulesMethod = InboundToCanonicalMapper.class.getDeclaredMethod("stringToInboundSchedules", String.class, Class.class);
        stringToInboundSchedulesMethod.setAccessible(true);
        assertThrows(Exception.class, () -> stringToInboundSchedulesMethod.invoke(ansiMapper, noContent, AnsiSchedule.class));
    }

    /**
     * Test two estimated departure dates
     */
    @Test
    public void twoEstimatedDepartureDateTypes() throws IOException {
        String content = twoDatesContent.replace("DATE-TYPE-1", "369").replace("DATE-TYPE-2", "369");

        List<CanonicalSchedule> canonicalSchedules = ansiMapper.mapStringToCanonical(content, "id");

        DateTimeFormatter df = DateTimeFormatter.ofPattern(DateResolver.DATE_TIME_PATTERN.getAttribute());
        assertEquals(df.format(canonicalSchedules.get(0).getPorts().get(0).getDepartureDate()), "201804041111");

        assertFalse(canonicalSchedules.get(0).getPorts().get(0).getActualDepartureIndicator());
    }

    /**
     * Test estimated and then actual dates
     */
    @Test
    public void estimatedThenActualDepartureDateTypes() throws IOException {
        String content = twoDatesContent.replace("DATE-TYPE-1", "369").replace("DATE-TYPE-2", "370");
        List<CanonicalSchedule> canonicalSchedules = ansiMapper.mapStringToCanonical(content, "id");

        DateTimeFormatter df = DateTimeFormatter.ofPattern(DateResolver.DATE_TIME_PATTERN.getAttribute());
        assertEquals(df.format(canonicalSchedules.get(0).getPorts().get(0).getDepartureDate()), "201804041111");

        assertTrue(canonicalSchedules.get(0).getPorts().get(0).getActualDepartureIndicator());
    }

    /**
     * Test actual, then estimated departure dates
     */
    @Test
    public void actualThenEstimatedDepartureDateTypes() throws IOException {
        String content = twoDatesContent.replace("DATE-TYPE-1", "370").replace("DATE-TYPE-2", "369");
        List<CanonicalSchedule> canonicalSchedules = ansiMapper.mapStringToCanonical(content, "id");

        DateTimeFormatter df = DateTimeFormatter.ofPattern(DateResolver.DATE_TIME_PATTERN.getAttribute());
        assertEquals(df.format(canonicalSchedules.get(0).getPorts().get(0).getDepartureDate()), "201804072222");

        assertTrue(canonicalSchedules.get(0).getPorts().get(0).getActualDepartureIndicator());
    }

    /**
     * Test two actual departure dates
     */
    @Test
    public void twoActualDepartureDateTypes() throws IOException {
        String content = twoDatesContent.replace("DATE-TYPE-1", "370").replace("DATE-TYPE-2", "370");
        List<CanonicalSchedule> canonicalSchedules = ansiMapper.mapStringToCanonical(content, "id");

        DateTimeFormatter df = DateTimeFormatter.ofPattern(DateResolver.DATE_TIME_PATTERN.getAttribute());
        assertEquals(df.format(canonicalSchedules.get(0).getPorts().get(0).getDepartureDate()), "201804041111");

        assertTrue(canonicalSchedules.get(0).getPorts().get(0).getActualDepartureIndicator());
    }

    /**
     * Test two estimated arrival dates
     */
    @Test
    public void twoEstimatedArrivalDateTypes() throws IOException {
        String content = twoDatesContent.replace("DATE-TYPE-1", "371").replace("DATE-TYPE-2", "371");
        List<CanonicalSchedule> canonicalSchedules = ansiMapper.mapStringToCanonical(content, "id");

        DateTimeFormatter df = DateTimeFormatter.ofPattern(DateResolver.DATE_TIME_PATTERN.getAttribute());
        assertEquals(df.format(canonicalSchedules.get(0).getPorts().get(0).getArrivalDate()), "201804041111");

        assertFalse(canonicalSchedules.get(0).getPorts().get(0).getActualArrivalIndicator());
    }

    /**
     * Test estimated then actual arrival dates
     */
    @Test
    public void estimatedThenActualArrivalDateTypes() throws IOException {
        String content = twoDatesContent.replace("DATE-TYPE-1", "371").replace("DATE-TYPE-2", "372");
        List<CanonicalSchedule> canonicalSchedules = ansiMapper.mapStringToCanonical(content, "id");

        DateTimeFormatter df = DateTimeFormatter.ofPattern(DateResolver.DATE_TIME_PATTERN.getAttribute());
        assertEquals(df.format(canonicalSchedules.get(0).getPorts().get(0).getArrivalDate()), "201804041111");

        assertTrue(canonicalSchedules.get(0).getPorts().get(0).getActualArrivalIndicator());
    }

    /**
     * Test actual, then estimated arrival dates
     */
    @Test
    public void actualThenEstimatedArrivalDateTypes() throws IOException {
        String content = twoDatesContent.replace("DATE-TYPE-1", "372").replace("DATE-TYPE-2", "371");
        List<CanonicalSchedule> canonicalSchedules = ansiMapper.mapStringToCanonical(content, "id");

        DateTimeFormatter df = DateTimeFormatter.ofPattern(DateResolver.DATE_TIME_PATTERN.getAttribute());
        assertEquals(df.format(canonicalSchedules.get(0).getPorts().get(0).getArrivalDate()), "201804072222");

        assertTrue(canonicalSchedules.get(0).getPorts().get(0).getActualArrivalIndicator());
    }

    /**
     * Test two actual arrival dates
     */
    @Test
    public void twoActualArrivalDateTypes() throws IOException {
        String content = twoDatesContent.replace("DATE-TYPE-1", "372").replace("DATE-TYPE-2", "372");
        List<CanonicalSchedule> canonicalSchedules = ansiMapper.mapStringToCanonical(content, "id");

        DateTimeFormatter df = DateTimeFormatter.ofPattern(DateResolver.DATE_TIME_PATTERN.getAttribute());
        assertEquals(df.format(canonicalSchedules.get(0).getPorts().get(0).getArrivalDate()), "201804041111");

        assertTrue(canonicalSchedules.get(0).getPorts().get(0).getActualArrivalIndicator());
    }

    /**
     * Test invalid dat types
     */
    @Test
    public void twoInvalidDateTypes() throws IOException {
        String content = twoDatesContent.replace("DATE-TYPE-1", "444").replace("DATE-TYPE-2", "555");
        List<CanonicalSchedule> canonicalSchedules = ansiMapper.mapStringToCanonical(content, "id");

        assertNull(canonicalSchedules.get(0).getPorts().get(0).getArrivalDate());
        assertNull(canonicalSchedules.get(0).getPorts().get(0).getDepartureDate());
    }

    /**
     * Test invalid port type
     */
    @Test
    public void testInvalidPortType() throws IOException {
        List<CanonicalSchedule> canonicalSchedules = ansiMapper.mapStringToCanonical(invalidPortType, "id");

        assertNull(canonicalSchedules.get(0).getPorts().get(0).getPortType());
    }

}



