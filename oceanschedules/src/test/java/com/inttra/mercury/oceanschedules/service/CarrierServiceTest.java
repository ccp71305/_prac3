package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.oceanschedules.client.NetworkParticipantClient;
import com.inttra.mercury.oceanschedules.client.inttraNetworkServices.FormatClient;
import com.inttra.mercury.oceanschedules.client.inttraNetworkServices.IntegrationProfileClient;
import com.inttra.mercury.oceanschedules.client.inttraNetworkServices.IntegrationProfileFormatClient;
import com.inttra.mercury.oceanschedules.domain.Status;
import com.inttra.mercury.oceanschedules.domain.inttraNetworkServices.Format;
import com.inttra.mercury.oceanschedules.domain.inttraNetworkServices.IntegrationProfile;
import com.inttra.mercury.oceanschedules.domain.inttraNetworkServices.IntegrationProfileFormat;
import com.inttra.mercury.oceanschedules.restclient.OceanSchedulesRestExchangeService;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import mockit.Deencapsulation;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class CarrierServiceTest {

    @Mocked
    private ServiceLocator serviceLocator;

    @Mocked
    private NetworkParticipantClient networkParticipantClient;

    @Mocked
    private OceanSchedulesRestExchangeService oceanSchedulesRestExchangeService;

    @Mocked
    private FormatClient formatClient;

    @Mocked
    private IntegrationProfileFormatClient integrationProfileFormatClient;

    @Mocked
    private IntegrationProfileClient integrationProfileClient;

    private CarrierService carrierService;

    @Before
    public void setUp()  {
        carrierService = new CarrierService(serviceLocator, networkParticipantClient, oceanSchedulesRestExchangeService,
                formatClient, integrationProfileFormatClient, integrationProfileClient);
    }

    @Test
    public void getOceanSchedulesFormatIds() {
        List<Format> formats = new ArrayList<>();
        Format format = new Format();
        format.setId(2);
        format.setFormat("type 2");
        format.setDirectionCode("inbound");
        format.setContextCode("publishSchedule");
        format.setActive(true);
        formats.add(format);

        format = new Format();
        format.setId(3);
        format.setFormat("type 3");
        format.setDirectionCode("inbound");
        format.setContextCode("publishSchedule");
        format.setActive(true);
        formats.add(format);

        new Expectations() {{
            formatClient.getInboundOceanScheduleFormats();
            result = formats;
        }};
        List<Integer> formatIds = Deencapsulation.invoke(carrierService, "getOceanSchedulesFormatIds");
        assertEquals(2, formatIds.size());
    }

    @Test
    public void getOceanSchedulesIntegrationProfileIds() {
        List<Integer> formatIds = Arrays.asList(2, 3);

        List<IntegrationProfileFormat> integrationProfileFormats = new ArrayList<>();
        IntegrationProfileFormat integrationProfileFormat = new IntegrationProfileFormat();
        integrationProfileFormat.setIntegrationProfileId(2);
        integrationProfileFormat.setIntegrationProfileFormatId(2);
        integrationProfileFormat.setFormatId(2);
        integrationProfileFormat.setTransformer("transformer2");
        integrationProfileFormat.setActive(true);
        integrationProfileFormats.add(integrationProfileFormat);

        integrationProfileFormat = new IntegrationProfileFormat();
        integrationProfileFormat.setIntegrationProfileId(3);
        integrationProfileFormat.setIntegrationProfileFormatId(3);
        integrationProfileFormat.setFormatId(3);
        integrationProfileFormat.setTransformer("transformer3");
        integrationProfileFormat.setActive(true);
        integrationProfileFormats.add(integrationProfileFormat);

        new Expectations() {{
            integrationProfileFormatClient.getIntegrationProfileFormatsByFormatId(formatIds);
            result = integrationProfileFormats;
        }};
        List<Integer> integrationProfileIds = Deencapsulation.invoke(carrierService,
                "getOceanSchedulesIntegrationProfileIds",
                new Class<?>[]{List.class},
                formatIds);
        assertEquals(2, integrationProfileIds.size());
    }

    @Test
    public void getOceanSchedulesNetworkParticipantIds() {
        List<Integer> integrationProfileIds = Arrays.asList(2, 3);

        List<IntegrationProfile> integrationProfiles = new ArrayList<>();
        IntegrationProfile integrationProfile = new IntegrationProfile();
        integrationProfile.setIntegrationProfileId(2);
        integrationProfile.setName("name2");
        integrationProfile.setStatus(Status.Active);
        integrationProfile.setNetworkParticipantId("2");
        integrationProfiles.add(integrationProfile);

        integrationProfile = new IntegrationProfile();
        integrationProfile.setIntegrationProfileId(3);
        integrationProfile.setName("name3");
        integrationProfile.setStatus(Status.Active);
        integrationProfile.setNetworkParticipantId("3");
        integrationProfiles.add(integrationProfile);

        new Expectations() {{
            integrationProfileClient.getIntegrationProfileFilteredByIntegrationProfileId(integrationProfileIds);
            result = integrationProfiles;
        }};
        Set<Integer> networkParticipantIds = Deencapsulation.invoke(carrierService,
                "getOceanSchedulesNetworkParticipantIds",
                new Class<?>[]{List.class},
                integrationProfileIds);
        assertEquals(2, networkParticipantIds.size());
    }

    @Test
    public void getEdiConfiguredCarriers() {
        List<CarrierData> carrierDataList = new ArrayList<>();
        CarrierData carrierData = new CarrierData();
        carrierData.setId(1);
        carrierData.setScacCode("SCAC1");
        carrierDataList.add(carrierData);

        carrierData = new CarrierData();
        carrierData.setId(2);
        carrierData.setScacCode("SCAC2");
        carrierDataList.add(carrierData);

        carrierData = new CarrierData();
        carrierData.setId(3);
        carrierData.setScacCode("SCAC3");
        carrierDataList.add(carrierData);

        carrierData = new CarrierData();
        carrierData.setId(4);
        carrierData.setScacCode("SCAC4");
        carrierDataList.add(carrierData);

        List<Format> formats = new ArrayList<>();
        Format format = new Format();
        format.setId(2);
        format.setFormat("type 2");
        format.setDirectionCode("inbound");
        format.setContextCode("publishSchedule");
        format.setActive(true);
        formats.add(format);

        format = new Format();
        format.setId(3);
        format.setFormat("type 3");
        format.setDirectionCode("inbound");
        format.setContextCode("publishSchedule");
        format.setActive(true);
        formats.add(format);

        List<IntegrationProfileFormat> integrationProfileFormats = new ArrayList<>();
        IntegrationProfileFormat integrationProfileFormat = new IntegrationProfileFormat();
        integrationProfileFormat.setIntegrationProfileId(2);
        integrationProfileFormat.setIntegrationProfileFormatId(2);
        integrationProfileFormat.setFormatId(2);
        integrationProfileFormat.setTransformer("transformer2");
        integrationProfileFormat.setActive(true);
        integrationProfileFormats.add(integrationProfileFormat);

        integrationProfileFormat = new IntegrationProfileFormat();
        integrationProfileFormat.setIntegrationProfileId(3);
        integrationProfileFormat.setIntegrationProfileFormatId(3);
        integrationProfileFormat.setFormatId(3);
        integrationProfileFormat.setTransformer("transformer3");
        integrationProfileFormat.setActive(true);
        integrationProfileFormats.add(integrationProfileFormat);

        List<IntegrationProfile> integrationProfiles = new ArrayList<>();
        IntegrationProfile integrationProfile = new IntegrationProfile();
        integrationProfile.setIntegrationProfileId(2);
        integrationProfile.setName("name2");
        integrationProfile.setStatus(Status.Active);
        integrationProfile.setNetworkParticipantId("2");
        integrationProfiles.add(integrationProfile);

        integrationProfile = new IntegrationProfile();
        integrationProfile.setIntegrationProfileId(3);
        integrationProfile.setName("name3");
        integrationProfile.setStatus(Status.Active);
        integrationProfile.setNetworkParticipantId("3");
        integrationProfiles.add(integrationProfile);

        new Expectations() {{
            networkParticipantClient.getAllCarrierData();
            result = carrierDataList;

            formatClient.getInboundOceanScheduleFormats();
            result = formats;

            integrationProfileFormatClient.getIntegrationProfileFormatsByFormatId((List<Integer>)any);
            result = integrationProfileFormats;

            integrationProfileClient.getIntegrationProfileFilteredByIntegrationProfileId((List<Integer>)any);
            result = integrationProfiles;
        }};

        List<String> scacs = carrierService.getEdiConfiguredCarriers();
        assertEquals(2, scacs.size());
        assertTrue(scacs.contains("SCAC2"));
        assertTrue(scacs.contains("SCAC3"));

    }
}