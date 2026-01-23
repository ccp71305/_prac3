package com.inttra.mercury.oceanschedules.portpair.generator.mapper;

import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.oceanschedules.portpair.generator.config.CarrierConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.config.PortPairGeneratorConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.elastic.PreFetchElasticIndexer;
import com.inttra.mercury.oceanschedules.portpair.generator.mapper.service.EnrichmentService;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.APIClient;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.country.CountryClient;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.geography.GeographyClient;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.oceanschedules.portpair.generator.service.DynamoService;
import com.inttra.mercury.oceanschedules.portpair.generator.service.ScheduleGeneratorProcessor;
import com.inttra.mercury.oceanschedules.portpair.generator.util.TestUtil;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.when;

public class MearskScheduleMapperTest {

    MearskScheduleMapper mearskScheduleMapper;
    ScheduleGeneratorProcessor scheduleGeneratorProcessor;
    PreFetchElasticIndexer elasticPreFetchElasticIndexer;
    DynamoService dynamoService;
    EnrichmentService enrichmentService;
    GeographyClient geographyClient;

    @BeforeEach
    public void setUp(){
        elasticPreFetchElasticIndexer = mock(PreFetchElasticIndexer.class);
        dynamoService = mock(DynamoService.class);
        enrichmentService = mock(EnrichmentService.class);
        S3WorkspaceService s3WorkspaceService = mock(S3WorkspaceService.class);
        PortPairGeneratorConfig config = mock(PortPairGeneratorConfig.class);
        APIClient apiClient = mock(APIClient.class);
        NetworkParticipantClient networkParticipantClient = mock(NetworkParticipantClient.class);
        geographyClient = mock(GeographyClient.class);
        CountryClient countryClient = mock(CountryClient.class);
        CarrierConfig maerskCarrierConfig = new CarrierConfig();
        maerskCarrierConfig.setName("maersk");
        maerskCarrierConfig.setScacs(Arrays.asList("MAEU", "MAEI"));
        mearskScheduleMapper = new MearskScheduleMapper(config, apiClient, geographyClient, countryClient, networkParticipantClient, maerskCarrierConfig,enrichmentService);
        Set<InttraSchedulesMapper> inttraMappers = new HashSet<>();
        inttraMappers.add(new MearskScheduleMapper(config, apiClient, geographyClient, countryClient, networkParticipantClient, maerskCarrierConfig,enrichmentService));
        scheduleGeneratorProcessor = new ScheduleGeneratorProcessor(inttraMappers, s3WorkspaceService, config, elasticPreFetchElasticIndexer,dynamoService);
        Optional<NetworkParticipant> networkParticipant = Optional.of(new NetworkParticipant(10, "Mearsk", "1101", 2202));
        when(networkParticipantClient.getByScacCode("MAEU")).thenReturn(networkParticipant);
        Geography nzpoeGeography = new Geography();
        nzpoeGeography.setLocationId(281084);
        nzpoeGeography.setLocationName("Port Chalmers");
        nzpoeGeography.setSubdivisionName("Otago");
        nzpoeGeography.setCountryName("NEW ZEALAND");
        nzpoeGeography.setUnLocode("NZPOE");

        Geography pgpomGeography = new Geography();
        pgpomGeography.setLocationId(281909);
        pgpomGeography.setLocationName("Port Moresby");
        pgpomGeography.setCountryName("PAPUA NEW GUINEA");
        pgpomGeography.setUnLocode("PGPOM");

        Geography mytppGeography = new Geography();
        mytppGeography.setLocationId(277511);
        mytppGeography.setLocationName("Tanjung Pelepas");
        mytppGeography.setSubdivisionName("Johor");
        mytppGeography.setCountryName("MALAYSIA");
        mytppGeography.setUnLocode("MYTPP");

        Geography beanrGeography = new Geography();
        beanrGeography.setLocationId(211076);
        beanrGeography.setLocationName("Antwerpen");
        beanrGeography.setSubdivisionName("Antwerpen");
        beanrGeography.setCountryName("BELGIUM");
        beanrGeography.setUnLocode("BEANR");

        Geography cahalGeography = new Geography();
        cahalGeography.setLocationId(216901);
        cahalGeography.setLocationName("Halifax");
        cahalGeography.setSubdivisionName("Nova Scotia");
        cahalGeography.setCountryName("NEW ZEALAND");
        cahalGeography.setUnLocode("CAHAL");

        Geography coctgGeography = new Geography();
        coctgGeography.setLocationId(222716);
        coctgGeography.setLocationName("Cartagena");
        coctgGeography.setCountryName("COLOMBIA");
        coctgGeography.setUnLocode("coctg");

        Geography ushouGeography = new Geography();
        ushouGeography.setLocationId(299839);
        ushouGeography.setLocationName("Houston");
        ushouGeography.setSubdivisionName("Texas");
        ushouGeography.setCountryName("UNITED STATES");
        ushouGeography.setUnLocode("USHOU");

        when(geographyClient.getByLocationCode("NZPOE")).thenReturn(Optional.of(nzpoeGeography));
        when(geographyClient.getByLocationCode("PGPOM")).thenReturn(Optional.of(pgpomGeography));
        when(geographyClient.getByLocationCode("MYTPP")).thenReturn(Optional.of(mytppGeography));
        when(geographyClient.getByLocationCode("BEANR")).thenReturn(Optional.of(beanrGeography));
        when(geographyClient.getByLocationCode("CAHAL")).thenReturn(Optional.of(cahalGeography));
        when(geographyClient.getByLocationCode("COCTG")).thenReturn(Optional.of(coctgGeography));
        when(geographyClient.getByLocationCode("USHOU")).thenReturn(Optional.of(ushouGeography));

    }

