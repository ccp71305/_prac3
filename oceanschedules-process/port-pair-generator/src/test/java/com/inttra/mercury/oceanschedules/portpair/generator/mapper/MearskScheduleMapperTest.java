package com.inttra.mercury.oceanschedules.portpair.generator.mapper;

import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.oceanschedules.portpair.generator.config.CarrierConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.config.PortPairGeneratorConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.elastic.PreFetchElasticIndexer;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.APIClient;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.country.CountryClient;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.geography.GeographyClient;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.oceanschedules.portpair.generator.service.ScheduleGeneratorProcessor;
import com.inttra.mercury.oceanschedules.portpair.generator.util.TestUtil;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.when;

public class MearskScheduleMapperTest {

    MearskScheduleMapper mearskScheduleMapper;
    ScheduleGeneratorProcessor scheduleGeneratorProcessor;
    PreFetchElasticIndexer elasticPreFetchElasticIndexer;



    @Before
    public void setUp(){
        elasticPreFetchElasticIndexer = mock(PreFetchElasticIndexer.class);
        S3WorkspaceService s3WorkspaceService = mock(S3WorkspaceService.class);
        PortPairGeneratorConfig config = mock(PortPairGeneratorConfig.class);
        APIClient apiClient = mock(APIClient.class);
        NetworkParticipantClient networkParticipantClient = mock(NetworkParticipantClient.class);
        GeographyClient geographyClient = mock(GeographyClient.class);
        CountryClient countryClient = mock(CountryClient.class);
        CarrierConfig maerskCarrierConfig = new CarrierConfig();
        maerskCarrierConfig.setName("maersk");
        maerskCarrierConfig.setScacs(Arrays.asList("MAEU", "MAEI"));
        mearskScheduleMapper = new MearskScheduleMapper(config, apiClient, geographyClient, countryClient, networkParticipantClient, maerskCarrierConfig);
        Set<InttraSchedulesMapper> inttraMappers = new HashSet<>();
        inttraMappers.add(new MearskScheduleMapper(config, apiClient, geographyClient, countryClient, networkParticipantClient, maerskCarrierConfig));
        scheduleGeneratorProcessor = new ScheduleGeneratorProcessor(inttraMappers, s3WorkspaceService, config, elasticPreFetchElasticIndexer);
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

        when(geographyClient.getByLocationCode("NZPOE")).thenReturn(Optional.of(nzpoeGeography));
        when(geographyClient.getByLocationCode("PGPOM")).thenReturn(Optional.of(pgpomGeography));
        when(geographyClient.getByLocationCode("MYTPP")).thenReturn(Optional.of(mytppGeography));
        when(geographyClient.getByLocationCode("BEANR")).thenReturn(Optional.of(beanrGeography));
        when(geographyClient.getByLocationCode("CAHAL")).thenReturn(Optional.of(cahalGeography));

    }

