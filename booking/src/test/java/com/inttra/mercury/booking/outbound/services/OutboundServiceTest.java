package com.inttra.mercury.booking.outbound.services;

import com.amazonaws.services.s3.model.PutObjectResult;
import com.amazonaws.services.sqs.model.SendMessageResult;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.common.messaging.SQSClient;
import com.inttra.mercury.booking.common.s3.S3WorkspaceService;
import com.inttra.mercury.booking.config.AppianWayConfig;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentSizeCode;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentSizeCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.networkservices.subscription.SubscriptionServiceImpl;
import com.inttra.mercury.booking.networkservices.subscription.model.Action;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.outbound.OutboundSupport;
import com.inttra.mercury.booking.outbound.email.OutboundEmailSender;
import com.inttra.mercury.booking.outbound.enrichment.EquipmentEnrichment;
import com.inttra.mercury.booking.outbound.enrichment.LocationEnrichment;
import com.inttra.mercury.booking.outbound.enrichment.PackageEnrichment;
import com.inttra.mercury.booking.outbound.enrichment.PartyEnrichment;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.email.service.TemplateEmailSender;
import org.junit.Assert;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;
import sun.jvm.hotspot.oops.Metadata;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;

public class OutboundServiceTest {

    EnrichedAttributes enrichedAttributes;
    String bookerID = "88888";
    String carrierID = "999999";
    NetworkParticipant carrierNetworkParticipant;
    int carrierNetworkId = 88888;
    int locationId = 88999;
    List<Action> tranformerActions = new ArrayList<>();
    BookingConfig bookingConfig;
    TransformerService transformerService;
    EnrichmentService enrichmentService;
    SubscriptionServiceImpl subscriptionProvider;
    SQSClient sqsClient;
    S3WorkspaceService s3Service;
    private BookingRequestContract bookingRequestContract;
    private NetworkParticipantServiceImpl networkParticipantService;
    ReferenceDataService referenceDataService;
    String equipmentSizeCodeValue;
    String equipmentGroupCodeValue;
    List<Subscription> subscriptionList;

    @BeforeTest
    private void setUp() throws  Exception {
        setUpBookingRequest();
        setUpEnrichedAttributes();
        setUpEnrichmentService();
        setUpNetworkParticipantService();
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
        Equipment equipment = new Equipment();
        equipment.setEquipmentSizeCode(EquipmentSizeCode.builder()
            .sizeCodeType(EquipmentSizeCodeType.ISO.toString())
            .sizeCodeValue(equipmentSizeCodeValue).build());
        equipment.setHaulage(EquipmentHaulage.builder().build());
        bookingRequestContract.setEquipments(Arrays.asList(equipment));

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

        equipmentSizeCodeValue = TestSupport.genRandomString("TYPECODE_");
        equipmentGroupCodeValue = TestSupport.genRandomString("GROUP_CODE");

        GeographyService geographyService = mock(GeographyService.class);
        NetworkParticipantServiceImpl networkParticipantService =
            mock(NetworkParticipantServiceImpl.class);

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

        ContainerType containerType = ContainerType.builder()
            .typeCode(equipmentSizeCodeValue)
            .groupCode(equipmentGroupCodeValue)
            .build();
        referenceDataService = mock(ReferenceDataService.class);
        Mockito.when(referenceDataService.getContainerGroupType(equipmentSizeCodeValue))
            .thenReturn(Optional.ofNullable(containerType));

        PartyEnrichment partyEnrichment = new PartyEnrichment(networkParticipantService);
        LocationEnrichment locationEnrichment = new LocationEnrichment(geographyService);
        PackageEnrichment packageEnrichment = new PackageEnrichment();
        EquipmentEnrichment equipmentEnrichment = new EquipmentEnrichment(referenceDataService);

        enrichmentService = new EnrichmentService(locationEnrichment,
            partyEnrichment,
            packageEnrichment,
            equipmentEnrichment);
    }

    private void setUpSubscriptionService() throws Exception {
        subscriptionProvider = mock(SubscriptionServiceImpl.class);
        subscriptionList = OutboundSupport.getStubbedSubscription();
        Mockito.when(subscriptionProvider.getSubscriptions(Mockito.anyList(), Mockito.anyString()))
        .thenReturn(subscriptionList);
    }

    private void setUpNetworkParticipantService() {
        NetworkParticipant networkParticipant = NetworkParticipant.builder()
            .inttraCompanyId(carrierID)
            .id(10)
            .build();
        networkParticipantService = mock(NetworkParticipantServiceImpl.class);
        Mockito.when(networkParticipantService.getByInttraCompanyId(carrierID)).thenReturn(Optional.of(networkParticipant));
    }

    private void setUpTransformerRouterService() {
        transformerService = mock(TransformerService.class);
    }

    @Test
    public void testProcessBookingOutbound() throws Exception {
        OutboundEmailSender outboundEmailSender = mock(OutboundEmailSender.class);
        OutboundServiceImpl outboundService =
            new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService, outboundEmailSender);
        outboundService.process(bookingRequestContract, enrichedAttributes);


        subscriptionList.forEach(
                s -> {
                    ArgumentCaptor<Contract> contractArgumentCaptor = ArgumentCaptor.forClass(Contract.class);

                    List<String> emails = s.getErrorEmailActions().stream().map(Action::getRefId).collect(Collectors.toList());
                    Mockito.verify(transformerService).sendToTransformer(contractArgumentCaptor.capture(),
                            any(), any());

                    Contract contract = contractArgumentCaptor.getValue();

                    Assert.assertNotNull(contract);
                    Assert.assertNotNull(contract.getTransactionParties());
                    Assert.assertEquals(2, contract.getTransactionParties().size());
                    Assert.assertNotNull(
                            contract.getTransactionParties().get(0).getPartyResolvedAlias());
                    Assert.assertNotNull(
                            contract.getTransactionParties().get(1).getPartyResolvedAlias());

                    Assert.assertNotNull(contract.getTransactionLocations());
                    Assert.assertEquals(1, contract.getTransactionLocations().size());
                    Assert.assertNotNull(
                            contract.getTransactionLocations().get(0).getLocationResolvedAlias());
                }
        );
    }

    @Test
    public void testProcessValidationErrorOutbound() throws Exception {
        OutboundEmailSender outboundEmailSender = mock(OutboundEmailSender.class);
        OutboundServiceImpl outboundService =
                new OutboundServiceImpl(enrichmentService, subscriptionProvider, transformerService, networkParticipantService, outboundEmailSender);

        MessageSupport messages = new MessageSupport("OutboundServiceTestMessages");

        List<ValidationError> errors = new ArrayList<>();

        ValidationError error = (new ValidationError.ValidationErrorBuilder()).messages(messages).code("224160").build();
        errors.add(error);


        MetaData metadata = mock(MetaData.class);
        outboundService.processValidationErrors(bookingRequestContract, enrichedAttributes, errors, metadata);

        subscriptionList.forEach(
                s -> {
                    List<String> emails = s.getErrorEmailActions().stream().map(Action::getRefId).collect(Collectors.toList());
                    Mockito.verify(outboundEmailSender).sendValidationErrorEmail(any(BookingRequestContract.class),
                            eq(errors), eq(emails), eq(metadata));

                }
        );

    }
}