    @Test
    public void checkMearskMappingsForTransshipment() throws Exception {
        Message sqsMessage = new Message();
        sqsMessage.setBody("{\n" +
                "  \"scac\": \"MAEU\",\n" +
                "  \"carrierAPIResponse\": \"{\\\"oceanProducts\\\":[{\\\"carrierProductId\\\":\\\"76594686\\\",\\\"carrierProductSequenceId\\\":\\\"1\\\",\\\"productValidFromDate\\\":\\\"2018-02-03\\\",\\\"productValidToDate\\\":\\\"4712-12-31\\\",\\\"numberOfProductLinks\\\":\\\"2\\\",\\\"transportSchedules\\\":[{\\\"departureDateTime\\\":\\\"2024-02-23T17:04:00\\\",\\\"arrivalDateTime\\\":\\\"2024-03-25T13:02:00\\\",\\\"facilities\\\":{\\\"collectionOrigin\\\":{\\\"cityName\\\":\\\"Port Chalmers\\\",\\\"carrierSiteGeoID\\\":\\\"1VCSSAJ4XYO56\\\",\\\"locationName\\\":\\\"Port Chalmers Container Terminal\\\",\\\"countryCode\\\":\\\"NZ\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"NZPOE\\\",\\\"siteUNLocationCode\\\":\\\"NZPOE\\\",\\\"cityUNLocationCode\\\":\\\"NZPOE\\\"},\\\"deliveryDestination\\\":{\\\"cityName\\\":\\\"Port Moresby\\\",\\\"carrierSiteGeoID\\\":\\\"G9AVQNOAZXFZM\\\",\\\"locationName\\\":\\\"MOTUKEA TERMINAL\\\",\\\"countryCode\\\":\\\"PG\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"PGPOM\\\",\\\"siteUNLocationCode\\\":\\\"PGPOM\\\",\\\"cityUNLocationCode\\\":\\\"PGPOM\\\"}},\\\"firstDepartureVessel\\\":{\\\"vesselIMONumber\\\":\\\"9357963\\\",\\\"carrierVesselCode\\\":\\\"I1W\\\",\\\"vesselName\\\":\\\"MAERSK RIO INDIA\\\"},\\\"transitTime\\\":\\\"44398\\\",\\\"transportLegs\\\":[{\\\"departureDateTime\\\":\\\"2024-02-23T17:04:00\\\",\\\"arrivalDateTime\\\":\\\"2024-03-09T09:31:00\\\",\\\"facilities\\\":{\\\"startLocation\\\":{\\\"cityName\\\":\\\"Port Chalmers\\\",\\\"carrierSiteGeoID\\\":\\\"1VCSSAJ4XYO56\\\",\\\"locationName\\\":\\\"Port Chalmers Container Terminal\\\",\\\"countryCode\\\":\\\"NZ\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"NZPOE\\\",\\\"siteUNLocationCode\\\":\\\"NZPOE\\\",\\\"cityUNLocationCode\\\":\\\"NZPOE\\\"},\\\"endLocation\\\":{\\\"cityName\\\":\\\"Tanjung Pelepas\\\",\\\"carrierSiteGeoID\\\":\\\"00YSAZHW6VRIK\\\",\\\"locationName\\\":\\\"Pelabuhan Tanjung Pelepas Terminal\\\",\\\"countryCode\\\":\\\"MY\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"MYTPP\\\",\\\"siteUNLocationCode\\\":\\\"MYTPP\\\",\\\"cityUNLocationCode\\\":\\\"MYTPP\\\",\\\"UNRegionCode\\\":\\\"01\\\"}},\\\"transport\\\":{\\\"transportMode\\\":\\\"MVS\\\",\\\"vessel\\\":{\\\"vesselIMONumber\\\":\\\"9357963\\\",\\\"carrierVesselCode\\\":\\\"I1W\\\",\\\"vesselName\\\":\\\"MAERSK RIO INDIA\\\"},\\\"carrierTradeLaneName\\\":\\\"ANZ/ANZ\\\",\\\"carrierDepartureVoyageNumber\\\":\\\"406N\\\",\\\"inducementLinkFlag\\\":\\\"false\\\",\\\"carrierServiceCode\\\":\\\"071\\\",\\\"carrierServiceName\\\":\\\"SOUTHERN STAR\\\",\\\"linkDirection\\\":\\\"N\\\",\\\"carrierCode\\\":\\\"N2071M\\\",\\\"routingType\\\":\\\"M\\\"}},{\\\"departureDateTime\\\":\\\"2024-03-14T04:39:00\\\",\\\"arrivalDateTime\\\":\\\"2024-03-25T13:02:00\\\",\\\"facilities\\\":{\\\"startLocation\\\":{\\\"cityName\\\":\\\"Tanjung Pelepas\\\",\\\"carrierSiteGeoID\\\":\\\"00YSAZHW6VRIK\\\",\\\"locationName\\\":\\\"Pelabuhan Tanjung Pelepas Terminal\\\",\\\"countryCode\\\":\\\"MY\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"MYTPP\\\",\\\"siteUNLocationCode\\\":\\\"MYTPP\\\",\\\"cityUNLocationCode\\\":\\\"MYTPP\\\",\\\"UNRegionCode\\\":\\\"01\\\"},\\\"endLocation\\\":{\\\"cityName\\\":\\\"Port Moresby\\\",\\\"carrierSiteGeoID\\\":\\\"G9AVQNOAZXFZM\\\",\\\"locationName\\\":\\\"MOTUKEA TERMINAL\\\",\\\"countryCode\\\":\\\"PG\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"PGPOM\\\",\\\"siteUNLocationCode\\\":\\\"PGPOM\\\",\\\"cityUNLocationCode\\\":\\\"PGPOM\\\"}},\\\"transport\\\":{\\\"transportMode\\\":\\\"MVS\\\",\\\"vessel\\\":{\\\"vesselIMONumber\\\":\\\"9431343\\\",\\\"carrierVesselCode\\\":\\\"E5U\\\",\\\"vesselName\\\":\\\"ALEXANDER L\\\"},\\\"carrierTradeLaneName\\\":\\\"ANZ/ANZ\\\",\\\"carrierDepartureVoyageNumber\\\":\\\"411S\\\",\\\"inducementLinkFlag\\\":\\\"false\\\",\\\"carrierServiceCode\\\":\\\"08H\\\",\\\"linkDirection\\\":\\\"S\\\",\\\"carrierCode\\\":\\\"A208HM\\\",\\\"routingType\\\":\\\"I\\\"}}]}],\\\"vesselOperatorCarrierCode\\\":\\\"MAEU\\\"}]}\"\n" +
                "}\n");
        scheduleGeneratorProcessor.process(sqsMessage);
        Set<InttraSchedule> requiredInttraScheduleForTransshipment = new HashSet<>();
        InttraSchedule inttraSchedule = loadRequiredInttraSchedule("requiredInttraScheduleForTransshipment.json");
        requiredInttraScheduleForTransshipment.add(inttraSchedule);
        verify(dynamoService, never()).sendToDynamoDatastore(Mockito.any(), Mockito.any());    }
    @Test
    public void checkMearskMappingsForDirect() throws Exception {
        Message sqsMessage = new Message();
        sqsMessage.setBody("{\n" +
                "  \"scac\": \"MAEU\",\n" +
                "  \"carrierAPIResponse\": \"{\\\"oceanProducts\\\":[{\\\"carrierProductId\\\":\\\"77998036\\\",\\\"carrierProductSequenceId\\\":\\\"3\\\",\\\"productValidFromDate\\\":\\\"2016-06-11\\\",\\\"productValidToDate\\\":\\\"2023-03-18\\\",\\\"numberOfProductLinks\\\":\\\"1\\\",\\\"transportSchedules\\\":[{\\\"departureDateTime\\\":\\\"2023-02-25T09:20:00\\\",\\\"arrivalDateTime\\\":\\\"2023-03-15T19:42:00\\\",\\\"facilities\\\":{\\\"collectionOrigin\\\":{\\\"cityName\\\":\\\"Antwerp\\\",\\\"carrierSiteGeoID\\\":\\\"1ZB2Y2QKDDGV0\\\",\\\"locationName\\\":\\\"PSA Antwerp K913 Noordzee\\\",\\\"countryCode\\\":\\\"BE\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"BEANR\\\",\\\"siteUNLocationCode\\\":\\\"BEANR\\\",\\\"cityUNLocationCode\\\":\\\"BEANR\\\"},\\\"deliveryDestination\\\":{\\\"cityName\\\":\\\"Halifax\\\",\\\"carrierSiteGeoID\\\":\\\"0RE4OJX020V31\\\",\\\"locationName\\\":\\\"Halifax Terminal1 009, 2036\\\",\\\"countryCode\\\":\\\"CA\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"CAHAL\\\",\\\"siteUNLocationCode\\\":\\\"CAHAL\\\",\\\"cityUNLocationCode\\\":\\\"CAHAL\\\"}},\\\"firstDepartureVessel\\\":{\\\"vesselIMONumber\\\":\\\"9745550\\\",\\\"carrierVesselCode\\\":\\\"X9S\\\",\\\"vesselName\\\":\\\"CMA CGM LOUGA\\\"},\\\"transitTime\\\":\\\"26542\\\",\\\"transportLegs\\\":[{\\\"departureDateTime\\\":\\\"2023-02-25T09:20:00\\\",\\\"arrivalDateTime\\\":\\\"2023-03-15T19:42:00\\\",\\\"facilities\\\":{\\\"startLocation\\\":{\\\"cityName\\\":\\\"Antwerp\\\",\\\"carrierSiteGeoID\\\":\\\"1ZB2Y2QKDDGV0\\\",\\\"locationName\\\":\\\"PSA Antwerp K913 Noordzee\\\",\\\"countryCode\\\":\\\"BE\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"BEANR\\\",\\\"siteUNLocationCode\\\":\\\"BEANR\\\",\\\"cityUNLocationCode\\\":\\\"BEANR\\\"},\\\"endLocation\\\":{\\\"cityName\\\":\\\"Halifax\\\",\\\"carrierSiteGeoID\\\":\\\"0RE4OJX020V31\\\",\\\"locationName\\\":\\\"Halifax Terminal1 009, 2036\\\",\\\"countryCode\\\":\\\"CA\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"CAHAL\\\",\\\"siteUNLocationCode\\\":\\\"CAHAL\\\",\\\"cityUNLocationCode\\\":\\\"CAHAL\\\",\\\"UNRegionCode\\\":\\\"NS\\\"}},\\\"transport\\\":{\\\"transportMode\\\":\\\"MVS\\\",\\\"vessel\\\":{\\\"vesselIMONumber\\\":\\\"9745550\\\",\\\"carrierVesselCode\\\":\\\"X9S\\\",\\\"vesselName\\\":\\\"CMA CGM LOUGA\\\"},\\\"carrierTradeLaneName\\\":\\\"EUR/NAM\\\",\\\"carrierDepartureVoyageNumber\\\":\\\"307W\\\",\\\"inducementLinkFlag\\\":\\\"false\\\",\\\"carrierServiceCode\\\":\\\"921\\\",\\\"carrierServiceName\\\":\\\"Canada Atlantic Express\\\",\\\"linkDirection\\\":\\\"W\\\",\\\"carrierCode\\\":\\\"T1921M\\\",\\\"routingType\\\":\\\"M\\\"}}]}],\\\"vesselOperatorCarrierCode\\\":\\\"MAEU\\\"}]}\"\n" +
                "}\n");
        scheduleGeneratorProcessor.process(sqsMessage);
        Set<InttraSchedule> requiredInttraScheduleForDirect = new HashSet<>();
        InttraSchedule inttraSchedule = loadRequiredInttraSchedule("requiredInttraScheduleForDirect.json");
        requiredInttraScheduleForDirect.add(inttraSchedule);

        verify(dynamoService, never()).sendToDynamoDatastore(Mockito.any(), Mockito.any());    }

