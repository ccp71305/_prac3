package com.inttra.mercury.booking.outbound.custom;


import com.google.common.collect.ImmutableList;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.networkservices.subscription.model.Customization;
import org.testng.Assert;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class CustomizationHandlerTest {
    
    NetworkParticipantServiceImpl service;
    CustomizationHandler customizationHandler;
    CustomizationConfig config;
    EdiCustomizations ediCustomizations;
    
    Map<Integer, Map<String, String>> regionConfig = new HashMap<>();
    Map<Integer, Map<String, String>> globalIdConfig = new HashMap<>();
    
    @BeforeTest
    public void init() {
        
        Map<String, String> zimConfig = new HashMap<>();
        zimConfig.put(CustomizationHandler.DEFAULT, "ZDEF");
        zimConfig.put("US", "ZWEST");
        zimConfig.put("IN", "ZEAST");

        Map<String, String> coscoConfig = new HashMap<>();
        coscoConfig.put(CustomizationHandler.DEFAULT, "No Global ID");
        coscoConfig.put("777777", "KN");
        coscoConfig.put("888888", "DAMCO");        
        
        regionConfig.put(999999, zimConfig);
        
        config = mock(CustomizationConfig.class);
        when(config.getRegionConfig()).thenReturn(regionConfig);
        
        globalIdConfig.put(111111, coscoConfig);
        when(config.getGlobalIdConfig()).thenReturn(globalIdConfig);
        
        
        service = mock(NetworkParticipantServiceImpl.class);
        ediCustomizations = mock(EdiCustomizations.class);
        
        customizationHandler = new CustomizationHandler(config, service, ediCustomizations);
    }

    /**
     * Test no customziation is applied. No UnsupportedOperation or NPE should be thrown. 
     */
    @Test
    public void testApplyRegionFileToken_NotApplicable() {
        
        MetaData metaData = new MetaData();
        
        customizationHandler.applyRegionFileToken(111111,null, metaData);
        
        Assert.assertEquals(metaData.getProjections().size(), 0);
    }

    /**
     * Test customization is applied when party/region is found. 
     */
    @Test
    public void testApplyRegionFileToken_RegionApplied() {
        Geography geography = Geography.builder()
                .countryCode("US")
                .locationName("NYC")
                .unLocode("USNYC")
                .build();
        
        EnrichedAttributes attributes = new EnrichedAttributes();
        LocationAdditionalInfo additionalInfo = new LocationAdditionalInfo(LocationType.PlaceOfReceipt, geography, null, null, null);
        attributes.setTransactionLocationInfoList(ImmutableList.of(
                TestSupport.genRandomEnrichedLocation(LocationType.PlaceOfDelivery, "PLOD11"),
                additionalInfo,
                TestSupport.genRandomEnrichedLocation(LocationType.PlaceOfLoad, "POL22"),
                TestSupport.genRandomEnrichedLocation(LocationType.PlaceOfDischarge, "POD33")
        ));

        MetaData metaData = new MetaData();
        
        customizationHandler.applyRegionFileToken(999999, attributes, metaData);

        Assert.assertNotNull(metaData.getProjections().get(MetaData.Projection.FILE_TOKEN_REGION));
        Assert.assertEquals(metaData.getProjections().get(MetaData.Projection.FILE_TOKEN_REGION), "ZWEST");
    }

    /**
     * Test customization is applied with default region when no other region is found. 
     */
    @Test
    public void testApplyRegionFileToken_DefaultApplied() {
        Geography geography = Geography.builder()
                .countryCode("DE")
                .locationName("HAM")
                .unLocode("DEHAM")
                .build();

        EnrichedAttributes attributes = new EnrichedAttributes();
        LocationAdditionalInfo additionalInfo = new LocationAdditionalInfo(LocationType.PlaceOfReceipt, geography, null, null, null);
        attributes.setTransactionLocationInfoList(ImmutableList.of(
                TestSupport.genRandomEnrichedLocation(LocationType.PlaceOfDelivery, "PLOD11"),
                additionalInfo,
                TestSupport.genRandomEnrichedLocation(LocationType.PlaceOfLoad, "POL22"),
                TestSupport.genRandomEnrichedLocation(LocationType.PlaceOfDischarge, "POD33")
        ));

        MetaData metaData = new MetaData();

        customizationHandler.applyRegionFileToken(999999, attributes, metaData);
        
        Assert.assertNotNull(metaData.getProjections().get(MetaData.Projection.FILE_TOKEN_REGION));
        Assert.assertEquals(metaData.getProjections().get(MetaData.Projection.FILE_TOKEN_REGION),"ZDEF");
    }

    /**
     * Test no customziation is applied. No UnsupportedOperation or NPE should be thrown. 
     */
    @Test
    public void testApplyGlobalId_NotApplicable() {

        TransactionParty booker = TransactionParty.builder().partyINTTRACompanyId("777777").build();
        Booking booking = mock(Booking.class);
        when(booking.calcCarrier()).thenReturn(booker);
        
        Contract contract = new BookingRequestContract();

        customizationHandler.applyGlobalId(222222,null, booking);

        Assert.assertNull(contract.getGlobalId());
    }

    /**
     * Test no customziation is applied. No UnsupportedOperation or NPE should be thrown. 
     */
    @Test
    public void testApplyGlobalId_DefaultApplied() {

        TransactionParty booker = TransactionParty.builder().partyINTTRACompanyId("666666").build();
        Booking booking = mock(Booking.class);
        when(booking.calcBooker()).thenReturn(booker);
        
        NetworkParticipant participant = mock(NetworkParticipant.class);
        when(participant.getGlobalId()).thenReturn(null);
        when(participant.getInttraCompanyId()).thenReturn("666666");
        when(service.getByInttraCompanyId("666666")).thenReturn(Optional.of(participant));

        //Company without Global ID.
        Contract contract = new BookingRequestContract();
        customizationHandler.applyGlobalId(111111,contract, booking);
        Assert.assertEquals(contract.getGlobalId(), globalIdConfig.get(111111).get(CustomizationHandler.DEFAULT) );

        //Company with Global ID. 
        contract = new BookingRequestContract();
        when(participant.getGlobalId()).thenReturn("333333");
        customizationHandler.applyGlobalId(111111,contract, booking);

        Assert.assertEquals(contract.getGlobalId(), globalIdConfig.get(111111).get(CustomizationHandler.DEFAULT) );

    }

    /**
     * Test no customziation is applied. No UnsupportedOperation or NPE should be thrown. 
     */
    @Test
    public void testApplyGlobalId_GlobalIdApplied() {

        TransactionParty booker = TransactionParty.builder().partyINTTRACompanyId("777777").build();
        Booking booking = mock(Booking.class);
        when(booking.calcBooker()).thenReturn(booker);

        NetworkParticipant participant = mock(NetworkParticipant.class);
        when(participant.getGlobalId()).thenReturn("888888");
        when(participant.getInttraCompanyId()).thenReturn("777777");
        when(service.getByInttraCompanyId("777777")).thenReturn(Optional.of(participant));
        
        //Company w/o Global ID.
        Contract contract = new BookingRequestContract();
        contract = new BookingRequestContract();
        customizationHandler.applyGlobalId(111111, contract, booking);
        Assert.assertEquals(contract.getGlobalId(), globalIdConfig.get(111111).get("888888"));

    }

    @Test
    public void testApplyCompanySpecificEDICustomizations() {

        TransactionParty booker = TransactionParty.builder().partyINTTRACompanyId("777777").build();
        Booking booking = mock(Booking.class);
        when(booking.calcCarrier()).thenReturn(booker);

        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        contract.setBookingState(BookingState.CONFIRM);
        List<BCReference> confirmReferences = new ArrayList<>(Arrays.asList(
                new BCReference(BCReferenceType.ShipperReferenceNumber, "SICARRRFFSINOTEQTOBN1125_01"),
                new BCReference(BCReferenceType.FreightForwarderRefNumber, "FFCARRRFFSINOTEQTOBN1125_01"),
                new BCReference(BCReferenceType.BookingNumber, "BN2007022004"),
                new BCReference(BCReferenceType.PurchaseOrderNumber, "ON001Carrier01"),
                new BCReference(BCReferenceType.OutboundBookingAgentRefNumber, "CARR_AGEAgentReference"),

                new BCReference(BCReferenceType.ShipperReferenceNumber, "SICUSRFFSINOTEQTOBN1125_01"),
                new BCReference(BCReferenceType.ShipperReferenceNumber, "SICUSRFFSINOTEQTOBN1125_02"),
                new BCReference(BCReferenceType.ShipperReferenceNumber, "SICUSRFFSINOTEQTOBN1125_03"),
                new BCReference(BCReferenceType.FreightForwarderRefNumber, "FFCUSRFFSINOTEQTOBN1125_01"),
                new BCReference(BCReferenceType.FreightForwarderRefNumber, "FFCUSRFFSINOTEQTOBN1125_02"),
                new BCReference(BCReferenceType.FreightForwarderRefNumber, "FFCUSRFFSINOTEQTOBN1125_03"),
                new BCReference(BCReferenceType.PurchaseOrderNumber, "ON001qqqqqqqqqqqqqqqqqqqqqqqqqqqq01"),
                new BCReference(BCReferenceType.OutboundBookingAgentRefNumber, "CUS_AGE001OBAgentReference")
        ));

        List<BRReference> customerReferences = new ArrayList<>(Arrays.asList(
                new BRReference(BRReferenceType.ShipperReferenceNumber, "SICUSRFFSINOTEQTOBN1125_01"),
                new BRReference(BRReferenceType.ShipperReferenceNumber, "SICUSRFFSINOTEQTOBN1125_02"),
                new BRReference(BRReferenceType.ShipperReferenceNumber, "SICUSRFFSINOTEQTOBN1125_03"),
                new BRReference(BRReferenceType.FreightForwarderRefNumber, "FFCUSRFFSINOTEQTOBN1125_01"),
                new BRReference(BRReferenceType.FreightForwarderRefNumber, "FFCUSRFFSINOTEQTOBN1125_02"),
                new BRReference(BRReferenceType.FreightForwarderRefNumber, "FFCUSRFFSINOTEQTOBN1125_03"),
                new BRReference(BRReferenceType.PurchaseOrderNumber, "ON001qqqqqqqqqqqqqqqqqqqqqqqqqqqq01"),
                new BRReference(BRReferenceType.OutboundBookingAgentRefNumber, "CUS_AGE001OBAgentReference")
        ));
        contract.setReferences(confirmReferences);
        List<Customization> customizations = new ArrayList<>();
        List<String> carrierList = Arrays.asList("MSCU", "NCLU", "CA20");
        Customization customization = Customization.builder().enabled(true).name("kuehneNagelCustomization").carrierSCACs(carrierList).build();
        customizations.add(customization);
        EnrichedAttributes attributes = mock(EnrichedAttributes.class);
        TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("666666").partyScac("CA20").build();
        when(attributes.getResolvedParty(PartyRole.Carrier)).thenReturn(carrier);

        ediCustomizations = new EdiCustomizations();
        customizationHandler = new CustomizationHandler(config, service, ediCustomizations);

        customizationHandler.applyCommonEDICustomizations(contract, customerReferences);
        customizationHandler.applyCompanySpecificEDICustomizations(contract,attributes, customizations, customerReferences);
        Assert.assertEquals(contract.getReferences().size(), 6);
        //Check if Carrier RFF+FF & RFF+SI are removed & Customer ones are still present
        Assert.assertTrue(contract.getReferences().contains(new BCReference(BCReferenceType.FreightForwarderRefNumber, "FFCUSRFFSINOTEQTOBN1125_01")));
        Assert.assertTrue(contract.getReferences().contains(new BCReference(BCReferenceType.FreightForwarderRefNumber, "FFCUSRFFSINOTEQTOBN1125_02")));
        Assert.assertTrue(contract.getReferences().contains(new BCReference(BCReferenceType.FreightForwarderRefNumber, "FFCUSRFFSINOTEQTOBN1125_03")));
        Assert.assertFalse(contract.getReferences().contains(new BCReference(BCReferenceType.FreightForwarderRefNumber, "FFCARRRFFSINOTEQTOBN1125_01")));
        Assert.assertTrue(contract.getReferences().contains(new BCReference(BCReferenceType.BookingNumber, "BN2007022004")));
        Assert.assertTrue(contract.getReferences().contains(new BCReference(BCReferenceType.ShipperReferenceNumber, "ON001qqqqqqqqqqqqqqqqqqqqqqqqqqqq01")));
        Assert.assertFalse(contract.getReferences().contains(new BCReference(BCReferenceType.ShipperReferenceNumber, "SICARRRFFSINOTEQTOBN1125_01")));
        Assert.assertTrue(contract.getReferences().contains(new BCReference(BCReferenceType.OutboundBookingAgentRefNumber, "CUS_AGE001OBAgentReference")));
        Assert.assertFalse(contract.getReferences().contains(new BCReference(BCReferenceType.OutboundBookingAgentRefNumber, "CARR_AGEAgentReference")));
    }

    @Test
    public void testNoOutboundFileForMSC() {

        TransactionParty booker = TransactionParty.builder().partyINTTRACompanyId("777777").build();
        Booking booking = mock(Booking.class);
        when(booking.calcCarrier()).thenReturn(booker);

        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        contract.setBookingState(BookingState.CONFIRM);
        List<BCReference> confirmReferences = new ArrayList<>(Arrays.asList(
                new BCReference(BCReferenceType.BookingNumber, "CUBK001_SI1EQTOBN1125_01"),
                new BCReference(BCReferenceType.ShipperReferenceNumber, "CUBK001_SI1EQTOBN1125_01"),
                new BCReference(BCReferenceType.FreightForwarderRefNumber, "CARR001_SI1EQTOBN1125_01"),
                new BCReference(BCReferenceType.PurchaseOrderNumber, "CARR001_ON1EQTOBN1125_01"),

                new BCReference(BCReferenceType.ShipperReferenceNumber, "SICUSRFFSINOTEQTOBN1125_01"),
                new BCReference(BCReferenceType.FreightForwarderRefNumber, "CUBK001_SI1EQTOBN1125_01"),
                new BCReference(BCReferenceType.PurchaseOrderNumber, "ON001qqqqqqqqqqqqqqqqqqqqqqqqqqqq01")
        ));

        List<BRReference> customerReferences = new ArrayList<>(Arrays.asList(
                new BRReference(BRReferenceType.ShipperReferenceNumber, "SICUSRFFSINOTEQTOBN1125_01"),
                new BRReference(BRReferenceType.FreightForwarderRefNumber, "CUBK001_SI1EQTOBN1125_01"),
                new BRReference(BRReferenceType.PurchaseOrderNumber, "ON001qqqqqqqqqqqqqqqqqqqqqqqqqqqq01")
        ));
        contract.setReferences(confirmReferences);
        List<Customization> customizations = new ArrayList<>();
        List<String> carrierList = Arrays.asList("MSCU", "NCLU", "CA20");
        Customization customization = Customization.builder().enabled(true).name("kuehneNagelCustomization").carrierSCACs(carrierList).build();
        customizations.add(customization);
        EnrichedAttributes attributes = mock(EnrichedAttributes.class);
        TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("666666").partyScac("MSCU").build();
        when(attributes.getResolvedParty(PartyRole.Carrier)).thenReturn(carrier);

        ediCustomizations = new EdiCustomizations();
        customizationHandler = new CustomizationHandler(config, service, ediCustomizations);

        customizationHandler.applyCommonEDICustomizations(contract, customerReferences);
        boolean obFileTobeSent = customizationHandler.applyCompanySpecificEDICustomizations(contract,attributes, customizations, customerReferences);
        Assert.assertFalse(obFileTobeSent);
    }
    
    @Test
    public void testContractNumberFilenameToken(){
        final String contractNumber = "3456789345";
        String bookingID = TestSupport.genRandomString("BookingID_");
        String inttraReferenceNumber = TestSupport.genRandomString("inttraRefNumber_");

        // Booker & Carrier
        String bookerID = TestSupport.genRandomString("BOOKER_");
        String carrierId = TestSupport.genRandomString("CARRIER_");

        // Booker & Carrier TransactionParty         
        TransactionParty booker = TransactionParty.builder().partyINTTRACompanyId(bookerID).partyRole(PartyRole.Booker.toString()).build();
        TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId(carrierId).partyRole(PartyRole.Carrier.toString()).build();
        
        // BRReference 
        BRReference customerReferences = new BRReference(BRReferenceType.ContractNumber, contractNumber);

        BookingRequestContract bookingRequestContract = new BookingRequestContract();
        
        bookingRequestContract.addTransactionParty(booker); 
        bookingRequestContract.addTransactionParty(carrier);
        
        // set transaction references.
        bookingRequestContract
                .getReferences()
                .add(customerReferences);        
        
        BookingDetail bookingDetail = new BookingDetail(bookingID, inttraReferenceNumber, bookingRequestContract,
                java.util.Date.from(OffsetDateTime.now(Clock.systemUTC()).plusDays(400).toInstant()));
        bookingDetail.setState(BookingState.REQUEST);
        Booking booking = new Booking(bookingDetail);

        MetaData metaData = new MetaData();

        ediCustomizations = new EdiCustomizations();
        customizationHandler = new CustomizationHandler(config, service, ediCustomizations);
        customizationHandler.customize(null, null, booking, metaData);
        
        assertThat(metaData.getProjections().get(MetaData.Projection.FILE_TOKEN_CONTRACT_NUMBER)).isNotNull();
        assertThat(metaData.getProjections().get(MetaData.Projection.FILE_TOKEN_CONTRACT_NUMBER)).isEqualTo("_"+contractNumber);
        
    }

    @Test
    public void testFileNameTokenWithEmptyOrNullContractNumber(){
        final String contractNumber = null;
        String bookingID = TestSupport.genRandomString("BookingID_");
        String inttraReferenceNumber = TestSupport.genRandomString("inttraRefNumber_");

        // Booker & Carrier
        String bookerID = TestSupport.genRandomString("BOOKER_");
        String carrierId = TestSupport.genRandomString("CARRIER_");

        // Booker & Carrier TransactionParty         
        TransactionParty booker = TransactionParty.builder().partyINTTRACompanyId(bookerID).partyRole(PartyRole.Booker.toString()).build();
        TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId(carrierId).partyRole(PartyRole.Carrier.toString()).build();

        // BRReference 
        BRReference customerReferences = new BRReference(BRReferenceType.ContractNumber, contractNumber);

        BookingRequestContract bookingRequestContract = new BookingRequestContract();

        bookingRequestContract.addTransactionParty(booker);
        bookingRequestContract.addTransactionParty(carrier);

        // set transaction references.
        bookingRequestContract
                .getReferences()
                .add(customerReferences);

        BookingDetail bookingDetail = new BookingDetail(bookingID, inttraReferenceNumber, bookingRequestContract,
                java.util.Date.from(OffsetDateTime.now(Clock.systemUTC()).plusDays(400).toInstant()));
        bookingDetail.setState(BookingState.REQUEST);
        Booking booking = new Booking(bookingDetail);

        MetaData metaData = new MetaData();

        ediCustomizations = new EdiCustomizations();
        customizationHandler = new CustomizationHandler(config, service, ediCustomizations);
        customizationHandler.customize(null, null, booking, metaData);

        assertThat(metaData.getProjections().get(MetaData.Projection.FILE_TOKEN_CONTRACT_NUMBER)).isNotNull();
        assertThat(metaData.getProjections().get(MetaData.Projection.FILE_TOKEN_CONTRACT_NUMBER)).isEmpty();
    }
}