    @Test
    public void checkMearskMappingsForTransshipment() throws Exception {
        Message sqsMessage = new Message();
        sqsMessage.setBody("{\"scac\": \"MAEU\",\"carrierAPIResponse\": \"{\\\"oceanProducts\\\":[{\\\"carrierProductId\\\":\\\"76594686\\\",\\\"carrierProductSequenceId\\\":\\\"1\\\",\\\"productValidFromDate\\\":\\\"2018-02-03\\\",\\\"productValidToDate\\\":\\\"4712-12-31\\\",\\\"numberOfProductLinks\\\":\\\"2\\\",\\\"transportSchedules\\\":[{\\\"departureDateTime\\\":\\\"2024-02-23T17:04:00\\\",\\\"arrivalDateTime\\\":\\\"2024-03-25T13:02:00\\\",\\\"facilities\\\":{\\\"collectionOrigin\\\":{\\\"cityName\\\":\\\"Port Chalmers\\\",\\\"carrierSiteGeoID\\\":\\\"1VCSSAJ4XYO56\\\",\\\"locationName\\\":\\\"Port Chalmers Container Terminal\\\",\\\"countryCode\\\":\\\"NZ\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"NZPOE\\\"},\\\"deliveryDestination\\\":{\\\"cityName\\\":\\\"Port Moresby\\\",\\\"carrierSiteGeoID\\\":\\\"G9AVQNOAZXFZM\\\",\\\"locationName\\\":\\\"MOTUKEA TERMINAL\\\",\\\"countryCode\\\":\\\"PG\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"PGPOM\\\"}},\\\"firstDepartureVessel\\\":{\\\"vesselIMONumber\\\":\\\"9357963\\\",\\\"carrierVesselCode\\\":\\\"I1W\\\",\\\"vesselName\\\":\\\"MAERSK RIO INDIA\\\"},\\\"transitTime\\\":\\\"44398\\\",\\\"transportLegs\\\":[{\\\"departureDateTime\\\":\\\"2024-02-23T17:04:00\\\",\\\"arrivalDateTime\\\":\\\"2024-03-09T09:31:00\\\",\\\"facilities\\\":{\\\"startLocation\\\":{\\\"cityName\\\":\\\"Port Chalmers\\\",\\\"carrierSiteGeoID\\\":\\\"1VCSSAJ4XYO56\\\",\\\"locationName\\\":\\\"Port Chalmers Container Terminal\\\",\\\"countryCode\\\":\\\"NZ\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"NZPOE\\\"},\\\"endLocation\\\":{\\\"cityName\\\":\\\"Tanjung Pelepas\\\",\\\"carrierSiteGeoID\\\":\\\"00YSAZHW6VRIK\\\",\\\"locationName\\\":\\\"Pelabuhan Tanjung Pelepas Terminal\\\",\\\"countryCode\\\":\\\"MY\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"MYTPP\\\",\\\"UNRegionCode\\\":\\\"01\\\"}},\\\"transport\\\":{\\\"transportMode\\\":\\\"MVS\\\",\\\"vessel\\\":{\\\"vesselIMONumber\\\":\\\"9357963\\\",\\\"carrierVesselCode\\\":\\\"I1W\\\",\\\"vesselName\\\":\\\"MAERSK RIO INDIA\\\"},\\\"carrierTradeLaneName\\\":\\\"ANZ/ANZ\\\",\\\"carrierDepartureVoyageNumber\\\":\\\"406N\\\",\\\"inducementLinkFlag\\\":\\\"false\\\",\\\"carrierServiceCode\\\":\\\"071\\\",\\\"carrierServiceName\\\":\\\"SOUTHERN STAR\\\",\\\"linkDirection\\\":\\\"N\\\",\\\"carrierCode\\\":\\\"N2071M\\\",\\\"routingType\\\":\\\"M\\\"}},{\\\"departureDateTime\\\":\\\"2024-03-14T04:39:00\\\",\\\"arrivalDateTime\\\":\\\"2024-03-25T13:02:00\\\",\\\"facilities\\\":{\\\"startLocation\\\":{\\\"cityName\\\":\\\"Tanjung Pelepas\\\",\\\"carrierSiteGeoID\\\":\\\"00YSAZHW6VRIK\\\",\\\"locationName\\\":\\\"Pelabuhan Tanjung Pelepas Terminal\\\",\\\"countryCode\\\":\\\"MY\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"MYTPP\\\",\\\"UNRegionCode\\\":\\\"01\\\"},\\\"endLocation\\\":{\\\"cityName\\\":\\\"Port Moresby\\\",\\\"carrierSiteGeoID\\\":\\\"G9AVQNOAZXFZM\\\",\\\"locationName\\\":\\\"MOTUKEA TERMINAL\\\",\\\"countryCode\\\":\\\"PG\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"PGPOM\\\"}},\\\"transport\\\":{\\\"transportMode\\\":\\\"MVS\\\",\\\"vessel\\\":{\\\"vesselIMONumber\\\":\\\"9431343\\\",\\\"carrierVesselCode\\\":\\\"E5U\\\",\\\"vesselName\\\":\\\"ALEXANDER L\\\"},\\\"carrierTradeLaneName\\\":\\\"ANZ/ANZ\\\",\\\"carrierDepartureVoyageNumber\\\":\\\"411S\\\",\\\"inducementLinkFlag\\\":\\\"false\\\",\\\"carrierServiceCode\\\":\\\"08H\\\",\\\"linkDirection\\\":\\\"S\\\",\\\"carrierCode\\\":\\\"A208HM\\\",\\\"routingType\\\":\\\"I\\\"}}]}],\\\"vesselOperatorCarrierCode\\\":\\\"MAEU\\\"}]}\"}");
        scheduleGeneratorProcessor.process(sqsMessage);
        Set<InttraSchedule> requiredInttraScheduleForTransshipment = new HashSet<>();
        InttraSchedule inttraSchedule = loadRequiredInttraSchedule("requiredInttraScheduleForTransshipment.json");
        requiredInttraScheduleForTransshipment.add(inttraSchedule);
        verify(elasticPreFetchElasticIndexer).updatePreFetchCache(requiredInttraScheduleForTransshipment);
    }
    @Test
    public void checkMearskMappingsForDirect() throws Exception {
        Message sqsMessage = new Message();
        sqsMessage.setBody("{\"scac\": \"MAEU\",\"carrierAPIResponse\": \"{\\\"oceanProducts\\\":[{\\\"carrierProductId\\\":\\\"77998036\\\",\\\"carrierProductSequenceId\\\":\\\"3\\\",\\\"productValidFromDate\\\":\\\"2016-06-11\\\",\\\"productValidToDate\\\":\\\"2023-03-18\\\",\\\"numberOfProductLinks\\\":\\\"1\\\",\\\"transportSchedules\\\":[{\\\"departureDateTime\\\":\\\"2023-02-25T09:20:00\\\",\\\"arrivalDateTime\\\":\\\"2023-03-15T19:42:00\\\",\\\"facilities\\\":{\\\"collectionOrigin\\\":{\\\"cityName\\\":\\\"Antwerp\\\",\\\"carrierSiteGeoID\\\":\\\"1ZB2Y2QKDDGV0\\\",\\\"locationName\\\":\\\"PSA Antwerp K913 Noordzee\\\",\\\"countryCode\\\":\\\"BE\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"BEANR\\\"},\\\"deliveryDestination\\\":{\\\"cityName\\\":\\\"Halifax\\\",\\\"carrierSiteGeoID\\\":\\\"0RE4OJX020V31\\\",\\\"locationName\\\":\\\"Halifax Terminal1 009, 2036\\\",\\\"countryCode\\\":\\\"CA\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"CAHAL\\\"}},\\\"firstDepartureVessel\\\":{\\\"vesselIMONumber\\\":\\\"9745550\\\",\\\"carrierVesselCode\\\":\\\"X9S\\\",\\\"vesselName\\\":\\\"CMA CGM LOUGA\\\"},\\\"transitTime\\\":\\\"26542\\\",\\\"transportLegs\\\":[{\\\"departureDateTime\\\":\\\"2023-02-25T09:20:00\\\",\\\"arrivalDateTime\\\":\\\"2023-03-15T19:42:00\\\",\\\"facilities\\\":{\\\"startLocation\\\":{\\\"cityName\\\":\\\"Antwerp\\\",\\\"carrierSiteGeoID\\\":\\\"1ZB2Y2QKDDGV0\\\",\\\"locationName\\\":\\\"PSA Antwerp K913 Noordzee\\\",\\\"countryCode\\\":\\\"BE\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"BEANR\\\"},\\\"endLocation\\\":{\\\"cityName\\\":\\\"Halifax\\\",\\\"carrierSiteGeoID\\\":\\\"0RE4OJX020V31\\\",\\\"locationName\\\":\\\"Halifax Terminal1 009, 2036\\\",\\\"countryCode\\\":\\\"CA\\\",\\\"locationType\\\":\\\"TERMINAL\\\",\\\"UNLocationCode\\\":\\\"CAHAL\\\",\\\"UNRegionCode\\\":\\\"NS\\\"}},\\\"transport\\\":{\\\"transportMode\\\":\\\"MVS\\\",\\\"vessel\\\":{\\\"vesselIMONumber\\\":\\\"9745550\\\",\\\"carrierVesselCode\\\":\\\"X9S\\\",\\\"vesselName\\\":\\\"CMA CGM LOUGA\\\"},\\\"carrierTradeLaneName\\\":\\\"EUR/NAM\\\",\\\"carrierDepartureVoyageNumber\\\":\\\"307W\\\",\\\"inducementLinkFlag\\\":\\\"false\\\",\\\"carrierServiceCode\\\":\\\"921\\\",\\\"carrierServiceName\\\":\\\"Canada Atlantic Express\\\",\\\"linkDirection\\\":\\\"W\\\",\\\"carrierCode\\\":\\\"T1921M\\\",\\\"routingType\\\":\\\"M\\\"}}]}],\\\"vesselOperatorCarrierCode\\\":\\\"MAEU\\\"}]}\"}");
        scheduleGeneratorProcessor.process(sqsMessage);
        Set<InttraSchedule> requiredInttraScheduleForDirect = new HashSet<>();
        InttraSchedule inttraSchedule = loadRequiredInttraSchedule("requiredInttraScheduleForDirect.json");
        requiredInttraScheduleForDirect.add(inttraSchedule);

        verify(elasticPreFetchElasticIndexer).updatePreFetchCache(requiredInttraScheduleForDirect);
    }
    private InttraSchedule loadRequiredInttraSchedule(String fileName) throws Exception {
        String jsonString =  TestUtil.loadResource(fileName);
        return ObjectMapperUtil.fromJsonString(jsonString, InttraSchedule.class);
    }
}