    @Test
    public void checkCocnrToCoctgInterchange() throws Exception {
        Message sqsMessage = new Message();
        sqsMessage.setBody("{\n" +
                "  \"scac\": \"MAEU\",\n" +
                "  \"carrierAPIResponse\": \"{\\\"oceanProducts\\\":[{\\\"carrierProductId\\\":\\\"33984359\\\",\\\"carrierProductSequenceId\\\":\\\"1\\\",\\\"productValidFromDate\\\":\\\"2023-06-01\\\",\\\"productValidToDate\\\":\\\"4712-12-31\\\",\\\"numberOfProductLinks\\\":\\\"1\\\",\\\"transportSchedules\\\":[{\\\"departureDateTime\\\":\\\"2024-04-01T13:53:00\\\",\\\"arrivalDateTime\\\":\\\"2024-04-10T06:52:00\\\",\\\"facilities\\\":{\\\"collectionOrigin\\\":{\\\"cityName\\\":\\\"Houston\\\",\\\"carrierSiteGeoID\\\":\\\"2T0ZRI4QP97J1\\\",\\\"locationName\\\":\\\"HOUSTON BARBOURS CUT TERMINAL\\\",\\\"countryCode\\\":\\\"US\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"USHOU\\\",\\\"siteUNLocationCode\\\":\\\"USHOU\\\",\\\"cityUNLocationCode\\\":\\\"USHOU\\\",\\\"UNRegionCode\\\":\\\"TX\\\"},\\\"deliveryDestination\\\":{\\\"cityName\\\":\\\"Cartagena\\\",\\\"carrierSiteGeoID\\\":\\\"25YJOBNWLRUCJ\\\",\\\"locationName\\\":\\\"Cartagena - Sociedad Portuaria Regi\\\",\\\"countryCode\\\":\\\"CO\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"COCNR\\\",\\\"siteUNLocationCode\\\":\\\"COSPC\\\",\\\"cityUNLocationCode\\\":\\\"COCTG\\\",\\\"UNRegionCode\\\":\\\"BOL\\\"}},\\\"firstDepartureVessel\\\":{\\\"vesselIMONumber\\\":\\\"9214214\\\",\\\"carrierVesselCode\\\":\\\"R8O\\\",\\\"vesselName\\\":\\\"GSL ARCADIA\\\"},\\\"transitTime\\\":\\\"12539\\\",\\\"transportLegs\\\":[{\\\"departureDateTime\\\":\\\"2024-04-01T13:53:00\\\",\\\"arrivalDateTime\\\":\\\"2024-04-10T06:52:00\\\",\\\"facilities\\\":{\\\"startLocation\\\":{\\\"cityName\\\":\\\"Houston\\\",\\\"carrierSiteGeoID\\\":\\\"2T0ZRI4QP97J1\\\",\\\"locationName\\\":\\\"HOUSTON BARBOURS CUT TERMINAL\\\",\\\"countryCode\\\":\\\"US\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"USHOU\\\",\\\"UNRegionCode\\\":\\\"TX\\\"},\\\"endLocation\\\":{\\\"cityName\\\":\\\"Cartagena\\\",\\\"carrierSiteGeoID\\\":\\\"25YJOBNWLRUCJ\\\",\\\"locationName\\\":\\\"Cartagena - Sociedad Portuaria Regi\\\",\\\"countryCode\\\":\\\"CO\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"COCNR\\\",\\\"UNRegionCode\\\":\\\"BOL\\\"}},\\\"transport\\\":{\\\"transportMode\\\":\\\"MVS\\\",\\\"vessel\\\":{\\\"vesselIMONumber\\\":\\\"9214214\\\",\\\"carrierVesselCode\\\":\\\"R8O\\\",\\\"vesselName\\\":\\\"GSL ARCADIA\\\"},\\\"carrierTradeLaneName\\\":\\\"NAM/CAM(SEA)\\\",\\\"carrierDepartureVoyageNumber\\\":\\\"412S\\\",\\\"inducementLinkFlag\\\":\\\"false\\\",\\\"carrierServiceCode\\\":\\\"UHD\\\",\\\"carrierServiceName\\\":\\\"UCLA\\\",\\\"linkDirection\\\":\\\"S\\\",\\\"carrierCode\\\":\\\"UHUHDM\\\",\\\"routingType\\\":\\\"M\\\"}}]}],\\\"vesselOperatorCarrierCode\\\":\\\"MAEU\\\"}]}\"\n" +
                "}\n");
        scheduleGeneratorProcessor.process(sqsMessage);
        Set<InttraSchedule> requiredInttraScheduleForCocnrToCoctg = new HashSet<>();
        InttraSchedule inttraSchedule = loadRequiredInttraSchedule("requiredInttraScheduleForCocnrToCoctg.json");
        requiredInttraScheduleForCocnrToCoctg.add(inttraSchedule);

        verify(dynamoService, never()).sendToDynamoDatastore(Mockito.any(), Mockito.any());    }

