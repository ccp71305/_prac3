package com.inttra.mercury.oceanschedules.enrichment;

import com.inttra.mercury.oceanschedules.client.networkservices.geography.GeographyClient;
import com.inttra.mercury.oceanschedules.service.CutoffOffsetService;
import mockit.Mocked;
import org.junit.Before;

/**
 * Test class for ElasticSearchScheduleEnrichmentFunction
 */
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
}
