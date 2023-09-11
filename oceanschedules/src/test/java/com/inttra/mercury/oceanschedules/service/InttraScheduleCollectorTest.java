package com.inttra.mercury.oceanschedules.service;

import com.google.common.collect.Sets;
import com.inttra.mercury.oceanschedules.client.external.ExternalClient;
import com.inttra.mercury.oceanschedules.client.external.ExternalClientFactory;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.model.InttraLeg;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;
import org.slf4j.MDC;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.inttra.mercury.oceanschedules.util.SharedConstants.DIRECT_ONLY;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ENRICH_SCAC_CODE_SET;
import static org.junit.Assert.assertEquals;

public class InttraScheduleCollectorTest {
    private final String EXTERNAL_SERVICE_NAME = "name";
    private final String SCAC = "scac";

    @Mocked
    private MDC mdc;

    @Mocked
    private ElasticSearchClient elasticSearchClient;

    @Mocked
    private ExternalClientFactory externalClientFactory;

    @Mocked
    private ExternalClient externalClient;

    private InttraScheduleCollector inttraScheduleCollector;
    private Map<String, Object> validatedInputQueryParams;


    @Before
    public void setUp() throws Exception {
        new Expectations() {{
            externalClientFactory.getExternalClient(anyString); result = externalClient;
        }};
        validatedInputQueryParams = buildRequest(SCAC);
        inttraScheduleCollector = new InttraScheduleCollector(elasticSearchClient, createConfig(), externalClientFactory);
    }

    @Test
    public void getDistinctSchedules() {
        List<InttraSchedule> externalSchedules = Arrays.asList(createInttraSchedule(), createInttraSchedule(), createInttraSchedule());
        new Expectations() {{
            externalClientFactory.containsScac(anyString); result = true;
            externalClient.getSchedules((Map<String, Object>)any); result = externalSchedules;
        }};
        List<InttraSchedule> actualSchedules = inttraScheduleCollector.getSchedules(validatedInputQueryParams);
        assertEquals(1, actualSchedules.size());
        assertEquals(externalSchedules.get(0), actualSchedules.get(0));
    }

    @Test
    public void getDistinctSchedulesPart2() {
        InttraSchedule schedule = createInttraSchedule();
        schedule.setImoNumber("IMO");
        List<InttraSchedule> externalSchedules = Arrays.asList(schedule, createInttraSchedule(), createInttraSchedule(), createInttraSchedule());
        new Expectations() {{
            externalClientFactory.containsScac(anyString); result = true;
            externalClient.getSchedules((Map<String, Object>)any); result = externalSchedules;
        }};
        List<InttraSchedule> actualSchedules = inttraScheduleCollector.getSchedules(validatedInputQueryParams);
        assertEquals(2, actualSchedules.size());
    }

    @Test
    public void getDirectOnlyWithLegs() {
        InttraSchedule schedule = createInttraSchedule();
        schedule.setLegs(List.of(new InttraLeg()));
        schedule.setImoNumber("IMO");

        InttraSchedule schedule2 = createInttraSchedule();
        schedule2.setImoNumber("IMO2");

        List<InttraSchedule> externalSchedules = Arrays.asList(schedule, schedule2);
        Map<String, Object> localValidatedInputQueryParams = buildRequest(SCAC);
        localValidatedInputQueryParams.put(DIRECT_ONLY, Boolean.TRUE);

        new Expectations() {{
            externalClientFactory.containsScac(anyString); result = true;
            externalClient.getSchedules((Map<String, Object>)any); result = externalSchedules;
        }};
        List<InttraSchedule> actualSchedules = inttraScheduleCollector.getSchedules(localValidatedInputQueryParams);
        assertEquals(1, actualSchedules.size());
        assertEquals("IMO2", actualSchedules.get(0).getImoNumber());
    }

    @Test
    public void getDirectOnlyWithEmptyLegs() {
        InttraSchedule schedule = createInttraSchedule();
        schedule.setLegs(new ArrayList<>());
        schedule.setImoNumber("IMO");

        InttraSchedule schedule2 = createInttraSchedule();
        schedule2.setImoNumber("IMO2");

        List<InttraSchedule> externalSchedules = Arrays.asList(schedule, schedule2);
        Map<String, Object> localValidatedInputQueryParams = buildRequest(SCAC);
        localValidatedInputQueryParams.put(DIRECT_ONLY, Boolean.TRUE);

        new Expectations() {{
            externalClientFactory.containsScac(anyString); result = true;
            externalClient.getSchedules((Map<String, Object>)any); result = externalSchedules;
        }};
        List<InttraSchedule> actualSchedules = inttraScheduleCollector.getSchedules(localValidatedInputQueryParams);
        assertEquals(2, actualSchedules.size());
    }

    private OceanSchedulesConfig createConfig() {
        OceanSchedulesConfig config = new OceanSchedulesConfig();
        ExternalServiceDefinition externalServiceDefinition = new ExternalServiceDefinition();
        externalServiceDefinition.setName(EXTERNAL_SERVICE_NAME);
        externalServiceDefinition.setScacs(Arrays.asList(SCAC));
        config.setExternalServiceDefinitions(Arrays.asList(externalServiceDefinition));
        return config;
    }

    private Map<String, Object> buildRequest(String scac) {
        Map<String, Object> map = new HashMap<>();
        map.put(ENRICH_SCAC_CODE_SET, Sets.newHashSet(scac));
        return map;
    }

    private InttraSchedule createInttraSchedule() {
        InttraSchedule inttraSchedule = new InttraSchedule();
        inttraSchedule.setCarrierName(SCAC);
        inttraSchedule.setDestinationArrivalDate(LocalDateTime.of(2020, 2, 1, 1, 1, 1, 1));
        inttraSchedule.setDestinationUnloc("DEST");
        inttraSchedule.setOriginDepartureDate(LocalDateTime.of(2020, 1, 1, 1, 1, 1, 1));
        inttraSchedule.setOriginUnloc("ORIG");
        inttraSchedule.setScac(SCAC);
        inttraSchedule.setVesselName("Vessel");
        return inttraSchedule;
    }
}