package com.inttra.mercury.integrationprofileformat.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.integrationprofile.model.IntegrationProfileAttribute;
import com.inttra.mercury.integrationprofile.persistence.IntegrationProfileDao;
import com.inttra.mercury.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.integrationprofileformat.model.IntegrationProfileFormats;
import com.inttra.mercury.integrationprofileformat.model.SubscriptionIPF;
import com.inttra.mercury.integrationprofileformat.persistence.IntegrationProfileFormatDao;
import com.inttra.mercury.integrationprofileformat.persistence.IntegrationProfileFormatInttraDao;
import com.inttra.mercury.message.model.Format;
import com.inttra.mercury.message.persistence.FormatDao;
import com.inttra.mercury.networkparticipant.model.IdentifierType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.util.ResourceHelper;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
@Slf4j
public class SubscriptionIPFServiceTest {

    private static final String FORMAT_RESOURCE = "integrationprofileformat/common/formats.json";

    @Mock
    private IntegrationProfileDao integrationProfileDao;

    @Mock
    private FormatDao formatDao;

    @Mock
    private IntegrationProfileFormatDao integrationProfileFormatDao;

    @Mock
    private NetworkParticipantService networkParticipantService;

    @Mock
    private IntegrationProfileFormatInttraDao integrationProfileFormatInttraDao;

    private SubscriptionIPFService subscriptionIPFService;

    private int networkParticipantId = 200;

    @Before
    public void setUp() throws Exception {
        subscriptionIPFService = new SubscriptionIPFService(integrationProfileDao,
                formatDao, integrationProfileFormatDao, integrationProfileFormatInttraDao,
                networkParticipantService);

        List<Format> allformats = ResourceHelper.getJsonResource(FORMAT_RESOURCE, new TypeReference<List<Format>>() {});
        List<Format> inboundFormats = allformats.stream().filter(format -> "inbound".equalsIgnoreCase(format.getDirectionCode())).collect(Collectors.toList());
        List<Format> outboundFormats = allformats.stream().filter(format -> "outbound".equalsIgnoreCase(format.getDirectionCode())).collect(Collectors.toList());
        when(formatDao.getOutboundFormat()).thenReturn(allformats);
        when(formatDao.getOutboundFormat()).thenReturn(outboundFormats);
        when((formatDao.getInboundFormat())).thenReturn(inboundFormats);
        NetworkParticipant networkParticipant = ResourceHelper.getJsonResource("integrationprofileformat/common/networkparticipant_200.json", NetworkParticipant.class);
        when(networkParticipantService.getNetworkParticipantById(eq(networkParticipant.getId()))).thenReturn(Optional.of(networkParticipant)); // NpId = 200

    }

    @Test
    public void getIntegrationProfileFormatsForRequestBooking() {

        IntegrationProfile ipRequestNp = IntegrationProfile.builder().networkParticipantId(networkParticipantId).build();
        IntegrationProfile ipResponse = ResourceHelper.getJsonResource("integrationprofileformat/booking/integrationprofile_requestbooking.json", IntegrationProfile.class);
        when(integrationProfileDao.getIntegrationProfile(eq(ipRequestNp))).thenReturn(Arrays.asList(ipResponse));

        IntegrationProfileFormat ipfRequest = IntegrationProfileFormat.builder().integrationProfileId(ipResponse.getIntegrationProfileId()).build();
        IntegrationProfileFormats ipfResponses = ResourceHelper.getJsonResource("integrationprofileformat/booking/integrationprofileformat_requestbooking.json", IntegrationProfileFormats.class);
        when(integrationProfileFormatDao.getIntegrationProfileFormat(eq(ipfRequest))).thenReturn(ipfResponses.getIntegrationProfileFormats());

        List<SubscriptionIPF> subscriptionIPFList = subscriptionIPFService.getIntegrationProfileFormatsForBooking(IdentifierType.NetworkParticipantId, "200", Arrays.asList("requestbooking"));
        Assert.assertNotNull(subscriptionIPFList);
        Assert.assertEquals(6, subscriptionIPFList.size());
        Assert.assertNotNull(subscriptionIPFList.get(0));

        verify(formatDao, times(1)).getOutboundFormat();
        verify(networkParticipantService, times(1)).getNetworkParticipantById(anyInt());
        verify(integrationProfileDao, times(1)).getIntegrationProfile(eq(ipRequestNp));
        verify(integrationProfileFormatDao, times(1)).getIntegrationProfileFormat(eq(ipfRequest));
        verifyNoMoreInteractions(formatDao, networkParticipantService, integrationProfileDao, integrationProfileFormatDao, integrationProfileFormatInttraDao);

    }