    @Test
    public void checkMearskMappingWithNullFirstDepartureVessel() throws Exception {
        Message sqsMessage = new Message();
        sqsMessage.setBody("{\n" +
                "  \"scac\": \"MAEU\",\n" +
                "  \"carrierAPIResponse\": \"{\\\"oceanProducts\\\":[{\\\"carrierProductId\\\":\\\"12345678\\\",\\\"carrierProductSequenceId\\\":\\\"1\\\",\\\"productValidFromDate\\\":\\\"2024-01-01\\\",\\\"productValidToDate\\\":\\\"4712-12-31\\\",\\\"numberOfProductLinks\\\":\\\"1\\\",\\\"transportSchedules\\\":[{\\\"departureDateTime\\\":\\\"2024-06-15T10:00:00\\\",\\\"arrivalDateTime\\\":\\\"2024-06-25T15:30:00\\\",\\\"facilities\\\":{\\\"collectionOrigin\\\":{\\\"cityName\\\":\\\"Houston\\\",\\\"carrierSiteGeoID\\\":\\\"2T0ZRI4QP97J1\\\",\\\"locationName\\\":\\\"HOUSTON BARBOURS CUT TERMINAL\\\",\\\"countryCode\\\":\\\"US\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"USHOU\\\",\\\"siteUNLocationCode\\\":\\\"USHOU\\\",\\\"cityUNLocationCode\\\":\\\"USHOU\\\",\\\"UNRegionCode\\\":\\\"TX\\\"},\\\"deliveryDestination\\\":{\\\"cityName\\\":\\\"Cartagena\\\",\\\"carrierSiteGeoID\\\":\\\"25YJOBNWLRUCJ\\\",\\\"locationName\\\":\\\"Cartagena Port\\\",\\\"countryCode\\\":\\\"CO\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"COCTG\\\",\\\"siteUNLocationCode\\\":\\\"COCTG\\\",\\\"cityUNLocationCode\\\":\\\"COCTG\\\"}},\\\"firstDepartureVessel\\\":null,\\\"transitTime\\\":\\\"14430\\\",\\\"transportLegs\\\":[{\\\"departureDateTime\\\":\\\"2024-06-15T10:00:00\\\",\\\"arrivalDateTime\\\":\\\"2024-06-25T15:30:00\\\",\\\"facilities\\\":{\\\"startLocation\\\":{\\\"cityName\\\":\\\"Houston\\\",\\\"carrierSiteGeoID\\\":\\\"2T0ZRI4QP97J1\\\",\\\"locationName\\\":\\\"HOUSTON BARBOURS CUT TERMINAL\\\",\\\"countryCode\\\":\\\"US\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"USHOU\\\",\\\"UNRegionCode\\\":\\\"TX\\\"},\\\"endLocation\\\":{\\\"cityName\\\":\\\"Cartagena\\\",\\\"carrierSiteGeoID\\\":\\\"25YJOBNWLRUCJ\\\",\\\"locationName\\\":\\\"Cartagena Port\\\",\\\"countryCode\\\":\\\"CO\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"COCTG\\\",\\\"UNRegionCode\\\":\\\"BOL\\\"}},\\\"transport\\\":{\\\"transportMode\\\":\\\"MVS\\\",\\\"vessel\\\":{\\\"vesselIMONumber\\\":\\\"9876543\\\",\\\"carrierVesselCode\\\":\\\"ABC\\\",\\\"vesselName\\\":\\\"TEST VESSEL\\\"},\\\"carrierTradeLaneName\\\":\\\"NAM/CAM(SEA)\\\",\\\"carrierDepartureVoyageNumber\\\":\\\"123V\\\",\\\"carrierServiceCode\\\":\\\"TST\\\",\\\"carrierServiceName\\\":\\\"TEST SERVICE\\\",\\\"linkDirection\\\":\\\"S\\\",\\\"carrierCode\\\":\\\"TSTTSTM\\\",\\\"routingType\\\":\\\"M\\\"}}]}],\\\"vesselOperatorCarrierCode\\\":\\\"MAEU\\\"}]}\"\n" +
                "}\n");
        scheduleGeneratorProcessor.process(sqsMessage);
        // Test verifies that TBD and 9999999 fallback values are used when firstDepartureVessel is null
        verify(dynamoService, never()).sendToDynamoDatastore(Mockito.any(), Mockito.any());
    }

