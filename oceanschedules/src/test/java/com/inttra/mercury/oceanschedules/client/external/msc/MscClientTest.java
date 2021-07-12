package com.inttra.mercury.oceanschedules.client.external.msc;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.client.external.msc.auth.MscAuthClient;
import com.inttra.mercury.oceanschedules.client.external.msc.model.MSCScheduleRoot;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.model.InttraLeg;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.util.SharedConstants;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import javax.ws.rs.HttpMethod;
import javax.ws.rs.client.Client;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedMap;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertNull;


@RunWith(JMockit.class)
public class MscClientTest {

  private static final String mscResponseString =
      "{\n"
          + "    \"MSCSchedule\": {\n"
          + "        \"Transactions\": [\n"
          + "            {\n"
          + "                \"Schedules\": [\n"
          + "                    {\n"
          + "                        \"Voyages\": [\n"
          + "                            {\n"
          + "                                \"Type\": \"CommercialVoyage\",\n"
          + "                                \"Description\": \"125E\",\n"
          + "                                \"SeqNo\": 1,\n"
          + "                                \"SeqNoSpecified\": true\n"
          + "                            }\n"
          + "                        ],\n"
          + "                        \"TransportationMeansCode\": \"8203\",\n"
          + "                        \"TransportationMeansName\": \"MATHILDE MAERSK\",\n"
          + "                        \"IMONumber\": \"9632179\",\n"
          + "                        \"Carrier\": {\n"
          + "                            \"Code\": \"MSCU\"\n"
          + "                        },\n"
          + "                        \"Service\": {\n"
          + "                            \"Description\": \"SILK\"\n"
          + "                        },\n"
          + "                        \"Calls\": [\n"
          + "                            {\n"
          + "                                \"Type\": \"POL\",\n"
          + "                                \"Code\": \"NLRTM\",\n"
          + "                                \"Name\": \"ROTTERDAM\",\n"
          + "                                \"EHF\": {\n"
          + "                                    \"Description\": \"APM TERMINALS MAASVLAKTE II B.V.\"\n"
          + "                                },\n"
          + "                                \"CallDates\": [\n"
          + "                                    {\n"
          + "                                        \"Type\": \"ETD\",\n"
          + "                                        \"CallDateTime\": \"2021-07-10T13:00:00\",\n"
          + "                                        \"SeqNo\": 1,\n"
          + "                                        \"SeqNoSpecified\": true\n"
          + "                                    },\n"
          + "                                    {\n"
          + "                                        \"Type\": \"CYCUTOFF\",\n"
          + "                                        \"CallDateTime\": \"2021-07-03T23:00:00\",\n"
          + "                                        \"SeqNo\": 2,\n"
          + "                                        \"SeqNoSpecified\": true\n"
          + "                                    },\n"
          + "                                    {\n"
          + "                                        \"Type\": \"REFCUTOFF\",\n"
          + "                                        \"CallDateTime\": \"2021-07-03T23:00:00\",\n"
          + "                                        \"SeqNo\": 3,\n"
          + "                                        \"SeqNoSpecified\": true\n"
          + "                                    },\n"
          + "                                    {\n"
          + "                                        \"Type\": \"DCCUTOFF\",\n"
          + "                                        \"CallDateTime\": \"2021-07-01T16:00:00\",\n"
          + "                                        \"SeqNo\": 4,\n"
          + "                                        \"SeqNoSpecified\": true\n"
          + "                                    },\n"
          + "                                    {\n"
          + "                                        \"Type\": \"SI\",\n"
          + "                                        \"CallDateTime\": \"2021-07-02T15:00:00\",\n"
          + "                                        \"SeqNo\": 5,\n"
          + "                                        \"SeqNoSpecified\": true\n"
          + "                                    },\n"
          + "                                    {\n"
          + "                                        \"Type\": \"VGM\",\n"
          + "                                        \"CallDateTime\": \"2021-07-02T15:00:00\",\n"
          + "                                        \"SeqNo\": 6,\n"
          + "                                        \"SeqNoSpecified\": true\n"
          + "                                    }\n"
          + "                                ],\n"
          + "                                \"DepartureEHFSMDGCode\": \"NLMVII\",\n"
          + "                                \"SeqNo\": 1,\n"
          + "                                \"SeqNoSpecified\": true\n"
          + "                            },\n"
          + "                            {\n"
          + "                                \"Type\": \"POD\",\n"
          + "                                \"Code\": \"MYTPP\",\n"
          + "                                \"Name\": \"TANJUNG PELEPAS\",\n"
          + "                                \"EHF\": {\n"
          + "                                    \"Description\": \"PELABUHAN TANJUNG PELEPAS TERMINAL\"\n"
          + "                                },\n"
          + "                                \"CallDates\": [\n"
          + "                                    {\n"
          + "                                        \"Type\": \"ETA\",\n"
          + "                                        \"CallDateTime\": \"2021-07-28T23:00:00\",\n"
          + "                                        \"SeqNo\": 1,\n"
          + "                                        \"SeqNoSpecified\": true\n"
          + "                                    }\n"
          + "                                ],\n"
          + "                                \"ArrivalEHFSMDGCode\": \"PTP\",\n"
          + "                                \"SeqNo\": 2,\n"
          + "                                \"SeqNoSpecified\": true\n"
          + "                            }\n"
          + "                        ],\n"
          + "                        \"SeqNo\": 1,\n"
          + "                        \"SeqNoSpecified\": true\n"
          + "                    },\n"
          + "                    {\n"
          + "                        \"Voyages\": [\n"
          + "                            {\n"
          + "                                \"Type\": \"CommercialVoyage\",\n"
          + "                                \"Description\": \"FC127R\",\n"
          + "                                \"SeqNo\": 1,\n"
          + "                                \"SeqNoSpecified\": true\n"
          + "                            }\n"
          + "                        ],\n"
          + "                        \"TransportationMeansCode\": \"5693\",\n"
          + "                        \"TransportationMeansName\": \"BOMAR RESILIENT\",\n"
          + "                        \"IMONumber\": \"9240873\",\n"
          + "                        \"Carrier\": {\n"
          + "                            \"Code\": \"MSCU\"\n"
          + "                        },\n"
          + "                        \"Service\": {\n"
          + "                            \"Description\": \"CAPRICORN SERVICE\"\n"
          + "                        },\n"
          + "                        \"Calls\": [\n"
          + "                            {\n"
          + "                                \"Type\": \"POL\",\n"
          + "                                \"Code\": \"MYTPP\",\n"
          + "                                \"Name\": \"TANJUNG PELEPAS\",\n"
          + "                                \"EHF\": {\n"
          + "                                    \"Description\": \"PELABUHAN TANJUNG PELEPAS TERMINAL\"\n"
          + "                                },\n"
          + "                                \"CallDates\": [\n"
          + "                                    {\n"
          + "                                        \"Type\": \"ETD\",\n"
          + "                                        \"CallDateTime\": \"2021-07-30T11:30:00\",\n"
          + "                                        \"SeqNo\": 1,\n"
          + "                                        \"SeqNoSpecified\": true\n"
          + "                                    },\n"
          + "                                    {\n"
          + "                                        \"Type\": \"CYCUTOFF\",\n"
          + "                                        \"CallDateTime\": \"2021-07-03T23:00:00\",\n"
          + "                                        \"SeqNo\": 2,\n"
          + "                                        \"SeqNoSpecified\": true\n"
          + "                                    },\n"
          + "                                    {\n"
          + "                                        \"Type\": \"REFCUTOFF\",\n"
          + "                                        \"CallDateTime\": \"2021-07-03T23:00:00\",\n"
          + "                                        \"SeqNo\": 3,\n"
          + "                                        \"SeqNoSpecified\": true\n"
          + "                                    },\n"
          + "                                    {\n"
          + "                                        \"Type\": \"DCCUTOFF\",\n"
          + "                                        \"CallDateTime\": \"2021-07-01T16:00:00\",\n"
          + "                                        \"SeqNo\": 4,\n"
          + "                                        \"SeqNoSpecified\": true\n"
          + "                                    },\n"
          + "                                    {\n"
          + "                                        \"Type\": \"SI\",\n"
          + "                                        \"CallDateTime\": \"2021-07-02T15:00:00\",\n"
          + "                                        \"SeqNo\": 5,\n"
          + "                                        \"SeqNoSpecified\": true\n"
          + "                                    },\n"
          + "                                    {\n"
          + "                                        \"Type\": \"VGM\",\n"
          + "                                        \"CallDateTime\": \"2021-07-02T15:00:00\",\n"
          + "                                        \"SeqNo\": 6,\n"
          + "                                        \"SeqNoSpecified\": true\n"
          + "                                    }\n"
          + "                                ],\n"
          + "                                \"DepartureEHFSMDGCode\": \"PTP\",\n"
          + "                                \"SeqNo\": 1,\n"
          + "                                \"SeqNoSpecified\": true\n"
          + "                            },\n"
          + "                            {\n"
          + "                                \"Type\": \"POD\",\n"
          + "                                \"Code\": \"AUMEL\",\n"
          + "                                \"Name\": \"MELBOURNE\",\n"
          + "                                \"EHF\": {\n"
          + "                                    \"Description\": \"PATRICK MELBOURNE EAST SWANSON TERMINAL\"\n"
          + "                                },\n"
          + "                                \"CallDates\": [\n"
          + "                                    {\n"
          + "                                        \"Type\": \"ETA\",\n"
          + "                                        \"CallDateTime\": \"2021-08-15T15:00:00\",\n"
          + "                                        \"SeqNo\": 1,\n"
          + "                                        \"SeqNoSpecified\": true\n"
          + "                                    }\n"
          + "                                ],\n"
          + "                                \"ArrivalEHFSMDGCode\": \"ASES1\",\n"
          + "                                \"SeqNo\": 2,\n"
          + "                                \"SeqNoSpecified\": true\n"
          + "                            }\n"
          + "                        ],\n"
          + "                        \"SeqNo\": 2,\n"
          + "                        \"SeqNoSpecified\": true\n"
          + "                    }\n"
          + "                ],\n"
          + "                \"SeqNo\": 1,\n"
          + "                \"SeqNoSpecified\": true\n"
          + "            }\n"
          + "        ]\n"
          + "    }\n"
          + "}";
    private static final ObjectMapper mapper = new ObjectMapper();
    private static final DateTimeFormatter scheduleFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    String MSCU = "MSCU";
    String URI = "http://msc.com/api";

