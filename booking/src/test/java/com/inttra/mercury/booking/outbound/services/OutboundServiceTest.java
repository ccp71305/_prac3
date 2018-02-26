package com.inttra.mercury.booking.outbound.services;

import com.amazonaws.services.s3.model.PutObjectResult;
import com.amazonaws.services.sqs.model.SendMessageResult;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.config.TransformerRouterConfig;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.networkservices.subscription.model.SubscriptionAction;
import com.inttra.mercury.booking.outbound.OutboundSupport;
import com.inttra.mercury.booking.outbound.enrichment.LocationEnrichment;
import com.inttra.mercury.booking.outbound.enrichment.PartyEnrichment;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.util.AWSSupport;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.Assert;
import org.mockito.Mockito;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

public class OutboundServiceTest {

    EnrichedAttributes enrichedAttributes;
    String bookerID = "99999";
    String carrierID = "88888";
    NetworkParticipant carrierNetworkParticipant;
    int carrierNetworkId = 88888;
    int locationId = 88999;
    List<SubscriptionAction> tranformerActions = new ArrayList<>();
    BookingConfig bookingConfig;
    AWSSupport awsSupport;
    TransformerRouterService transformerRouterService;
    EnrichmentService enrichmentService;
    SubscriptionService subscriptionService;
    private BookingRequestContract bookingRequestContract;

    @BeforeTest
    private void setUp() {

        setUpBookingRequest();
        setUpEnrichedAttributes();
        setUpEnrichmentService();
        setUpSubscriptionService();
        setUpTransformerRouterService();
    }

    private void setUpBookingRequest() {
        bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setBookingState(BookingRequestStateType.BookingRequest);

        // set parties.
        bookingRequestContract
            .getTransactionParties()
            .add(OutboundSupport.getTransactionParty(bookerID, PartyRole.Booker));
        bookingRequestContract
            .getTransactionParties()
            .add(OutboundSupport.getTransactionParty(carrierID, PartyRole.Carrier));
        // set locations.
        bookingRequestContract
            .getTransactionLocations()
            .add(OutboundSupport.getLocation(locationId, LocationType.PlaceOfDelivery));
    }

    private void setUpEnrichedAttributes() {
        enrichedAttributes = new EnrichedAttributes();
        enrichedAttributes.addTransactionParty(
            OutboundSupport.getTransactionParty(bookerID, PartyRole.Booker));
        enrichedAttributes.addTransactionParty(
            OutboundSupport.getTransactionParty(carrierID, PartyRole.Carrier));
        enrichedAttributes.addTransactionLocationInfo(
            OutboundSupport.getLocationAdditionalInfo(locationId, LocationType.PlaceOfDelivery));
    }

    private void setUpEnrichmentService() {
        carrierNetworkParticipant = new NetworkParticipant();
        carrierNetworkParticipant.setInttraCompanyId(carrierID);
        carrierNetworkParticipant.setId(carrierNetworkId);

        GeographyService geographyService = Mockito.mock(GeographyService.class);
        NetworkParticipantServiceImpl networkParticipantService =
            Mockito.mock(NetworkParticipantServiceImpl.class);

        Mockito.when(networkParticipantService.getByInttraCompanyId(bookerID))
            .thenReturn(Optional.ofNullable(OutboundSupport.getNetworkParticipant(bookerID)));
        Mockito.when(networkParticipantService.getByInttraCompanyId(carrierID))
            .thenReturn(Optional.ofNullable(OutboundSupport.getNetworkParticipant(carrierID)));

        Mockito.when(networkParticipantService.findAlias(Mockito.anyInt(), Mockito.anyInt()))
            .thenReturn(Optional.ofNullable(OutboundSupport.getTestAlias()));

        Location location = OutboundSupport.getLocation(locationId, LocationType.PlaceOfDelivery);
        LocationAdditionalInfo locationAdditionalInfo =
            OutboundSupport.getLocationAdditionalInfo(locationId, LocationType.PlaceOfDelivery);

        Mockito.when(geographyService.findAlias(Mockito.anyInt(), Mockito.anyInt()))
            .thenReturn(Optional.ofNullable(OutboundSupport.getTestAlias()));

        PartyEnrichment partyEnrichment = new PartyEnrichment(networkParticipantService);
        LocationEnrichment locationEnrichment = new LocationEnrichment(geographyService);

        enrichmentService = new EnrichmentService(locationEnrichment, partyEnrichment);
    }

    private void setUpSubscriptionService() {
        subscriptionService = Mockito.mock(SubscriptionService.class);
        List<Subscription> subscriptionList = OutboundSupport.getStubbedSubscription();
        Mockito.when(subscriptionService.getSubscriptions(bookingRequestContract))
            .thenReturn(subscriptionList);
    }

    private void setUpTransformerRouterService() {
        bookingConfig = Mockito.mock(BookingConfig.class);
        TransformerRouterConfig transformerRouterConfig = new TransformerRouterConfig();
        transformerRouterConfig.setS3BucketName(TestSupport.genRandomString("S3_BUCKET_"));
        transformerRouterConfig.setSqsUrl(TestSupport.genRandomString("SQS_URL_"));
        Mockito.when(bookingConfig.getTransformerRouterConfig()).thenReturn(transformerRouterConfig);

        awsSupport = Mockito.mock(AWSSupport.class);
        PutObjectResult putObjectResult = new PutObjectResult();
        SendMessageResult sendMessageResult = new SendMessageResult();

        Mockito.when(
            awsSupport.putObjectToS3(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
            .thenReturn(putObjectResult);
        Mockito.when(awsSupport.sendMessageToSQS(Mockito.anyString(), Mockito.anyString()))
            .thenReturn(sendMessageResult);

        transformerRouterService = new TransformerRouterService(bookingConfig, awsSupport);
    }

    @Test
    public void testProcessBookingOutbound() throws Exception {

        OutboundService outboundService =
            new OutboundService(enrichmentService, subscriptionService, transformerRouterService);
        outboundService.process(bookingRequestContract, enrichedAttributes);

        Assert.assertNotNull(bookingRequestContract);
        Assert.assertNotNull(bookingRequestContract.getTransactionParties());
        Assert.assertEquals(2, bookingRequestContract.getTransactionParties().size());
        Assert.assertNotNull(
            bookingRequestContract.getTransactionParties().get(0).getPartyResolvedAlias());
        Assert.assertNotNull(
            bookingRequestContract.getTransactionParties().get(1).getPartyResolvedAlias());

        Assert.assertNotNull(bookingRequestContract.getTransactionLocations());
        Assert.assertEquals(1, bookingRequestContract.getTransactionLocations().size());
        Assert.assertNotNull(
            bookingRequestContract.getTransactionLocations().get(0).getLocationResolvedAlias());


        Mockito.verify(awsSupport).sendMessageToSQS(Mockito.anyString(), Mockito.anyString());
        Mockito.verify(awsSupport)
            .putObjectToS3(Mockito.anyString(), Mockito.anyString(), Mockito.anyString());
        Mockito.verifyNoMoreInteractions(awsSupport);
    }
}