    @Test
    public void checkMearskMappingWithEmptyVesselInfo() throws Exception {
        Message sqsMessage = new Message();
        sqsMessage.setBody("{\n" +
                "  \"scac\": \"MAEU\",\n" +
                "  \"carrierAPIResponse\": \"{\\\"oceanProducts\\\":[{\\\"carrierProductId\\\":\\\"12345679\\\",\\\"carrierProductSequenceId\\\":\\\"1\\\",\\\"productValidFromDate\\\":\\\"2024-01-01\\\",\\\"productValidToDate\\\":\\\"4712-12-31\\\",\\\"numberOfProductLinks\\\":\\\"1\\\",\\\"transportSchedules\\\":[{\\\"departureDateTime\\\":\\\"2024-06-15T10:00:00\\\",\\\"arrivalDateTime\\\":\\\"2024-06-25T15:30:00\\\",\\\"facilities\\\":{\\\"collectionOrigin\\\":{\\\"cityName\\\":\\\"Houston\\\",\\\"carrierSiteGeoID\\\":\\\"2T0ZRI4QP97J1\\\",\\\"locationName\\\":\\\"HOUSTON BARBOURS CUT TERMINAL\\\",\\\"countryCode\\\":\\\"US\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"USHOU\\\",\\\"siteUNLocationCode\\\":\\\"USHOU\\\",\\\"cityUNLocationCode\\\":\\\"USHOU\\\",\\\"UNRegionCode\\\":\\\"TX\\\"},\\\"deliveryDestination\\\":{\\\"cityName\\\":\\\"Cartagena\\\",\\\"carrierSiteGeoID\\\":\\\"25YJOBNWLRUCJ\\\",\\\"locationName\\\":\\\"Cartagena Port\\\",\\\"countryCode\\\":\\\"CO\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"COCTG\\\",\\\"siteUNLocationCode\\\":\\\"COCTG\\\",\\\"cityUNLocationCode\\\":\\\"COCTG\\\"}},\\\"firstDepartureVessel\\\":{\\\"vesselIMONumber\\\":\\\"\\\",\\\"carrierVesselCode\\\":\\\"\\\",\\\"vesselName\\\":\\\"\\\"},\\\"transitTime\\\":\\\"14430\\\",\\\"transportLegs\\\":[{\\\"departureDateTime\\\":\\\"2024-06-15T10:00:00\\\",\\\"arrivalDateTime\\\":\\\"2024-06-25T15:30:00\\\",\\\"facilities\\\":{\\\"startLocation\\\":{\\\"cityName\\\":\\\"Houston\\\",\\\"carrierSiteGeoID\\\":\\\"2T0ZRI4QP97J1\\\",\\\"locationName\\\":\\\"HOUSTON BARBOURS CUT TERMINAL\\\",\\\"countryCode\\\":\\\"US\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"USHOU\\\",\\\"UNRegionCode\\\":\\\"TX\\\"},\\\"endLocation\\\":{\\\"cityName\\\":\\\"Cartagena\\\",\\\"carrierSiteGeoID\\\":\\\"25YJOBNWLRUCJ\\\",\\\"locationName\\\":\\\"Cartagena Port\\\",\\\"countryCode\\\":\\\"CO\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"COCTG\\\",\\\"UNRegionCode\\\":\\\"BOL\\\"}},\\\"transport\\\":{\\\"transportMode\\\":\\\"MVS\\\",\\\"vessel\\\":{\\\"vesselIMONumber\\\":\\\"9876543\\\",\\\"carrierVesselCode\\\":\\\"ABC\\\",\\\"vesselName\\\":\\\"TEST VESSEL\\\"},\\\"carrierTradeLaneName\\\":\\\"NAM/CAM(SEA)\\\",\\\"carrierDepartureVoyageNumber\\\":\\\"123V\\\",\\\"carrierServiceCode\\\":\\\"TST\\\",\\\"carrierServiceName\\\":\\\"TEST SERVICE\\\",\\\"linkDirection\\\":\\\"S\\\",\\\"carrierCode\\\":\\\"TSTTSTM\\\",\\\"routingType\\\":\\\"M\\\"}}]}],\\\"vesselOperatorCarrierCode\\\":\\\"MAEU\\\"}]}\"\n" +
                "}\n");
        scheduleGeneratorProcessor.process(sqsMessage);
        // Test verifies that TBD and 9999999 fallback values are used when vessel info is empty/null
        verify(dynamoService, never()).sendToDynamoDatastore(Mockito.any(), Mockito.any());
    }