    @Mocked
    Client client;

    @Mocked
    ElasticSearchClient elasticSearchClient;

    ExternalServiceDefinition externalServiceDefinition;
    MscClient mscClient;
    MscAuthClient mscAuthClient;
    OceanSchedulesConfig osConfig;
    MSCScheduleRoot mscResponse;

    @Before
    public void setUp() throws Exception {
        externalServiceDefinition = new ExternalServiceDefinition();
        externalServiceDefinition.setMethod(HttpMethod.GET);
        externalServiceDefinition.setName("msc");
        externalServiceDefinition.setRetry(1);
        externalServiceDefinition.setScacs(Arrays.asList(MSCU));
        externalServiceDefinition.setUri(URI);
        osConfig = new OceanSchedulesConfig();
        mscAuthClient = new MscAuthClient(client, osConfig);
        mscClient = new MscClient(externalServiceDefinition, client, elasticSearchClient, mscAuthClient);

        mscResponse = mapper.readValue(mscResponseString, new TypeReference<MSCScheduleRoot>(){});
    }

    @Test
    public void validMapInputQueryParamsToCarrierRequestQueryParams() {
        String origin = "ORIGIN";
        String dest = "DESTINATION";
        String searchDate = "2021-07-01";
        String toDate = "2021-07-08";
        int weeksOut = 1;
        Map<String, Object> userRequest = buildRequest(origin, dest, searchDate, weeksOut);
        MultivaluedMap<String, Object> mscRequest = mscClient.mapInputQueryParamsToCarrierRequestQueryParams(userRequest);
        assertEquals(origin,mscRequest.getFirst(MscClient.MSC_ORIGIN_PORT));
        assertEquals(dest, mscRequest.getFirst(MscClient.MSC_DESTINATION_PORT));
        assertEquals(searchDate, mscRequest.getFirst(MscClient.MSC_SEARCH_FROM_DATE).toString());
        assertEquals(toDate, mscRequest.getFirst(MscClient.MSC_SEARCH_TO_DATE).toString());
    }

