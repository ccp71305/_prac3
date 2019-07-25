package com.inttra.mercury.oceanschedules.enrichment;

import com.inttra.mercury.oceanschedules.client.networkservices.geography.GeographyClient;
import com.inttra.mercury.oceanschedules.service.CutoffOffsetService;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for ElasticSearchScheduleEnrichmentFunction
 */
@RunWith(JMockit.class)
public class ElasticSearchScheduleEnrichmentFunctionTest {

    private ElasticSearchScheduleEnrichmentFunction elasticSearchScheduleEnrichmentFunction;
    private ElasticSearchScheduleEnrichmentFunctionMockUp elasticSearchScheduleEnrichmentFunctionMockUp;

    @Mocked
    private GeographyClient geographyClient;

    @Mocked
    private CutoffOffsetService cutoffOffsetService;

    public ElasticSearchScheduleEnrichmentFunctionTest() {
    }

    @Before
    public void setUp() {
        elasticSearchScheduleEnrichmentFunction = new ElasticSearchScheduleEnrichmentFunction(
                geographyClient, cutoffOffsetService);
        elasticSearchScheduleEnrichmentFunctionMockUp =
                new ElasticSearchScheduleEnrichmentFunctionMockUp();
    }

    @Test
    public void accept() {
        // do nothing for now. Class will soon be removed
    }
}