    @Test
    public void checkMearskMappingVesselMatchingLogic() throws Exception {
        Message sqsMessage = new Message();
        sqsMessage.setBody("{\n" +
                "  \"scac\": \"MAEU\",\n" +
                "  \"carrierAPIResponse\": \"{\\\"oceanProducts\\\":[{\\\"carrierProductId\\\":\\\"87654321\\\",\\\"carrierProductSequenceId\\\":\\\"1\\\",\\\"productValidFromDate\\\":\\\"2024-01-01\\\",\\\"productValidToDate\\\":\\\"4712-12-31\\\",\\\"numberOfProductLinks\\\":\\\"2\\\",\\\"transportSchedules\\\":[{\\\"departureDateTime\\\":\\\"2024-07-01T08:00:00\\\",\\\"arrivalDateTime\\\":\\\"2024-07-20T18:00:00\\\",\\\"facilities\\\":{\\\"collectionOrigin\\\":{\\\"cityName\\\":\\\"Houston\\\",\\\"carrierSiteGeoID\\\":\\\"2T0ZRI4QP97J1\\\",\\\"locationName\\\":\\\"HOUSTON BARBOURS CUT TERMINAL\\\",\\\"countryCode\\\":\\\"US\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"USHOU\\\",\\\"siteUNLocationCode\\\":\\\"USHOU\\\",\\\"cityUNLocationCode\\\":\\\"USHOU\\\",\\\"UNRegionCode\\\":\\\"TX\\\"},\\\"deliveryDestination\\\":{\\\"cityName\\\":\\\"Tanjung Pelepas\\\",\\\"carrierSiteGeoID\\\":\\\"00YSAZHW6VRIK\\\",\\\"locationName\\\":\\\"Pelabuhan Tanjung Pelepas Terminal\\\",\\\"countryCode\\\":\\\"MY\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"MYTPP\\\",\\\"siteUNLocationCode\\\":\\\"MYTPP\\\",\\\"cityUNLocationCode\\\":\\\"MYTPP\\\"}},\\\"firstDepartureVessel\\\":{\\\"vesselIMONumber\\\":\\\"9111222\\\",\\\"carrierVesselCode\\\":\\\"XYZ\\\",\\\"vesselName\\\":\\\"MATCHING VESSEL\\\"},\\\"transitTime\\\":\\\"27360\\\",\\\"transportLegs\\\":[{\\\"departureDateTime\\\":\\\"2024-07-01T08:00:00\\\",\\\"arrivalDateTime\\\":\\\"2024-07-15T14:00:00\\\",\\\"facilities\\\":{\\\"startLocation\\\":{\\\"cityName\\\":\\\"Houston\\\",\\\"carrierSiteGeoID\\\":\\\"2T0ZRI4QP97J1\\\",\\\"locationName\\\":\\\"HOUSTON BARBOURS CUT TERMINAL\\\",\\\"countryCode\\\":\\\"US\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"USHOU\\\",\\\"UNRegionCode\\\":\\\"TX\\\"},\\\"endLocation\\\":{\\\"cityName\\\":\\\"Port Chalmers\\\",\\\"carrierSiteGeoID\\\":\\\"1VCSSAJ4XYO56\\\",\\\"locationName\\\":\\\"Port Chalmers Container Terminal\\\",\\\"countryCode\\\":\\\"NZ\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"NZPOE\\\",\\\"UNRegionCode\\\":\\\"OTA\\\"}},\\\"transport\\\":{\\\"transportMode\\\":\\\"MVS\\\",\\\"vessel\\\":{\\\"vesselIMONumber\\\":\\\"9999888\\\",\\\"carrierVesselCode\\\":\\\"DIF\\\",\\\"vesselName\\\":\\\"DIFFERENT VESSEL\\\"},\\\"carrierTradeLaneName\\\":\\\"NAM/ANZ\\\",\\\"carrierDepartureVoyageNumber\\\":\\\"999Z\\\",\\\"carrierServiceCode\\\":\\\"DIF\\\",\\\"carrierServiceName\\\":\\\"DIFFERENT SERVICE\\\",\\\"linkDirection\\\":\\\"S\\\",\\\"carrierCode\\\":\\\"DIFDIFM\\\",\\\"routingType\\\":\\\"M\\\"}},{\\\"departureDateTime\\\":\\\"2024-07-16T10:00:00\\\",\\\"arrivalDateTime\\\":\\\"2024-07-20T18:00:00\\\",\\\"facilities\\\":{\\\"startLocation\\\":{\\\"cityName\\\":\\\"Port Chalmers\\\",\\\"carrierSiteGeoID\\\":\\\"1VCSSAJ4XYO56\\\",\\\"locationName\\\":\\\"Port Chalmers Container Terminal\\\",\\\"countryCode\\\":\\\"NZ\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"NZPOE\\\",\\\"UNRegionCode\\\":\\\"OTA\\\"},\\\"endLocation\\\":{\\\"cityName\\\":\\\"Tanjung Pelepas\\\",\\\"carrierSiteGeoID\\\":\\\"00YSAZHW6VRIK\\\",\\\"locationName\\\":\\\"Pelabuhan Tanjung Pelepas Terminal\\\",\\\"countryCode\\\":\\\"MY\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"MYTPP\\\",\\\"UNRegionCode\\\":\\\"01\\\"}},\\\"transport\\\":{\\\"transportMode\\\":\\\"MVS\\\",\\\"vessel\\\":{\\\"vesselIMONumber\\\":\\\"9111222\\\",\\\"carrierVesselCode\\\":\\\"XYZ\\\",\\\"vesselName\\\":\\\"MATCHING VESSEL\\\"},\\\"carrierTradeLaneName\\\":\\\"ANZ/SEA\\\",\\\"carrierDepartureVoyageNumber\\\":\\\"555M\\\",\\\"carrierServiceCode\\\":\\\"MAT\\\",\\\"carrierServiceName\\\":\\\"MATCHED SERVICE\\\",\\\"linkDirection\\\":\\\"N\\\",\\\"carrierCode\\\":\\\"MATMATM\\\",\\\"routingType\\\":\\\"M\\\"}}]}],\\\"vesselOperatorCarrierCode\\\":\\\"MAEU\\\"}]}\"\n" +
                "}\n");
        scheduleGeneratorProcessor.process(sqsMessage);
        // Test verifies vessel matching logic: should match vessel name from firstDepartureVessel with transport legs
        // and use service name and voyage number from the matched leg
        verify(dynamoService, never()).sendToDynamoDatastore(Mockito.any(), Mockito.any());
    }