    @Test
    public void getResponseType() {
        GenericType<MSCScheduleRoot> expectedType = new GenericType<MSCScheduleRoot>() {};
        Object responseType = mscClient.getResponseType();
        assertEquals(expectedType, responseType);
    }

    @Test
    public void validMapCarrierResponseToSchedules() {
        List<InttraSchedule> schedules = mscClient.mapCarrierResponseToSchedules(mscResponse);

        InttraSchedule schedule = schedules.get(0);
        assertEquals(mscResponse.getMscSchedule().getTransactions().size(), schedules.size());
        assertEquals(MSCU, schedule.getScac());
        assertEquals("SILK", schedule.getServiceName());
        assertEquals("MATHILDE MAERSK", schedule.getVesselName());
        assertEquals("125E", schedule.getVoyageNumber());
        assertEquals("9632179", schedule.getImoNumber());
        assertEquals("NLRTM", schedule.getOriginUnloc());
        assertEquals("APM TERMINALS MAASVLAKTE II B.V.", schedule.getOriginTerminal());
        assertEquals("AUMEL", schedule.getDestinationUnloc());
        assertEquals("PATRICK MELBOURNE EAST SWANSON TERMINAL", schedule.getDestinationTerminal());
        assertEquals("2021-07-10 13:00:00", schedule.getOriginDepartureDate().format(scheduleFormatter));
        assertEquals("2021-08-15 15:00:00", schedule.getDestinationArrivalDate().format(scheduleFormatter));
        assertEquals("2021-07-03 23:00:00", schedule.getTerminalCutoff().format(scheduleFormatter));
        assertNull(schedule.getTotalDuration());
        assertEquals("transshipment", schedule.getScheduleType());
    }