    @Test
    public void getIntegrationProfileFormatsForConfirmBooking() {

        IntegrationProfile ipRequestNp = IntegrationProfile.builder().networkParticipantId(networkParticipantId).build();
        IntegrationProfile ipResponse = ResourceHelper.getJsonResource("integrationprofileformat/booking/integrationprofile_confirmbooking.json", IntegrationProfile.class);
        when(integrationProfileDao.getIntegrationProfile(eq(ipRequestNp))).thenReturn(Arrays.asList(ipResponse));

        IntegrationProfileFormat ipfRequest = IntegrationProfileFormat.builder().integrationProfileId(ipResponse.getIntegrationProfileId()).build();
        IntegrationProfileFormats ipfResponses = ResourceHelper.getJsonResource("integrationprofileformat/booking/integrationprofileformat_confirmbooking.json", IntegrationProfileFormats.class);
        when(integrationProfileFormatDao.getIntegrationProfileFormat(eq(ipfRequest))).thenReturn(ipfResponses.getIntegrationProfileFormats());

        List<SubscriptionIPF> subscriptionIPFList = subscriptionIPFService.getIntegrationProfileFormatsForBooking(IdentifierType.NetworkParticipantId, "200", Arrays.asList("confirmBooking"));
        Assert.assertNotNull(subscriptionIPFList);
        Assert.assertEquals(1, subscriptionIPFList.size());
        Assert.assertNotNull(subscriptionIPFList.get(0));

        verify(formatDao, times(1)).getOutboundFormat();
        verify(networkParticipantService, times(1)).getNetworkParticipantById(anyInt());
        verify(integrationProfileDao, times(1)).getIntegrationProfile(eq(ipRequestNp));
        verify(integrationProfileFormatDao, times(1)).getIntegrationProfileFormat(eq(ipfRequest));
        verifyNoMoreInteractions(formatDao, networkParticipantService, integrationProfileDao, integrationProfileFormatDao, integrationProfileFormatInttraDao);
    }

    @Test
    public void getIntegrationProfileFormatsForEDIBooking() {

        String ediID = "TEST001";

        IntegrationProfile ipResponse = ResourceHelper.getJsonResource("integrationprofileformat/booking/integrationprofile_requestbooking.json", IntegrationProfile.class);
        IntegrationProfileAttribute ediIdAttribute = IntegrationProfileAttribute.builder().code("ediId").value(ediID).build();
        IntegrationProfile ipRequestEdiId = IntegrationProfile.builder().integrationProfileAttributes(Arrays.asList(ediIdAttribute)).build();
        when(integrationProfileDao.getIntegrationProfile(eq(ipRequestEdiId))).thenReturn(Arrays.asList(ipResponse));

        IntegrationProfileFormat ipfRequest = IntegrationProfileFormat.builder().integrationProfileId(ipResponse.getIntegrationProfileId()).build();
        IntegrationProfileFormats ipfResponses = ResourceHelper.getJsonResource("integrationprofileformat/booking/integrationprofileformat_requestbooking.json", IntegrationProfileFormats.class);
        when(integrationProfileFormatDao.getIntegrationProfileFormat(eq(ipfRequest))).thenReturn(ipfResponses.getIntegrationProfileFormats());

        List<SubscriptionIPF> subscriptionIPFList = subscriptionIPFService.getIntegrationProfileFormatsForBooking(IdentifierType.EdiId, ediID, Arrays.asList("requestbooking"));
        Assert.assertNotNull(subscriptionIPFList);
        Assert.assertEquals(6, subscriptionIPFList.size());
        Assert.assertNotNull(subscriptionIPFList.get(0));

        verify(formatDao, times(1)).getOutboundFormat();
        verify(integrationProfileDao, times(1)).getIntegrationProfile(eq(ipRequestEdiId));
        verify(integrationProfileFormatDao, times(1)).getIntegrationProfileFormat(eq(ipfRequest));
        verifyNoMoreInteractions(formatDao, networkParticipantService, integrationProfileDao, integrationProfileFormatDao, integrationProfileFormatInttraDao);
    }

    @Test
    public void getIntegrationProfileFormatsForOceanSchedulesNetworkParticipant() {

        IntegrationProfile ipRequestNp = IntegrationProfile.builder().networkParticipantId(networkParticipantId).build();
        IntegrationProfile ipResponse = ResourceHelper.getJsonResource("integrationprofileformat/oceanschedules/integrationprofile_publishschedule.json", IntegrationProfile.class);
        when(integrationProfileDao.getIntegrationProfile(eq(ipRequestNp))).thenReturn(Arrays.asList(ipResponse));

        IntegrationProfileFormat ipfRequest = IntegrationProfileFormat.builder().integrationProfileId(ipResponse.getIntegrationProfileId()).build();
        IntegrationProfileFormats ipfResponses = ResourceHelper.getJsonResource("integrationprofileformat/oceanschedules/integrationprofileformat_publishschedule.json", IntegrationProfileFormats.class);
        when(integrationProfileFormatDao.getIntegrationProfileFormat(eq(ipfRequest))).thenReturn(ipfResponses.getIntegrationProfileFormats());

        List<SubscriptionIPF> subscriptionIPFList = subscriptionIPFService.getIntegrationProfileFormatsForOceanSchedules(IdentifierType.NetworkParticipantId, "200", Arrays.asList("publishSchedule"));
        Assert.assertNotNull(subscriptionIPFList);
        Assert.assertEquals(1, subscriptionIPFList.size());
        Assert.assertNotNull(subscriptionIPFList.get(0));

        verify(formatDao, times(1)).getOutboundFormat();
        verify(networkParticipantService, times(1)).getNetworkParticipantById(anyInt());
        verify(integrationProfileDao, times(1)).getIntegrationProfile(eq(ipRequestNp));
        verify(integrationProfileFormatDao, times(1)).getIntegrationProfileFormat(eq(ipfRequest));
        verifyNoMoreInteractions(formatDao, networkParticipantService, integrationProfileDao, integrationProfileFormatDao, integrationProfileFormatInttraDao);
    }

