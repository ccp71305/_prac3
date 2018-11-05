package com.inttra.mercury.booking.outbound.custom;


import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.util.MetaData;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import java.sql.Date;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class CustomizationHandlerTest {
    
    NetworkParticipantServiceImpl service;
    CustomizationHandler customizationHandler;
    CustomizationConfig config;
    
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
        
        customizationHandler = new CustomizationHandler(config, service);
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
        when(participant.getGlobalParentId()).thenReturn(null);
        when(participant.getInttraCompanyId()).thenReturn("666666");
        when(service.getByInttraCompanyId("666666")).thenReturn(Optional.of(participant));

        //Company without Global Parent.
        Contract contract = new BookingRequestContract();
        customizationHandler.applyGlobalId(111111,contract, booking);
        Assert.assertEquals(contract.getGlobalId(), globalIdConfig.get(111111).get(CustomizationHandler.DEFAULT) );

        //Company with Global Parent. 
        contract = new BookingRequestContract();
        when(participant.getGlobalParentId()).thenReturn(333333);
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
        when(participant.getGlobalParentId()).thenReturn(null);
        when(participant.getInttraCompanyId()).thenReturn("777777");
        when(service.getByInttraCompanyId("777777")).thenReturn(Optional.of(participant));
        
        //Company w/o Global parent.
        Contract contract = new BookingRequestContract();
        customizationHandler.applyGlobalId(111111, contract, booking);
        Assert.assertEquals(contract.getGlobalId(), globalIdConfig.get(111111).get("777777"));

        
        //Company w/ Global Parent 
        contract = new BookingRequestContract();
        when(participant.getGlobalParentId()).thenReturn(888888);
        customizationHandler.applyGlobalId(111111, contract, booking);
        Assert.assertEquals(contract.getGlobalId(), globalIdConfig.get(111111).get("888888"));

    }
}