    @Test
    public void validLegMapCarrierResponseToSchedules() {
        List<InttraSchedule> schedules = mscClient.mapCarrierResponseToSchedules(mscResponse);
        InttraSchedule schedule = schedules.get(0);
        assertEquals(mscResponse.getMscSchedule().getTransactions().get(0).getSchedules().size(), schedule.getLegs().size());

        InttraLeg inttraLeg = schedule.getLegs().get(0);
        assertEquals(1, inttraLeg.getSequence().intValue());
        assertEquals("9632179", inttraLeg.getTransportID());
        assertEquals("SILK", inttraLeg.getServiceName());
        assertEquals("MATHILDE MAERSK", inttraLeg.getTransportName());
        assertEquals(SharedConstants.LINER, inttraLeg.getTransportType());
        assertEquals("125E", inttraLeg.getConveyanceNumber());
        assertEquals("NLRTM", inttraLeg.getDepartureUnloc());
        assertEquals("APM TERMINALS MAASVLAKTE II B.V.", inttraLeg.getDepartureTerminal());
        assertEquals("2021-07-10 13:00:00", inttraLeg.getDepartureDate().format(scheduleFormatter));
        assertEquals("MYTPP", inttraLeg.getArrivalUnloc());
        assertEquals("PELABUHAN TANJUNG PELEPAS TERMINAL", inttraLeg.getArrivalTerminal());
        assertEquals("2021-07-28 23:00:00", inttraLeg.getArrivalDate().format(scheduleFormatter));
        assertFalse(inttraLeg.getTransshipmentIndicator());
        assertNull(inttraLeg.getTransitDuration());

        inttraLeg = schedule.getLegs().get(1);
        assertEquals(2, inttraLeg.getSequence().intValue());
        assertEquals("9240873", inttraLeg.getTransportID());
        assertEquals("CAPRICORN SERVICE", inttraLeg.getServiceName());
        assertEquals("BOMAR RESILIENT", inttraLeg.getTransportName());
        assertEquals(SharedConstants.LINER, inttraLeg.getTransportType());
        assertEquals("FC127R", inttraLeg.getConveyanceNumber());
        assertEquals("MYTPP", inttraLeg.getDepartureUnloc());
        assertEquals("PELABUHAN TANJUNG PELEPAS TERMINAL", inttraLeg.getDepartureTerminal());
        assertEquals("2021-07-30 11:30:00", inttraLeg.getDepartureDate().format(scheduleFormatter));
        assertEquals("AUMEL", inttraLeg.getArrivalUnloc());
        assertEquals("PATRICK MELBOURNE EAST SWANSON TERMINAL", inttraLeg.getArrivalTerminal());
        assertEquals("2021-08-15 15:00:00", inttraLeg.getArrivalDate().format(scheduleFormatter));
        assertTrue(inttraLeg.getTransshipmentIndicator());
        assertNull(inttraLeg.getTransitDuration());
    }

    @Test
    public void invalidDepartureDate() throws IOException {
        String invalidMscResponseString = mscResponseString.replace("2021-07-10T13:00:00", "2019");
        MSCScheduleRoot invalidMscResponse = mapper.readValue(invalidMscResponseString, new TypeReference<MSCScheduleRoot>(){});
        List<InttraSchedule> schedules = mscClient.mapCarrierResponseToSchedules(invalidMscResponse);
        assertNull(schedules.get(0).getLegs().get(0).getDepartureDate());
    }

    private Map<String, Object> buildRequest(String origin,
                                             String destination,
                                             String searchDate,
                                             int weeksOut) {
        Map<String, Object> inputQueryParam = new HashMap<>();
        inputQueryParam.put(SharedConstants.ORIGIN_PORT, origin);
        inputQueryParam.put(SharedConstants.DESTINATION_PORT, destination);
        inputQueryParam.put(SharedConstants.SEARCH_DATE, searchDate);
        inputQueryParam.put(SharedConstants.WEEKS_OUT, weeksOut);
        return inputQueryParam;
    }
}
