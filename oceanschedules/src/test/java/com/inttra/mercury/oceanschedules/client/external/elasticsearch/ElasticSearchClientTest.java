package com.inttra.mercury.oceanschedules.client.external.elasticsearch;

import com.google.common.collect.Sets;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.CarrierData;
import com.inttra.mercury.oceanschedules.config.ElasticSearchConfig;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.service.CarrierService;
import io.searchbox.client.JestClient;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.*;

import static com.inttra.mercury.oceanschedules.util.SharedConstants.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ElasticSearchClientTest {

    @Mock
    private JestClient jestClient;

    @Mock
    private OceanSchedulesConfig config;

    @Mock
    private ElasticSearchConfig elasticSearchConfig;

    @Mock
    private CarrierService carrierService;

    @Mock
    private SearchResult searchResult;

    private ElasticSearchClient elasticSearchClient;

    @BeforeEach
    void setUp() {
        elasticSearchClient = new ElasticSearchClient(jestClient, config, carrierService);
        when(config.getElasticSearchConfig()).thenReturn(elasticSearchConfig);
        when(elasticSearchConfig.getOceanschedulesIndex()).thenReturn("oceanschedules-index");
    }

    @Test
    void testGetSchedules_Success() throws IOException {
        // Arrange
        Map<String, Object> inputQueryParams = createInputQueryParams();
        setupCarrierService();
        setupSuccessfulSearchResult();

        // Act
        List<InttraSchedule> result = elasticSearchClient.getSchedules(inputQueryParams);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(jestClient).execute(any(Search.class));
    }

    @Test
    void testGetSchedules_EmptyResult() throws IOException {
        // Arrange
        Map<String, Object> inputQueryParams = createInputQueryParams();
        setupCarrierService();
        when(searchResult.isSucceeded()).thenReturn(true);
        when(searchResult.getTotal()).thenReturn(0L);
        when(searchResult.getSourceAsStringList()).thenReturn(Collections.emptyList());
        when(jestClient.execute(any(Search.class))).thenReturn(searchResult);

        // Act
        List<InttraSchedule> result = elasticSearchClient.getSchedules(inputQueryParams);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetSchedules_SearchFailed() throws IOException {
        // Arrange
        Map<String, Object> inputQueryParams = createInputQueryParams();
        setupCarrierService();
        when(searchResult.isSucceeded()).thenReturn(false);
        when(searchResult.getErrorMessage()).thenReturn("ES error");
        when(jestClient.execute(any(Search.class))).thenReturn(searchResult);

        // Act
        List<InttraSchedule> result = elasticSearchClient.getSchedules(inputQueryParams);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetSchedules_IOException() throws IOException {
        // Arrange
        Map<String, Object> inputQueryParams = createInputQueryParams();
        setupCarrierService();
        when(jestClient.execute(any(Search.class))).thenThrow(new IOException("Connection error"));

        // Act
        List<InttraSchedule> result = elasticSearchClient.getSchedules(inputQueryParams);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetSchedules_CarrierIdNotFound() {
        // Arrange
        Map<String, Object> inputQueryParams = createInputQueryParams();
        CarrierData carrierData = new CarrierData();
        carrierData.setCarrierId(null); // No carrier ID
        lenient().when(config.getElasticSearchConfig()).thenReturn(elasticSearchConfig);
        lenient().when(elasticSearchConfig.getOceanschedulesIndex()).thenReturn("oceanschedules-index");
        when(carrierService.getCarrierByScacCode("MAEU")).thenReturn(carrierData);

        // Act
        List<InttraSchedule> result = elasticSearchClient.getSchedules(inputQueryParams);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetSchedulesForExternalApiFailure_Success() throws IOException {
        // Arrange
        Map<String, Object> externalApiQueryParams = createExternalApiQueryParams();
        setupCarrierService();
        setupSuccessfulSearchResult();

        // Act
        List<InttraSchedule> result = elasticSearchClient.getSchedulesForExternalApiFailure(externalApiQueryParams);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(jestClient).execute(any(Search.class));
    }

    @Test
    void testGetSchedulesForExternalApiFailure_CarrierIdNotFound() {
        // Arrange
        Map<String, Object> externalApiQueryParams = createExternalApiQueryParams();
        CarrierData carrierData = new CarrierData();
        carrierData.setCarrierId(""); // Empty carrier ID
        lenient().when(config.getElasticSearchConfig()).thenReturn(elasticSearchConfig);
        lenient().when(elasticSearchConfig.getOceanschedulesIndex()).thenReturn("oceanschedules-index");
        when(carrierService.getCarrierByScacCode("MAEU")).thenReturn(carrierData);

        // Act
        List<InttraSchedule> result = elasticSearchClient.getSchedulesForExternalApiFailure(externalApiQueryParams);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetSchedules_DepartureDateType() throws IOException {
        // Arrange
        Map<String, Object> inputQueryParams = createInputQueryParams();
        inputQueryParams.put(SEARCH_DATE_TYPE, "ByDepartureDate");
        setupCarrierService();
        setupSuccessfulSearchResult();

        // Act
        List<InttraSchedule> result = elasticSearchClient.getSchedules(inputQueryParams);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        
        ArgumentCaptor<Search> searchCaptor = ArgumentCaptor.forClass(Search.class);
        verify(jestClient).execute(searchCaptor.capture());
        
        String esQuery = searchCaptor.getValue().getData(null);
        assertTrue(esQuery.contains("originDepartureDate.keyword"));
    }

    @Test
    void testGetSchedules_ArrivalDateType() throws IOException {
        // Arrange
        Map<String, Object> inputQueryParams = createInputQueryParams();
        inputQueryParams.put(SEARCH_DATE_TYPE, "ByArrivalDate");
        setupCarrierService();
        setupSuccessfulSearchResult();

        // Act
        List<InttraSchedule> result = elasticSearchClient.getSchedules(inputQueryParams);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        
        ArgumentCaptor<Search> searchCaptor = ArgumentCaptor.forClass(Search.class);
        verify(jestClient).execute(searchCaptor.capture());
        
        String esQuery = searchCaptor.getValue().getData(null);
        assertTrue(esQuery.contains("destinationArrivalDate.keyword"));
    }

    @Test
    void testGetSchedules_WithTransshipmentScheduleType() throws IOException {
        // Arrange
        Map<String, Object> inputQueryParams = createInputQueryParams();
        setupCarrierService();
        
        String scheduleJson = createScheduleJsonWithLegs();
        when(searchResult.isSucceeded()).thenReturn(true);
        when(searchResult.getTotal()).thenReturn(1L);
        when(searchResult.getSourceAsStringList()).thenReturn(Collections.singletonList(scheduleJson));
        when(jestClient.execute(any(Search.class))).thenReturn(searchResult);

        // Act
        List<InttraSchedule> result = elasticSearchClient.getSchedules(inputQueryParams);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(TRANSSHIPMENT, result.get(0).getScheduleType());
    }

    // Helper methods
    private Map<String, Object> createInputQueryParams() {
        Map<String, Object> params = new HashMap<>();
        params.put(ENRICH_SCAC_CODE_SET, Sets.newHashSet("MAEU"));
        params.put(ENRICH_ORIGIN_UNLOC_SET, Sets.newHashSet("USNYC"));
        params.put(ENRICH_DESTINATION_UNLOC_SET, Sets.newHashSet("CNSHA"));
        params.put(SEARCH_DATE, "2025-01-01");
        params.put(SEARCH_DATE_TYPE, "ByDepartureDate");
        params.put(WEEKS_OUT, 4);
        return params;
    }

    private Map<String, Object> createExternalApiQueryParams() {
        Map<String, Object> params = new HashMap<>();
        params.put(SCACS, "MAEU");
        params.put(ORIGIN_PORT, "USNYC");
        params.put(DESTINATION_PORT, "CNSHA");
        params.put(SEARCH_DATE, "2025-01-01");
        params.put(SEARCH_DATE_TYPE, "ByDepartureDate");
        params.put(WEEKS_OUT, 4);
        return params;
    }

    private void setupCarrierService() {
        CarrierData carrierData = new CarrierData();
        carrierData.setCarrierId("123");
        carrierData.setScacCode("MAEU");
        when(carrierService.getCarrierByScacCode("MAEU")).thenReturn(carrierData);
    }

    private void setupSuccessfulSearchResult() throws IOException {
        String scheduleJson = createScheduleJson();
        when(searchResult.isSucceeded()).thenReturn(true);
        when(searchResult.getTotal()).thenReturn(1L);
        when(searchResult.getSourceAsStringList()).thenReturn(Collections.singletonList(scheduleJson));
        when(jestClient.execute(any(Search.class))).thenReturn(searchResult);
    }

    private String createScheduleJson() {
        return "{\n" +
                "  \"scac\": \"MAEU\",\n" +
                "  \"carrierName\": \"Maersk Line\",\n" +
                "  \"serviceName\": \"AE1\",\n" +
                "  \"vesselName\": \"MAERSK ESSEX\",\n" +
                "  \"voyageNumber\": \"123E\",\n" +
                "  \"imoNumber\": \"9632047\",\n" +
                "  \"originUnloc\": \"USNYC\",\n" +
                "  \"originCountry\": \"US\",\n" +
                "  \"originCityName\": \"New York\",\n" +
                "  \"destinationUnloc\": \"CNSHA\",\n" +
                "  \"destinationCountry\": \"CN\",\n" +
                "  \"destinationCityName\": \"Shanghai\",\n" +
                "  \"originDepartureDate\": \"2025-01-15 10:00:00\",\n" +
                "  \"destinationArrivalDate\": \"2025-02-05 14:30:00\",\n" +
                "  \"totalDuration\": 21,\n" +
                "  \"scheduleType\": \"Direct\",\n" +
                "  \"scheduleSource\": \"CARRIER\",\n" +
                "  \"createdDate\": \"2024-12-01 08:00:00\"\n" +
                "}";
    }

    private String createScheduleJsonWithLegs() {
        return "{\n" +
                "  \"scac\": \"MAEU\",\n" +
                "  \"carrierName\": \"Maersk Line\",\n" +
                "  \"serviceName\": \"AE1\",\n" +
                "  \"vesselName\": \"MAERSK ESSEX\",\n" +
                "  \"voyageNumber\": \"123E\",\n" +
                "  \"imoNumber\": \"9632047\",\n" +
                "  \"originUnloc\": \"USNYC\",\n" +
                "  \"destinationUnloc\": \"CNSHA\",\n" +
                "  \"originDepartureDate\": \"2025-01-15 10:00:00\",\n" +
                "  \"destinationArrivalDate\": \"2025-02-05 14:30:00\",\n" +
                "  \"totalDuration\": 21,\n" +
                "  \"scheduleType\": \"\",\n" +
                "  \"scheduleSource\": \"CARRIER\",\n" +
                "  \"legs\": [\n" +
                "    {\n" +
                "      \"vesselName\": \"MAERSK ESSEX\",\n" +
                "      \"voyageNumber\": \"123E\",\n" +
                "      \"originUnloc\": \"USNYC\",\n" +
                "      \"destinationUnloc\": \"GBFXT\"\n" +
                "    },\n" +
                "    {\n" +
                "      \"vesselName\": \"MAERSK TOKYO\",\n" +
                "      \"voyageNumber\": \"456W\",\n" +
                "      \"originUnloc\": \"GBFXT\",\n" +
                "      \"destinationUnloc\": \"CNSHA\"\n" +
                "    }\n" +
                "  ]\n" +
                "}";
    }
}