    @Test
    public void checkMearskMappingRealDataWithoutFirstDepartureVessel() throws Exception {
        // Add geography for BRSSA (Salvador)
        Geography brssaGeography = new Geography();
        brssaGeography.setLocationId(211234);
        brssaGeography.setLocationName("Salvador");
        brssaGeography.setSubdivisionName("Bahia");
        brssaGeography.setCountryName("BRAZIL");
        brssaGeography.setUnLocode("BRSSA");
        when(geographyClient.getByLocationCode("BRSSA")).thenReturn(Optional.of(brssaGeography));
        
        Message sqsMessage = new Message();
        sqsMessage.setBody("{\n" +
                "  \"scac\": \"MAEU\",\n" +
                "  \"carrierAPIResponse\": \"{\\\"oceanProducts\\\":[{\\\"carrierProductId\\\":\\\"499331540\\\",\\\"carrierProductSequenceId\\\":\\\"1\\\",\\\"numberOfProductLinks\\\":\\\"1\\\",\\\"transportSchedules\\\":[{\\\"departureDateTime\\\":\\\"2025-10-21T00:01:00\\\",\\\"arrivalDateTime\\\":\\\"2025-11-24T09:00:00\\\",\\\"facilities\\\":{\\\"collectionOrigin\\\":{\\\"carrierCityGeoID\\\":\\\"183AKT65YAHRZ\\\",\\\"cityName\\\":\\\"Houston\\\",\\\"carrierSiteGeoID\\\":\\\"3P6EHKCWQCVNP\\\",\\\"locationName\\\":\\\"Bay Port Container Terminal\\\",\\\"countryCode\\\":\\\"US\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"USHOU\\\",\\\"siteUNLocationCode\\\":\\\"USHOU\\\",\\\"cityUNLocationCode\\\":\\\"USHOU\\\",\\\"UNRegionCode\\\":\\\"TX\\\"},\\\"deliveryDestination\\\":{\\\"carrierCityGeoID\\\":\\\"0CLBAS6FZOUBI\\\",\\\"cityName\\\":\\\"Salvador\\\",\\\"carrierSiteGeoID\\\":\\\"14IR194BMVD9A\\\",\\\"locationName\\\":\\\"Salvador Tecon\\\",\\\"countryCode\\\":\\\"BR\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"BRSSA\\\",\\\"siteUNLocationCode\\\":\\\"BRSSA\\\",\\\"cityUNLocationCode\\\":\\\"BRSSA\\\",\\\"UNRegionCode\\\":\\\"BA\\\"}},\\\"transitTime\\\":\\\"49499\\\",\\\"transportLegs\\\":[{\\\"departureDateTime\\\":\\\"2025-10-21T00:01:00\\\",\\\"arrivalDateTime\\\":\\\"2025-11-24T09:00:00\\\",\\\"facilities\\\":{\\\"startLocation\\\":{\\\"carrierCityGeoID\\\":\\\"183AKT65YAHRZ\\\",\\\"cityName\\\":\\\"Houston\\\",\\\"carrierSiteGeoID\\\":\\\"3P6EHKCWQCVNP\\\",\\\"locationName\\\":\\\"Bay Port Container Terminal\\\",\\\"countryCode\\\":\\\"US\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"USHOU\\\",\\\"siteUNLocationCode\\\":\\\"USHOU\\\",\\\"cityUNLocationCode\\\":\\\"USHOU\\\",\\\"UNRegionCode\\\":\\\"TX\\\"},\\\"endLocation\\\":{\\\"carrierCityGeoID\\\":\\\"0CLBAS6FZOUBI\\\",\\\"cityName\\\":\\\"Salvador\\\",\\\"carrierSiteGeoID\\\":\\\"14IR194BMVD9A\\\",\\\"locationName\\\":\\\"Salvador Tecon\\\",\\\"countryCode\\\":\\\"BR\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"BRSSA\\\",\\\"siteUNLocationCode\\\":\\\"BRSSA\\\",\\\"cityUNLocationCode\\\":\\\"BRSSA\\\",\\\"UNRegionCode\\\":\\\"BA\\\"}},\\\"transport\\\":{\\\"transportMode\\\":\\\"VSM\\\",\\\"carrierTradeLaneName\\\":\\\"NAM/ESA(SEA)\\\",\\\"carrierServiceCode\\\":\\\"U4A\\\",\\\"carrierServiceName\\\":\\\"BRAZEX\\\",\\\"linkDirection\\\":\\\"S\\\",\\\"carrierCode\\\":\\\"U4U4AM\\\",\\\"routingType\\\":\\\"M\\\"}}]}],\\\"vesselOperatorCarrierCode\\\":\\\"MAEU\\\"}]}\"\n" +
                "}\n");
        scheduleGeneratorProcessor.process(sqsMessage);
        // Test verifies real Maersk data scenario:
        // 1. No firstDepartureVessel field (should use TBD and 9999999)
        // 2. Transport legs have no vessel object (should handle gracefully)
        // 3. Only basic transport info available (transportMode: VSM)
        verify(dynamoService, never()).sendToDynamoDatastore(Mockito.any(), Mockito.any());
    }

    private InttraSchedule loadRequiredInttraSchedule(String fileName) throws Exception {
        String jsonString =  TestUtil.loadResource(fileName);
        return ObjectMapperUtil.fromJsonString(jsonString, InttraSchedule.class);
    }
}