    @Test
    public void getIntegrationProfileFormatsForOceanSchedulesEDI() {

        String ediID = "IN2000";

        IntegrationProfile ipResponse = ResourceHelper.getJsonResource("integrationprofileformat/oceanschedules/integrationprofile_publishschedule.json", IntegrationProfile.class);
        IntegrationProfileAttribute ediIdAttribute = IntegrationProfileAttribute.builder().code("ediId").value(ediID).build();
        IntegrationProfile ipRequestEdiId = IntegrationProfile.builder().integrationProfileAttributes(Arrays.asList(ediIdAttribute)).build();
        when(integrationProfileDao.getIntegrationProfile(eq(ipRequestEdiId))).thenReturn(Arrays.asList(ipResponse));

        IntegrationProfileFormat ipfRequest = IntegrationProfileFormat.builder().integrationProfileId(ipResponse.getIntegrationProfileId()).build();
        IntegrationProfileFormats ipfResponses = ResourceHelper.getJsonResource("integrationprofileformat/oceanschedules/integrationprofileformat_publishschedule.json", IntegrationProfileFormats.class);
        when(integrationProfileFormatDao.getIntegrationProfileFormat(eq(ipfRequest))).thenReturn(ipfResponses.getIntegrationProfileFormats());

        List<SubscriptionIPF> subscriptionIPFList = subscriptionIPFService.getIntegrationProfileFormatsForOceanSchedules(IdentifierType.EdiId, ediID, Arrays.asList("publishSchedule"));
        Assert.assertNotNull(subscriptionIPFList);
        Assert.assertEquals(1, subscriptionIPFList.size());
        Assert.assertNotNull(subscriptionIPFList.get(0));

        verify(formatDao, times(1)).getOutboundFormat();
        verify(integrationProfileDao, times(1)).getIntegrationProfile(eq(ipRequestEdiId));
        verify(integrationProfileFormatDao, times(1)).getIntegrationProfileFormat(eq(ipfRequest));
        verifyNoMoreInteractions(formatDao, networkParticipantService, integrationProfileDao, integrationProfileFormatDao, integrationProfileFormatInttraDao);
    }

    @Test
    public void getIntegrationProfileFormatsForShippingInstructions() {
    }

    @Test
    public void getIntegrationProfileFormatForContainerEventsNetworkParticipant() {

        IntegrationProfile ipRequestNp = IntegrationProfile.builder().networkParticipantId(networkParticipantId).build();
        IntegrationProfile ipResponse = ResourceHelper.getJsonResource("integrationprofileformat/containerevents/integrationprofile_publishcontainerevent.json", IntegrationProfile.class);
        when(integrationProfileDao.getIntegrationProfile(eq(ipRequestNp))).thenReturn(Arrays.asList(ipResponse));

        IntegrationProfileFormat ipfRequest = IntegrationProfileFormat.builder().integrationProfileId(ipResponse.getIntegrationProfileId()).build();
        IntegrationProfileFormats ipfResponses = ResourceHelper.getJsonResource("integrationprofileformat/containerevents/integrationprofileformat_publishcontainerevent.json", IntegrationProfileFormats.class);
        when(integrationProfileFormatDao.getIntegrationProfileFormat(eq(ipfRequest))).thenReturn(ipfResponses.getIntegrationProfileFormats());

        List<SubscriptionIPF> subscriptionIPFList = subscriptionIPFService.getIntegrationProfileFormatForContainerEvents(IdentifierType.NetworkParticipantId, "200", Arrays.asList("requestbooking"));
        Assert.assertNotNull(subscriptionIPFList);
        Assert.assertEquals(6, subscriptionIPFList.size());
        Assert.assertNotNull(subscriptionIPFList.get(0));

        verify(formatDao, times(1)).getOutboundFormat();
        verify(networkParticipantService, times(1)).getNetworkParticipantById(anyInt());
        verify(integrationProfileDao, times(1)).getIntegrationProfile(eq(ipRequestNp));
        verify(integrationProfileFormatDao, times(1)).getIntegrationProfileFormat(eq(ipfRequest));
        verifyNoMoreInteractions(formatDao, networkParticipantService, integrationProfileDao, integrationProfileFormatDao, integrationProfileFormatInttraDao);

    }
}