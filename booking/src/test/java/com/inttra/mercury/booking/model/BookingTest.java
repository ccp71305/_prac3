package com.inttra.mercury.booking.model;

import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulageDate;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.Common.Types.HaulageDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentSizeCode;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.TransportLocation;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.util.CollectionSupport;

public class BookingTest {

    @Test
    public void testCalcCarrier() {
        List<TransactionParty> parties = new ArrayList<>();
        parties.add(TransactionParty.builder()
            .partyRole(PartyRole.Carrier.name())
            .partyINTTRACompanyId("carrierId")
            .partyName1("carrierName")
            .partyScac("carrierScac")
            .build());
        BookingDetail detail = new BookingDetail();
        detail.setState(BookingState.CONFIRM);
        detail.setEnrichedAttributes(EnrichedAttributes.builder().transactionPartyList(parties).build());
        Booking booking = new Booking(detail);

        // Test
        Party result = booking.calcCarrier();

        Assert.assertNotNull(result);
        Assert.assertEquals(result, SimpleParty.builder()
                .partyRole(PartyRole.Carrier)
                .partyId("carrierId")
                .partyName1("carrierName")
                .partyScac("carrierScac")
                .build());
    }

    @Test
    public void testCalcCarrierCounterParties() {

        // shipper and forwarder
        BookingDetail detail0 = new BookingDetail();
        detail0.setShipperId("shipperId");
        detail0.setShipperName("shipperName");
        detail0.setForwarderId("forwarderId");
        detail0.setForwarderName("forwarderName");
        
        Booking booking0 = new Booking(detail0);

        Set<Party> counterParties0 = booking0.calcValidRequestParties();
        Assert.assertNotNull(counterParties0);
        Assert.assertEquals(counterParties0.size(), 2);
        Assert.assertTrue(
            counterParties0.contains(SimpleParty.builder()
            		.partyRole(PartyRole.Shipper)
            		.partyId("shipperId")
            		.partyName1("shipperName")
            		.build()));
        Assert.assertTrue(
            counterParties0.contains(SimpleParty.builder()
            		.partyRole(PartyRole.Forwarder)
            		.partyId("forwarderId")
            		.partyName1("forwarderName")
            		.build()));

        // shipper only
        BookingDetail detail1 = new BookingDetail();
        detail1.setShipperId("shipperId");
        detail1.setShipperName("shipperName");
        
        Booking booking1 = new Booking(detail1);

        Set<Party> counterParties1 = booking1.calcValidRequestParties();
        Assert.assertNotNull(counterParties1);
        Assert.assertEquals(counterParties1.size(), 1);
        Assert.assertTrue(
            counterParties1.contains(SimpleParty.builder()
            		.partyRole(PartyRole.Shipper)
            		.partyId("shipperId")
            		.partyName1("shipperName")
            		.build()));

        // forwarder only
        BookingDetail detail2 = new BookingDetail();
        detail2.setForwarderId("forwarderId");
        detail2.setForwarderName("forwarderName");
        
        Booking booking2 = new Booking(detail2);
        
        Set<Party> counterParties2 = booking2.calcValidRequestParties();
        Assert.assertNotNull(counterParties2);
        Assert.assertEquals(counterParties2.size(), 1);
        Assert.assertTrue(
            counterParties2.contains(SimpleParty.builder()
            		.partyRole(PartyRole.Forwarder)
            		.partyId("forwarderId")
            		.partyName1("forwarderName")
            		.build()));

        // no counterparties
        Booking booking3 = new Booking();
        Set<Party> counterParties3 = booking3.calcValidRequestParties();
        Assert.assertNotNull(counterParties3);
        Assert.assertTrue(counterParties3.isEmpty());
    }
    
    @Test
    public void testCalcCreatedLastModifiedDateUtc() {

    	Contract contract0 = Mockito.mock(Contract.class);
    	Mockito.when(contract0.getCreationDate()).thenReturn(new Date(LocalDateTime.parse("2017-12-25T01:23:45")));
    	Mockito.when(contract0.getMessageDate()).thenReturn(new Date(LocalDateTime.parse("2017-12-25T04:56:00")));
    	Audit audit0 = Mockito.mock(Audit.class);
    	Mockito.when(audit0.getCreatedDateUtc()).thenReturn(OffsetDateTime.of(LocalDateTime.parse("2017-12-25T01:23:45"), ZoneOffset.UTC));
    	Mockito.when(audit0.getLastModifiedDateUtc()).thenReturn(OffsetDateTime.of(LocalDateTime.parse("2017-12-25T01:23:45"), ZoneOffset.UTC));
    	Mockito.when(audit0.getCreatedBy()).thenReturn("arglebargle");
    	Mockito.when(audit0.getLastModifiedBy()).thenReturn("arglebargle");
    	BookingDetail detail0 = Mockito.mock(BookingDetail.class);
    	Mockito.when(detail0.getAudit()).thenReturn(audit0);
    	Mockito.when(detail0.getPayload()).thenReturn(contract0);

    	Contract contract1 = Mockito.mock(Contract.class);
    	Mockito.when(contract1.getCreationDate()).thenReturn(new Date(LocalDateTime.parse("2017-12-28T01:23:45")));
    	Mockito.when(contract1.getMessageDate()).thenReturn(new Date(LocalDateTime.parse("2017-12-28T04:56:00")));
    	Audit audit1 = Mockito.mock(Audit.class);
    	Mockito.when(audit1.getCreatedDateUtc()).thenReturn(OffsetDateTime.of(LocalDateTime.parse("2017-12-28T01:23:45"), ZoneOffset.UTC));
    	Mockito.when(audit1.getLastModifiedDateUtc()).thenReturn(OffsetDateTime.of(LocalDateTime.parse("2017-12-28T01:23:45"), ZoneOffset.UTC));
    	Mockito.when(audit1.getCreatedBy()).thenReturn("charlie");
    	Mockito.when(audit1.getLastModifiedBy()).thenReturn("charlie");
    	BookingDetail detail1 = Mockito.mock(BookingDetail.class);
    	Mockito.when(detail1.getAudit()).thenReturn(audit1);
    	Mockito.when(detail1.getPayload()).thenReturn(contract1);

    	Contract contract2 = Mockito.mock(Contract.class);
    	Mockito.when(contract2.getCreationDate()).thenReturn(new Date(LocalDateTime.parse("2018-01-02T01:23:45")));
    	Mockito.when(contract2.getMessageDate()).thenReturn(new Date(LocalDateTime.parse("2018-01-02T04:56:00")));
    	Audit audit2 = Mockito.mock(Audit.class);
    	Mockito.when(audit2.getCreatedDateUtc()).thenReturn(OffsetDateTime.of(LocalDateTime.parse("2017-12-28T01:23:45"), ZoneOffset.UTC));
    	Mockito.when(audit2.getLastModifiedDateUtc()).thenReturn(OffsetDateTime.of(LocalDateTime.parse("2017-12-28T01:23:45"), ZoneOffset.UTC));
    	Mockito.when(audit2.getCreatedBy()).thenReturn("manucher");
    	Mockito.when(audit2.getLastModifiedBy()).thenReturn("manucher");
    	BookingDetail detail2 = Mockito.mock(BookingDetail.class);
    	Mockito.when(detail2.getAudit()).thenReturn(audit2);
    	Mockito.when(detail2.getPayload()).thenReturn(contract2);

    	List<BookingDetail> details = CollectionSupport.list(detail0, detail1, detail2);
    	
    	Booking booking = new Booking(details);
    			
    	OffsetDateTime createdDateUtc = booking.calcCreatedDateUtc();
    	
    	Assert.assertNotNull(createdDateUtc);
    	Assert.assertEquals(createdDateUtc, detail0.getAudit().getCreatedDateUtc());

		OffsetDateTime lastModifiedDateUtc = booking.calcLastModifiedDateUtc();
    	
    	Assert.assertNotNull(lastModifiedDateUtc);
    	Assert.assertEquals(lastModifiedDateUtc, detail2.getAudit().getCreatedDateUtc());
    	
    	String lastModifiedBy = booking.calcLastModifiedBy();
    	
    	Assert.assertNotNull(lastModifiedBy);
    	Assert.assertEquals(lastModifiedBy, audit2.getLastModifiedBy());
    	
    }

    private Booking newBookingWithLegs(Leg reqLeg, List<Leg> confLegs, Leg amendLeg) {

		String bookingId = TestSupport.genRandomString("BOOKING_");
    	String inttraReferenceNumber = TestSupport.genRandomString("INTTRARef");
    	java.util.Date expiresOn = new java.util.Date();
    	
    	BookingRequestContract req = new BookingRequestContract();
    	req.setBookingState(BookingState.REQUEST);
    	req.addTransportLeg(reqLeg);
    	
    	BookingDetail detail0 = new BookingDetail(bookingId, inttraReferenceNumber, req, expiresOn);
    	detail0.setState(BookingState.REQUEST);

    	ConfirmPendingMessage conf = new ConfirmPendingMessage();
    	conf.setBookingState(BookingState.CONFIRM);
    	for (Leg confLeg : confLegs) {
    		conf.addTransportLeg(confLeg);
    	}
    			
    	BookingDetail detail1 = new BookingDetail(bookingId, inttraReferenceNumber, conf, expiresOn);
    	detail1.setState(BookingState.CONFIRM);

    	Booking booking;
    	if (amendLeg != null) {

    		BookingRequestContract amend = new BookingRequestContract();
        	amend.setBookingState(BookingState.AMEND);
        	amend.addTransportLeg(amendLeg);
        	if (amendLeg != null) {
        		amend.addTransportLeg(amendLeg);
        	}
        			
        	BookingDetail detail2 = new BookingDetail(bookingId, inttraReferenceNumber, amend, expiresOn);
        	detail2.setState(BookingState.AMEND);
        	
        	booking = new Booking(CollectionSupport.list(detail0, detail1, detail2));
    		
    	}
    	else {
    		booking = new Booking(CollectionSupport.list(detail0, detail1));
    	}

    	return booking;
    }
    
    @Test
    public void testCalcTransportLegs() {

        Leg reqLeg = new Leg();
    	reqLeg.setStage(TransportStageType.MainCarriage);
    	reqLeg.setVesselName(TestSupport.genRandomString("BR_VESSEL_"));
    	reqLeg.setConveyanceNumber(TestSupport.genRandomString("BR_CONVEYANCE_NUMBER_"));

        Leg confLeg = new Leg();
    	confLeg.setStage(TransportStageType.MainCarriage);
    	confLeg.setVesselName(TestSupport.genRandomString("BC_VESSEL_"));
    	confLeg.setConveyanceNumber(TestSupport.genRandomString("BC_CONVEYANCE_NUMBER_"));

        Leg amendLeg = new Leg();
    	amendLeg.setStage(TransportStageType.MainCarriage);
    	amendLeg.setVesselName(TestSupport.genRandomString("BR_VESSEL_"));
    	amendLeg.setConveyanceNumber(TestSupport.genRandomString("BR_CONVEYANCE_NUMBER_"));

    	Booking booking = newBookingWithLegs(reqLeg, CollectionSupport.list(confLeg), amendLeg);

    	
    	List<TransportLeg> legs = booking.calcTransportLegs();
    	
    	Assert.assertNotNull(legs);
    	Assert.assertEquals(legs.size(), 2);
    	Assert.assertEquals(legs.get(0), amendLeg);
    	Assert.assertEquals(legs.get(1), amendLeg);

    	
    	String firstLegVesselName = booking.calcFirstLegVesselName();
    	
    	Assert.assertNotNull(firstLegVesselName);
    	Assert.assertEquals(firstLegVesselName, amendLeg.getVesselName());
    	
    	String firstLegConveyanceNumber = booking.calcFirstLegConveyanceNumber();
    	
    	Assert.assertNotNull(firstLegConveyanceNumber);
    	Assert.assertEquals(firstLegConveyanceNumber, amendLeg.getConveyanceNumber());
    	String mainCarriageVesselName = booking.calcMainCarriageVesselName();

    	Assert.assertNotNull(mainCarriageVesselName);
    	Assert.assertEquals(mainCarriageVesselName, amendLeg.getVesselName());
    	
    	String mainCarriageConveyanceNumber = booking.calcMainCarriageConveyanceNumber();
    	
    	Assert.assertNotNull(mainCarriageConveyanceNumber);
    	Assert.assertEquals(mainCarriageConveyanceNumber, amendLeg.getConveyanceNumber());

    }
    
    @Test
    public void testGetShipmentId() {

    	BookingDetail detail0 = Mockito.mock(BookingDetail.class);
    	Mockito.when(detail0.getShipmentId()).thenReturn("0");
    	
    	BookingDetail detail1 = Mockito.mock(BookingDetail.class);
    	Mockito.when(detail1.getShipmentId()).thenReturn("1");
    	
    	Booking booking = new Booking(CollectionSupport.list(detail0, detail1));
    	
    	String shipmentId = booking.getShipmentId();
    	
    	Assert.assertNotNull(shipmentId);
    	Assert.assertEquals(shipmentId, "1");

    }
    
    @Test
    public void testGetConsigneeName() {
    	
    	String consignee0Name = TestSupport.genRandomString("CONSIGNEE_");
    	TransactionParty consignee0 = Mockito.mock(TransactionParty.class);
    	Mockito.when(consignee0.getPartyName()).thenReturn(consignee0Name);
    	Mockito.when(consignee0.calcPartyRole()).thenReturn(PartyRole.Consignee);
    	
    	BookingRequestContract req = Mockito.mock(BookingRequestContract.class);
    	Mockito.when(req.getParties()).thenReturn(CollectionSupport.list(consignee0));
    	
    	BookingDetail detail0 = Mockito.mock(BookingDetail.class);
    	Mockito.when(detail0.getPayload()).thenReturn(req);
    	Mockito.when(detail0.getConsigneeName()).thenReturn(consignee0Name);
    	
    	String consignee1Name = TestSupport.genRandomString("CONSIGNEE_");
    	TransactionParty consignee1 = Mockito.mock(TransactionParty.class);
    	Mockito.when(consignee1.getPartyName()).thenReturn(consignee1Name);
    	Mockito.when(consignee1.calcPartyRole()).thenReturn(PartyRole.Consignee);

    	BookingRequestContract amend = Mockito.mock(BookingRequestContract.class);
    	Mockito.when(amend.getParties()).thenReturn(CollectionSupport.list(consignee1));

    	BookingDetail detail1 = Mockito.mock(BookingDetail.class);
    	Mockito.when(detail1.getPayload()).thenReturn(amend);
    	Mockito.when(detail1.getConsigneeName()).thenReturn(consignee1Name);

    	Booking booking = new Booking(CollectionSupport.list(detail0, detail1));

    	String consigneeName = booking.getConsigneeName();
    	
    	Assert.assertNotNull(consigneeName);
    	Assert.assertEquals(consigneeName, consignee1Name);

    }
    
    @Test
    public void testCalcReferenceValues() {
    	
    	BRReference contractNumber0 = new BRReference(BRReferenceType.ContractNumber, TestSupport.genRandomString("CONTRACT_NUMBER_"));
    	BRReference billOfLadingNumber = new BRReference(BRReferenceType.BillOfLadingNumber, TestSupport.genRandomString("BILL_OF_LADING_NUMBER_"));

    	BookingRequestContract req = Mockito.mock(BookingRequestContract.class);
    	Mockito.when(req.calcTransactionReferences()).thenReturn(CollectionSupport.list(contractNumber0, billOfLadingNumber));
    	
    	BookingDetail detail0 = Mockito.mock(BookingDetail.class);
    	Mockito.when(detail0.getPayload()).thenReturn(req);

    	BCReference contractNumber1 = new BCReference(BCReferenceType.ContractNumber, TestSupport.genRandomString("CONTRACT_NUMBER_"));
    	
    	ConfirmPendingMessage confirm = Mockito.mock(ConfirmPendingMessage.class);
    	Mockito.when(confirm.calcTransactionReferences()).thenReturn(CollectionSupport.list(contractNumber1));
    	
    	BookingDetail detail1 = Mockito.mock(BookingDetail.class);
    	Mockito.when(detail1.getPayload()).thenReturn(confirm);

    	Booking booking = new Booking(CollectionSupport.list(detail0, detail1));
    	
    	List<String> contractNumbers = booking.calcReferenceValues(x -> BRReferenceType.ContractNumber.toString().equals(x.calcReferenceType()) || 
    			BCReferenceType.ContractNumber.toString().equals(x.calcReferenceType()));
    	
    	Assert.assertNotNull(contractNumbers);
    	Assert.assertEquals(contractNumbers.size(), 2);
    	Assert.assertTrue(contractNumbers.contains(contractNumber0.getReferenceValue()));
    	Assert.assertTrue(contractNumbers.contains(contractNumber1.getReferenceValue()));
    	
    	String lastContractNumber = booking.calcLastReferenceValue(x -> BRReferenceType.ContractNumber.toString().equals(x.calcReferenceType()) || 
    			BCReferenceType.ContractNumber.toString().equals(x.calcReferenceType()));
    	
    	Assert.assertNotNull(lastContractNumber);
    	Assert.assertEquals(lastContractNumber, contractNumber1.getReferenceValue());
    	
    }
    
    private Location newLocation(LocationType locationType, LocationDate locationDate, String locationIdentifier) {
    	Location placeOfReceipt0 = new Location();
    	placeOfReceipt0.setLocationType(locationType);
    	placeOfReceipt0.setLocationDates(Collections.singletonList(locationDate));
    	placeOfReceipt0.setIdentifierValue(locationIdentifier);
    	return placeOfReceipt0;
    }

    private BookingDetail newBookingDetailWithLocation(BookingState state, Location placeOfReceipt, Location placeOfDelivery, TransportLeg leg0) {
    	return newBookingDetailWithLocation(state, placeOfReceipt, placeOfDelivery, leg0, null);
    }
    
    private BookingDetail newBookingDetailWithLocation(BookingState state, Location placeOfReceipt, Location placeOfDelivery, TransportLeg leg0, TransportLeg leg1) {

    	BookingDetail detail0 = Mockito.mock(BookingDetail.class);
    	Mockito.when(detail0.getState()).thenReturn(state);

    	switch (state) {
    	case REQUEST:
    		BookingRequestContract req = Mockito.mock(BookingRequestContract.class);
        	Mockito.when(req.getTransactionLocations()).thenReturn(CollectionSupport.list(placeOfReceipt, placeOfDelivery));
        	Mockito.when(req.calcTrasnportLegs()).thenReturn(CollectionSupport.list(leg0, leg1));
        	Mockito.when(detail0.getPayload()).thenReturn(req);
        	break;
    	case CONFIRM:
        	ConfirmPendingMessage conf = Mockito.mock(ConfirmPendingMessage.class);
        	Mockito.when(conf.getTransactionLocations()).thenReturn(CollectionSupport.list(placeOfReceipt, placeOfDelivery));
        	Mockito.when(conf.calcTrasnportLegs()).thenReturn(CollectionSupport.list(leg0, leg1));
        	Mockito.when(detail0.getPayload()).thenReturn(conf);
        	break;
    	case CANCEL:
    		CancelMessage cancel = Mockito.mock(CancelMessage.class);
        	Mockito.when(detail0.getPayload()).thenReturn(cancel);
        	break;
        default:
        	throw new IllegalArgumentException(String.format("Can't create contract for state %s", state));
    	}
    
    	return detail0;

    }
    
    private TransportLeg newTransportLeg(BookingState state, TransportStageType stage, Location startLocation, Location endLocation) {
    	switch (state) {
    	case REQUEST:
        	Leg reqLeg = new Leg();
        	reqLeg.setStage(stage);
        	reqLeg.setVesselName(TestSupport.genRandomString("BR_VESSEL_"));
        	reqLeg.setConveyanceNumber(TestSupport.genRandomString("BR_CONVEYANCE_"));
        	reqLeg.setStartLocation(new TransportLocation(startLocation));
        	reqLeg.setEndLocation(new TransportLocation(endLocation));
    		return reqLeg;
    	case AMEND:
        	Leg amendLeg = new Leg();
        	amendLeg.setStage(stage);
        	amendLeg.setVesselName(TestSupport.genRandomString("BA_VESSEL_"));
        	amendLeg.setConveyanceNumber(TestSupport.genRandomString("BA_CONVEYANCE_"));
        	amendLeg.setStartLocation(new TransportLocation(startLocation));
        	amendLeg.setEndLocation(new TransportLocation(endLocation));
    		return amendLeg;
    	case CONFIRM:
    	case PENDING:
        	Leg confLeg = new Leg();
        	confLeg.setStage(stage);
        	confLeg.setVesselName(TestSupport.genRandomString("BC_VESSEL_"));
        	confLeg.setConveyanceNumber(TestSupport.genRandomString("BC_CONVEYANCE_"));
        	confLeg.setStartLocation(new TransportLocation(startLocation));
        	confLeg.setEndLocation(new TransportLocation(endLocation));
        	return confLeg;
    	default:
    		throw new IllegalArgumentException();
    	}
    }
    
    @Test
    public void testCalcPlaceOfReceiptRequest() {

    	Location placeOfReceipt0 = newLocation(LocationType.PlaceOfReceipt, new LocationDate(LocationDateType.EstimatedDepartureDate, "20180401", DateFormat.CCYYMMDD), "USSAV");
    	Location placeOfDelivery0 = newLocation(LocationType.PlaceOfDelivery, new LocationDate(LocationDateType.EstimatedArrivalDate, "20180402", DateFormat.CCYYMMDD), "USSAV");
    	BookingDetail detail0 = newBookingDetailWithLocation(BookingState.REQUEST, placeOfReceipt0, placeOfDelivery0, null);

    	Booking booking = new Booking(CollectionSupport.list(detail0));
    	
    	Location placeOfReceipt = booking.calcPlaceOfReceipt();
    	
    	Assert.assertNotNull(placeOfReceipt);
    	Assert.assertEquals(placeOfReceipt, placeOfReceipt0);
    	
    	LocationDate estimatedDepartureDate = booking.calcPlaceOfReceiptEstimatedDepartureDate();
    	
    	Assert.assertNotNull(estimatedDepartureDate);
    	Assert.assertEquals(estimatedDepartureDate, placeOfReceipt0.getLocationDate());

    }
    
    @Test
    public void testCalcPlaceOfReceiptPending() {

    	Location placeOfReceipt0 = newLocation(LocationType.PlaceOfReceipt, new LocationDate(LocationDateType.EstimatedDepartureDate, "20180401", DateFormat.CCYYMMDD), "USSAV");
    	Location placeOfDelivery0 = newLocation(LocationType.PlaceOfDelivery, new LocationDate(LocationDateType.EstimatedArrivalDate, "20180402", DateFormat.CCYYMMDD), "USSAV");
    	BookingDetail detail0 = newBookingDetailWithLocation(BookingState.REQUEST, placeOfReceipt0, placeOfDelivery0, null);

    	ConfirmPendingMessage pending = Mockito.mock(ConfirmPendingMessage.class);
    	BookingDetail detail1 = Mockito.mock(BookingDetail.class);
    	Mockito.when(detail1.getState()).thenReturn(BookingState.PENDING);
    	Mockito.when(detail1.getPayload()).thenReturn(pending);
    	
    	Booking booking = new Booking(CollectionSupport.list(detail0, detail1));
    	
    	Location placeOfReceipt = booking.calcPlaceOfReceipt();
    	
    	Assert.assertNotNull(placeOfReceipt);
    	Assert.assertEquals(placeOfReceipt, placeOfReceipt0);
    	
    	LocationDate estimatedDepartureDate = booking.calcPlaceOfReceiptEstimatedDepartureDate();
    	
    	Assert.assertNotNull(estimatedDepartureDate);
    	Assert.assertEquals(estimatedDepartureDate, placeOfReceipt0.getLocationDate());

    }

    
    @Test
    public void testCalcPlaceOfDeliveryRequest() {

    	Location placeOfReceipt0 = newLocation(LocationType.PlaceOfReceipt, new LocationDate(LocationDateType.EstimatedDepartureDate, "20180401", DateFormat.CCYYMMDD), "USSAV");
    	Location placeOfDelivery0 = newLocation(LocationType.PlaceOfDelivery, new LocationDate(LocationDateType.EstimatedArrivalDate, "20180402", DateFormat.CCYYMMDD), "USSAV");
    	BookingDetail detail0 = newBookingDetailWithLocation(BookingState.REQUEST, placeOfReceipt0, placeOfDelivery0, null);

    	Booking booking = new Booking(CollectionSupport.list(detail0));
    	
    	Location placeOfDelivery = booking.calcPlaceOfDelivery();
    	
    	Assert.assertNotNull(placeOfDelivery);
    	Assert.assertEquals(placeOfDelivery, placeOfDelivery0);
    	
    	LocationDate estimatedArrivalDate = booking.calcPlaceOfDeliveryEstimatedArrivalDate();
    	
    	Assert.assertNotNull(estimatedArrivalDate);
    	Assert.assertEquals(estimatedArrivalDate, placeOfDelivery0.getLocationDate());

    }

    @Test
    public void testCalcPlaceOfDeliveryPending() {

    	Location placeOfReceipt0a = newLocation(LocationType.PlaceOfReceipt, new LocationDate(LocationDateType.EstimatedDepartureDate, "20180401", DateFormat.CCYYMMDD), "CNDAL");
    	Location placeOfDelivery0b = newLocation(LocationType.PlaceOfDelivery, new LocationDate(LocationDateType.EstimatedArrivalDate, "20180402", DateFormat.CCYYMMDD), "USSAV");
    	Location placeOfReceipt1a = newLocation(LocationType.PlaceOfReceipt, new LocationDate(LocationDateType.EstimatedDepartureDate, "20180403", DateFormat.CCYYMMDD), "USSAV");
    	Location placeOfDelivery1b = newLocation(LocationType.PlaceOfDelivery, new LocationDate(LocationDateType.EstimatedArrivalDate, "20180404", DateFormat.CCYYMMDD), "USERI");

    	TransportLeg transportLeg0 = newTransportLeg(BookingState.PENDING, TransportStageType.MainCarriage, placeOfReceipt0a, placeOfDelivery0b);
    	TransportLeg transportLeg1 = newTransportLeg(BookingState.PENDING, TransportStageType.MainCarriage, placeOfReceipt1a, placeOfDelivery1b);
    	
    	BookingDetail detail0 = newBookingDetailWithLocation(BookingState.REQUEST, placeOfReceipt0a, placeOfDelivery1b, transportLeg0, transportLeg1);

    	ConfirmPendingMessage pending = Mockito.mock(ConfirmPendingMessage.class);
    	BookingDetail detail1 = Mockito.mock(BookingDetail.class);
    	Mockito.when(detail1.getState()).thenReturn(BookingState.PENDING);
    	Mockito.when(detail1.getPayload()).thenReturn(pending);
    	
    	Booking booking = new Booking(CollectionSupport.list(detail0, detail1));
    	
    	Location placeOfDelivery = booking.calcPlaceOfDelivery();
    	
    	Assert.assertNotNull(placeOfDelivery);
    	Assert.assertEquals(placeOfDelivery, placeOfDelivery1b);
    	
    	LocationDate estimatedArrivalDate = booking.calcPlaceOfDeliveryEstimatedArrivalDate();
    	
    	Assert.assertNotNull(estimatedArrivalDate);
    	Assert.assertEquals(estimatedArrivalDate, placeOfDelivery1b.getLocationDate());

    }

    
    @Test
    public void testCalcPlaceOfReceiptConfirmEstimatedDepartureDate() {

    	Location placeOfReceipt0 = newLocation(LocationType.PlaceOfReceipt, new LocationDate(LocationDateType.EstimatedDepartureDate, "20180401", DateFormat.CCYYMMDD), "USSAV");
    	Location placeOfDelivery0 = newLocation(LocationType.PlaceOfDelivery, new LocationDate(LocationDateType.EstimatedArrivalDate, "20180402", DateFormat.CCYYMMDD), "USSAV");
    	BookingDetail detail0 = newBookingDetailWithLocation(BookingState.REQUEST, placeOfReceipt0, placeOfDelivery0, null);

    	Location placeOfReceipt1 = newLocation(LocationType.PlaceOfReceipt, new LocationDate(LocationDateType.EstimatedDepartureDate, "20180413", DateFormat.CCYYMMDD), "USSAV2");
    	Location placeOfDelivery1 = newLocation(LocationType.PlaceOfDelivery, new LocationDate(LocationDateType.EstimatedArrivalDate, "20180415", DateFormat.CCYYMMDD), "USSAV");
    	TransportLeg leg1 = newTransportLeg(BookingState.CONFIRM, TransportStageType.MainCarriage, placeOfReceipt1, placeOfDelivery1);
    	BookingDetail detail1 = newBookingDetailWithLocation(BookingState.CONFIRM, null, null, leg1);

    	Booking booking = new Booking(CollectionSupport.list(detail0, detail1));
    	
    	Location placeOfReceipt = booking.calcPlaceOfReceipt();
    	
    	Assert.assertNotNull(placeOfReceipt);
    	Assert.assertEquals(placeOfReceipt, leg1.getStartLocation());
    	
    	LocationDate estimatedDepartureDate = booking.calcPlaceOfReceiptEstimatedDepartureDate();
    	
    	Assert.assertNotNull(estimatedDepartureDate);
    	Assert.assertEquals(estimatedDepartureDate, placeOfReceipt1.getLocationDate());


    }

    @Test
    public void testCalcPlaceOfReceiptConfirmEarliestDepartureDate() {

    	Location placeOfReceipt0 = newLocation(LocationType.PlaceOfReceipt, new LocationDate(LocationDateType.EarliestDepartureDate, "20180401", DateFormat.CCYYMMDD), "USSAV");
    	Location placeOfDelivery0 = newLocation(LocationType.PlaceOfDelivery, new LocationDate(LocationDateType.EstimatedArrivalDate, "20180402", DateFormat.CCYYMMDD), "USSAV");
    	BookingDetail detail0 = newBookingDetailWithLocation(BookingState.REQUEST, placeOfReceipt0, placeOfDelivery0, null);

    	Location placeOfReceipt1 = newLocation(LocationType.PlaceOfReceipt, new LocationDate(LocationDateType.EarliestDepartureDate, "20180413", DateFormat.CCYYMMDD), "USSAV2");
    	Location placeOfDelivery1 = newLocation(LocationType.PlaceOfDelivery, new LocationDate(LocationDateType.EstimatedArrivalDate, "20180415", DateFormat.CCYYMMDD), "USSAV");
    	TransportLeg leg1 = newTransportLeg(BookingState.CONFIRM, TransportStageType.MainCarriage, placeOfReceipt1, placeOfDelivery1);
    	BookingDetail detail1 = newBookingDetailWithLocation(BookingState.CONFIRM, null, null, leg1);

    	Booking booking = new Booking(CollectionSupport.list(detail0, detail1));
    	
    	Location placeOfReceipt = booking.calcPlaceOfReceipt();
    	
    	Assert.assertNotNull(placeOfReceipt);
    	Assert.assertEquals(placeOfReceipt, leg1.getStartLocation());
    	
    	LocationDate earliestDepartureDate = booking.calcPlaceOfReceiptEarliestDepartureDate();
    	
    	Assert.assertNotNull(earliestDepartureDate);
    	Assert.assertEquals(earliestDepartureDate, placeOfReceipt1.getLocationDate());


    }

    @Test
    public void testCalcPlaceOfDeliveryConfirmEstimatedArrivalDate() {
    	
    	Location placeOfReceipt0 = newLocation(LocationType.PlaceOfReceipt, new LocationDate(LocationDateType.EstimatedDepartureDate, "20180401", DateFormat.CCYYMMDD), "USSAV");
    	Location placeOfDelivery0 = newLocation(LocationType.PlaceOfDelivery, new LocationDate(LocationDateType.EstimatedArrivalDate, "20180402", DateFormat.CCYYMMDD), "USSAV");
    	BookingDetail detail0 = newBookingDetailWithLocation(BookingState.REQUEST, placeOfReceipt0, placeOfDelivery0, null);

    	Location placeOfReceipt1 = newLocation(LocationType.PlaceOfReceipt, new LocationDate(LocationDateType.EstimatedDepartureDate, "20180413", DateFormat.CCYYMMDD), "USSAV2");
    	Location placeOfDelivery1 = newLocation(LocationType.PlaceOfDelivery, new LocationDate(LocationDateType.EstimatedArrivalDate, "20180415", DateFormat.CCYYMMDD), "USSAV");
    	TransportLeg leg1 = newTransportLeg(BookingState.CONFIRM, TransportStageType.MainCarriage, placeOfReceipt1, placeOfDelivery1);
    	BookingDetail detail1 = newBookingDetailWithLocation(BookingState.CONFIRM, null, null, leg1);

    	Booking booking = new Booking(CollectionSupport.list(detail0, detail1));
    	
    	Location placeOfDelivery = booking.calcPlaceOfDelivery();
    	
    	Assert.assertNotNull(placeOfDelivery);
    	Assert.assertEquals(placeOfDelivery, leg1.getEndLocation());
    	
    	LocationDate estimatedArrivalDate = booking.calcPlaceOfDeliveryEstimatedArrivalDate();
    	
    	Assert.assertNotNull(estimatedArrivalDate);
    	Assert.assertEquals(estimatedArrivalDate, placeOfDelivery1.getLocationDate());

    }

    @Test
    public void testCalcPlaceOfDeliveryConfirmEarliestLatestDeliveryDate() {
    	
    	Location placeOfReceipt0 = newLocation(LocationType.PlaceOfReceipt, new LocationDate(LocationDateType.EarliestDepartureDate, "20180401", DateFormat.CCYYMMDD), "USSAV");
    	Location placeOfDelivery0 = newLocation(LocationType.PlaceOfDelivery, new LocationDate(LocationDateType.LatestDeliveryDate, "20180402", DateFormat.CCYYMMDD), "USSAV");
    	BookingDetail detail0 = newBookingDetailWithLocation(BookingState.REQUEST, placeOfReceipt0, placeOfDelivery0, null);

    	Location placeOfReceipt1 = newLocation(LocationType.PlaceOfReceipt, new LocationDate(LocationDateType.EarliestDepartureDate, "20180413", DateFormat.CCYYMMDD), "USSAV2");
    	Location placeOfDelivery1 = newLocation(LocationType.PlaceOfDelivery, new LocationDate(LocationDateType.LatestDeliveryDate, "20180415", DateFormat.CCYYMMDD), "USSAV");
    	TransportLeg leg1 = newTransportLeg(BookingState.CONFIRM, TransportStageType.MainCarriage, placeOfReceipt1, placeOfDelivery1);
    	BookingDetail detail1 = newBookingDetailWithLocation(BookingState.CONFIRM, null, null, leg1);

    	Booking booking = new Booking(CollectionSupport.list(detail0, detail1));
    	
    	Location placeOfDelivery = booking.calcPlaceOfDelivery();
    	
    	Assert.assertNotNull(placeOfDelivery);
    	Assert.assertEquals(placeOfDelivery, leg1.getEndLocation());
    	
    	LocationDate latestDeliveryDate = booking.calcPlaceOfDeliveryLatestDeliveryDate();
    	
    	Assert.assertNotNull(latestDeliveryDate);
    	Assert.assertEquals(latestDeliveryDate, placeOfDelivery1.getLocationDate());

    }

    @Test
    public void testCalcPlaceOfReceiptCancel() {
    	
    	Location placeOfReceipt0 = newLocation(LocationType.PlaceOfReceipt, new LocationDate(LocationDateType.EstimatedDepartureDate, "20180401", DateFormat.CCYYMMDD), "USSAV");
    	Location placeOfDelivery0 = newLocation(LocationType.PlaceOfDelivery, new LocationDate(LocationDateType.EstimatedArrivalDate, "20180402", DateFormat.CCYYMMDD), "USSAV");
    	BookingDetail detail0 = newBookingDetailWithLocation(BookingState.REQUEST, placeOfReceipt0, placeOfDelivery0, null);

    	Location placeOfReceipt1 = newLocation(LocationType.PlaceOfReceipt, new LocationDate(LocationDateType.EstimatedDepartureDate, "20180413", DateFormat.CCYYMMDD), "USSAV2");
    	Location placeOfDelivery1 = newLocation(LocationType.PlaceOfDelivery, new LocationDate(LocationDateType.EstimatedArrivalDate, "20180415", DateFormat.CCYYMMDD), "USSAV");
    	TransportLeg leg1 = newTransportLeg(BookingState.CONFIRM, TransportStageType.MainCarriage, placeOfReceipt1, placeOfDelivery1);
    	BookingDetail detail1 = newBookingDetailWithLocation(BookingState.CONFIRM, null, null, leg1);
    	
    	BookingDetail detail2 = newBookingDetailWithLocation(BookingState.CANCEL, null, null, null);
    	
    	Booking booking = new Booking(CollectionSupport.list(detail0, detail1, detail2));
    	
    	Location placeOfReceipt = booking.calcPlaceOfReceipt();

    	Assert.assertNotNull(placeOfReceipt);
    	Assert.assertEquals(placeOfReceipt, placeOfReceipt0);

    }
    
    @Test
    public void testCalcPortOfLoadEarliestDepartureDate() {
    	
    	TransportLocation reqStartLocation = Mockito.mock(TransportLocation.class);
    	Mockito.when(reqStartLocation.getLocationDate()).thenReturn(new LocationDate(LocationDateType.EarliestDepartureDate, "20180413", DateFormat.CCYYMMDD));
    	Mockito.when(reqStartLocation.getIdentifierValue()).thenReturn("USERI");

        Leg reqLeg = new Leg();
    	reqLeg.setStage(TransportStageType.MainCarriage);
    	reqLeg.setVesselName(TestSupport.genRandomString("BR_VESSEL_"));
    	reqLeg.setStartLocation(reqStartLocation);
    	
    	TransportLocation confStartLocation = Mockito.mock(TransportLocation.class);
    	Mockito.when(confStartLocation.getLocationDate()).thenReturn(new LocationDate(LocationDateType.EarliestDepartureDate, "20180419", DateFormat.CCYYMMDD));
    	Mockito.when(confStartLocation.getIdentifierValue()).thenReturn("USSAV");

        Leg confLeg = new Leg();
    	confLeg.setStage(TransportStageType.MainCarriage);
    	confLeg.setVesselName(TestSupport.genRandomString("BC_VESSEL_"));
    	confLeg.setStartLocation(confStartLocation);
    	
    	TransportLocation amendStartLocation = Mockito.mock(TransportLocation.class);
    	Mockito.when(amendStartLocation.getLocationDate()).thenReturn(new LocationDate(LocationDateType.EarliestDepartureDate, "20180419", DateFormat.CCYYMMDD));
    	Mockito.when(amendStartLocation.getIdentifierValue()).thenReturn("USNYC");

        Leg amendLeg = new Leg();
    	amendLeg.setStage(TransportStageType.MainCarriage);
    	amendLeg.setVesselName(TestSupport.genRandomString("BC_VESSEL_"));
    	amendLeg.setStartLocation(amendStartLocation);
    	
    	Booking booking0 = newBookingWithLegs(reqLeg, CollectionSupport.list(confLeg), null);
    	
    	Location portOfLoad0 = booking0.calcPortOfLoad();
    	
    	Assert.assertNotNull(portOfLoad0);
    	Assert.assertEquals(portOfLoad0, confStartLocation);
    	
    	LocationDate portOfLoadEarliestDepartureDate0 = booking0.calcPortOfLoadEarliestDepartureDate();
    	
    	Assert.assertNotNull(portOfLoadEarliestDepartureDate0);
    	Assert.assertEquals(portOfLoadEarliestDepartureDate0, confStartLocation.getLocationDate());
    	
    	Booking booking1 = newBookingWithLegs(reqLeg, CollectionSupport.list(confLeg), amendLeg);
    	
    	Location portOfLoad1 = booking1.calcPortOfLoad();
    	
    	Assert.assertNotNull(portOfLoad1);
    	Assert.assertEquals(portOfLoad1, amendStartLocation);

    	LocationDate portOfLoadEarliestDepartureDate1 = booking1.calcPortOfLoadEarliestDepartureDate();
    	
    	Assert.assertNotNull(portOfLoadEarliestDepartureDate1);
    	Assert.assertEquals(portOfLoadEarliestDepartureDate1, amendStartLocation.getLocationDate());

    }

    @Test
    public void testCalcPortOfLoadEstimatedDepartureDate() {
    	
    	TransportLocation reqStartLocation = Mockito.mock(TransportLocation.class);
    	Mockito.when(reqStartLocation.getLocationDate()).thenReturn(new LocationDate(LocationDateType.EstimatedDepartureDate, "20180413", DateFormat.CCYYMMDD));
    	Mockito.when(reqStartLocation.getIdentifierValue()).thenReturn("USERI");

        Leg reqLeg = new Leg();
    	reqLeg.setStage(TransportStageType.MainCarriage);
    	reqLeg.setVesselName(TestSupport.genRandomString("BR_VESSEL_"));
    	reqLeg.setStartLocation(reqStartLocation);
    	
    	TransportLocation confStartLocation = Mockito.mock(TransportLocation.class);
    	Mockito.when(confStartLocation.getLocationDate()).thenReturn(new LocationDate(LocationDateType.EstimatedDepartureDate, "20180419", DateFormat.CCYYMMDD));
    	Mockito.when(confStartLocation.getIdentifierValue()).thenReturn("USSAV");

        Leg confLeg = new Leg();
    	confLeg.setStage(TransportStageType.MainCarriage);
    	confLeg.setVesselName(TestSupport.genRandomString("BC_VESSEL_"));
    	confLeg.setStartLocation(confStartLocation);
    	
    	TransportLocation amendStartLocation = Mockito.mock(TransportLocation.class);
    	Mockito.when(amendStartLocation.getLocationDate()).thenReturn(new LocationDate(LocationDateType.EstimatedDepartureDate, "20180419", DateFormat.CCYYMMDD));
    	Mockito.when(amendStartLocation.getIdentifierValue()).thenReturn("USNYC");

        Leg amendLeg = new Leg();
    	amendLeg.setStage(TransportStageType.MainCarriage);
    	amendLeg.setVesselName(TestSupport.genRandomString("BC_VESSEL_"));
    	amendLeg.setStartLocation(amendStartLocation);
    	
    	Booking booking0 = newBookingWithLegs(reqLeg, CollectionSupport.list(confLeg), null);
    	
    	Location portOfLoad0 = booking0.calcPortOfLoad();
    	
    	Assert.assertNotNull(portOfLoad0);
    	Assert.assertEquals(portOfLoad0, confStartLocation);
    	
    	LocationDate portOfLoadEstimatedDepartureDate0 = booking0.calcPortOfLoadEstimatedDepartureDate();
    	
    	Assert.assertNotNull(portOfLoadEstimatedDepartureDate0);
    	Assert.assertEquals(portOfLoadEstimatedDepartureDate0, confStartLocation.getLocationDate());
    	
    	Booking booking1 = newBookingWithLegs(reqLeg, CollectionSupport.list(confLeg), amendLeg);
    	
    	Location portOfLoad1 = booking1.calcPortOfLoad();
    	
    	Assert.assertNotNull(portOfLoad1);
    	Assert.assertEquals(portOfLoad1, amendStartLocation);

    	LocationDate portOfLoadEstimatedDepartureDate1 = booking1.calcPortOfLoadEstimatedDepartureDate();
    	
    	Assert.assertNotNull(portOfLoadEstimatedDepartureDate1);
    	Assert.assertEquals(portOfLoadEstimatedDepartureDate1, amendStartLocation.getLocationDate());
    }
    
    @Test
    public void testCalcPortOfDischargeEstimatedArrivalDate() {
    	
    	TransportLocation reqEndLocation = Mockito.mock(TransportLocation.class);
    	Mockito.when(reqEndLocation.getLocationDate()).thenReturn(new LocationDate(LocationDateType.EstimatedArrivalDate, "20180413", DateFormat.CCYYMMDD));
    	Mockito.when(reqEndLocation.getIdentifierValue()).thenReturn("USERI");

        Leg reqLeg = new Leg();
    	reqLeg.setStage(TransportStageType.MainCarriage);
    	reqLeg.setVesselName(TestSupport.genRandomString("BR_VESSEL_"));
    	reqLeg.setEndLocation(reqEndLocation);
    	
    	TransportLocation confEndLocation0 = Mockito.mock(TransportLocation.class);
    	Mockito.when(confEndLocation0.getLocationDate()).thenReturn(new LocationDate(LocationDateType.EstimatedArrivalDate, "20180419", DateFormat.CCYYMMDD));
    	Mockito.when(confEndLocation0.getIdentifierValue()).thenReturn("USSAV");

    	TransportLocation confEndLocation1 = Mockito.mock(TransportLocation.class);
    	Mockito.when(confEndLocation1.getLocationDate()).thenReturn(new LocationDate(LocationDateType.EstimatedArrivalDate, "20180422", DateFormat.CCYYMMDD));
    	Mockito.when(confEndLocation1.getIdentifierValue()).thenReturn("USERI");

        Leg confLeg0 = new Leg();
    	confLeg0.setStage(TransportStageType.MainCarriage);
    	confLeg0.setVesselName(TestSupport.genRandomString("BC_VESSEL_"));
    	confLeg0.setEndLocation(confEndLocation0);

        Leg confLeg1 = new Leg();
    	confLeg1.setStage(TransportStageType.MainCarriage);
    	confLeg1.setVesselName(TestSupport.genRandomString("BC_VESSEL_"));
    	confLeg1.setEndLocation(confEndLocation1);

    	TransportLocation amendEndLocation = Mockito.mock(TransportLocation.class);
    	Mockito.when(amendEndLocation.getLocationDate()).thenReturn(new LocationDate(LocationDateType.EstimatedArrivalDate, "20180419", DateFormat.CCYYMMDD));
    	Mockito.when(amendEndLocation.getIdentifierValue()).thenReturn("USNYC");

        Leg amendLeg = new Leg();
    	amendLeg.setStage(TransportStageType.MainCarriage);
    	amendLeg.setVesselName(TestSupport.genRandomString("BC_VESSEL_"));
    	amendLeg.setEndLocation(amendEndLocation);
    	
    	Booking booking0 = newBookingWithLegs(reqLeg, CollectionSupport.list(confLeg0, confLeg1), null);
    	
    	Location portOfDischarge0 = booking0.calcPortOfDischarge();
    	
    	Assert.assertNotNull(portOfDischarge0);
    	Assert.assertEquals(portOfDischarge0, confEndLocation1);
    	
    	LocationDate portOfDischargeEstimatedArrivalDate0 = booking0.calcPortOfDischargeEstimatedArrivalDate();
    	
    	Assert.assertNotNull(portOfDischargeEstimatedArrivalDate0);
    	Assert.assertEquals(portOfDischargeEstimatedArrivalDate0, confEndLocation1.getLocationDate());
    	
    	Booking booking1 = newBookingWithLegs(reqLeg, CollectionSupport.list(confLeg0, confLeg1), amendLeg);
    	
    	Location portOfDischarge1 = booking1.calcPortOfDischarge();
    	
    	Assert.assertNotNull(portOfDischarge1);
    	Assert.assertEquals(portOfDischarge1, amendEndLocation);
    	
    	LocationDate portOfDischargeEstimatedArrivalDate1 = booking1.calcPortOfDischargeEstimatedArrivalDate();
    	
    	Assert.assertNotNull(portOfDischargeEstimatedArrivalDate1);
    	Assert.assertEquals(portOfDischargeEstimatedArrivalDate1, amendEndLocation.getLocationDate());

    }
    
    @Test
    public void testCalcPortOfDischargeLatestDeliveryDate() {
    	
    	TransportLocation reqEndLocation = Mockito.mock(TransportLocation.class);
    	Mockito.when(reqEndLocation.getLocationDate()).thenReturn(new LocationDate(LocationDateType.LatestDeliveryDate, "20180413", DateFormat.CCYYMMDD));
    	Mockito.when(reqEndLocation.getIdentifierValue()).thenReturn("USERI");

        Leg reqLeg = new Leg();
    	reqLeg.setStage(TransportStageType.MainCarriage);
    	reqLeg.setVesselName(TestSupport.genRandomString("BR_VESSEL_"));
    	reqLeg.setEndLocation(reqEndLocation);
    	
    	TransportLocation confEndLocation0 = Mockito.mock(TransportLocation.class);
    	Mockito.when(confEndLocation0.getLocationDate()).thenReturn(new LocationDate(LocationDateType.LatestDeliveryDate, "20180419", DateFormat.CCYYMMDD));
    	Mockito.when(confEndLocation0.getIdentifierValue()).thenReturn("USSAV");

    	TransportLocation confEndLocation1 = Mockito.mock(TransportLocation.class);
    	Mockito.when(confEndLocation1.getLocationDate()).thenReturn(new LocationDate(LocationDateType.LatestDeliveryDate, "20180426", DateFormat.CCYYMMDD));
    	Mockito.when(confEndLocation1.getIdentifierValue()).thenReturn("USERI");

        Leg confLeg0 = new Leg();
    	confLeg0.setStage(TransportStageType.MainCarriage);
    	confLeg0.setVesselName(TestSupport.genRandomString("BC_VESSEL_"));
    	confLeg0.setEndLocation(confEndLocation0);

        Leg confLeg1 = new Leg();
    	confLeg1.setStage(TransportStageType.MainCarriage);
    	confLeg1.setVesselName(TestSupport.genRandomString("BC_VESSEL_"));
    	confLeg1.setEndLocation(confEndLocation1);

    	TransportLocation amendEndLocation = Mockito.mock(TransportLocation.class);
    	Mockito.when(amendEndLocation.getLocationDate()).thenReturn(new LocationDate(LocationDateType.LatestDeliveryDate, "20180419", DateFormat.CCYYMMDD));
    	Mockito.when(amendEndLocation.getIdentifierValue()).thenReturn("USNYC");

        Leg amendLeg = new Leg();
    	amendLeg.setStage(TransportStageType.MainCarriage);
    	amendLeg.setVesselName(TestSupport.genRandomString("BC_VESSEL_"));
    	amendLeg.setEndLocation(amendEndLocation);
    	
    	Booking booking0 = newBookingWithLegs(reqLeg, CollectionSupport.list(confLeg0, confLeg1), null);
    	
    	Location portOfDischarge0 = booking0.calcPortOfDischarge();
    	
    	Assert.assertNotNull(portOfDischarge0);
    	Assert.assertEquals(portOfDischarge0, confEndLocation1);
    	
    	LocationDate portOfDischargeLatestDeliveryDate0 = booking0.calcPortOfDischargeLatestDeliveryDate();
    	
    	Assert.assertNotNull(portOfDischargeLatestDeliveryDate0);
    	Assert.assertEquals(portOfDischargeLatestDeliveryDate0, confEndLocation1.getLocationDate());
    	
    	Booking booking1 = newBookingWithLegs(reqLeg, CollectionSupport.list(confLeg0, confLeg1), amendLeg);
    	
    	Location portOfDischarge1 = booking1.calcPortOfDischarge();
    	
    	Assert.assertNotNull(portOfDischarge1);
    	Assert.assertEquals(portOfDischarge1, amendEndLocation);
    	
    	LocationDate portOfDischargeLatestDeliveryDate1 = booking1.calcPortOfDischargeLatestDeliveryDate();
    	
    	Assert.assertNotNull(portOfDischargeLatestDeliveryDate1);
    	Assert.assertEquals(portOfDischargeLatestDeliveryDate1, amendEndLocation.getLocationDate());

    }


    @Test(enabled = false)
    public void testCalcFirstLegCutoffDate() {
    	Booking booking = new Booking();
    	Assert.assertNotNull(booking.calcFirstLegCutoffDate());
    }
    
    @Test(enabled = false)
    public void testCalcMainCarriageCutoffDate() {
    	Booking booking = new Booking();
    	Assert.assertNotNull(booking.calcMainCarriageCutoffDate());
    }
    
    @Test
    public void testCalcVgmCutoffDate() {

    	BookingRequestContract request = Mockito.mock(BookingRequestContract.class);
    	
    	BookingDetail detail0 = Mockito.mock(BookingDetail.class);
    	Mockito.when(detail0.getState()).thenReturn(BookingState.REQUEST);
    	Mockito.when(detail0.getPayload()).thenReturn(request);
    	
    	Date vgmDueDate = new Date(LocalDateTime.now());
    	
    	ConfirmPendingMessage confirm = Mockito.mock(ConfirmPendingMessage.class);
    	Mockito.when(confirm.calcVgmDueDate()).thenReturn(vgmDueDate);
    	
    	BookingDetail detail1 = Mockito.mock(BookingDetail.class);
    	Mockito.when(detail1.getState()).thenReturn(BookingState.CONFIRM);
    	Mockito.when(detail1.getPayload()).thenReturn(confirm);

    	Booking booking = new Booking(CollectionSupport.list(detail0, detail1));
    	
    	Assert.assertNotNull(booking.calcVgmCutoffDate());
    	Assert.assertEquals(booking.calcVgmCutoffDate(), vgmDueDate);
    }

    @Test
    public void testCalcDocumentationCutoffDate() {

    	BookingRequestContract request = Mockito.mock(BookingRequestContract.class);
    	
    	BookingDetail detail0 = Mockito.mock(BookingDetail.class);
    	Mockito.when(detail0.getState()).thenReturn(BookingState.REQUEST);
    	Mockito.when(detail0.getPayload()).thenReturn(request);
    	
    	Date siDueDate = new Date(LocalDateTime.now());
    	
    	ConfirmPendingMessage confirm = Mockito.mock(ConfirmPendingMessage.class);
    	Mockito.when(confirm.calcSiDueDate()).thenReturn(siDueDate);
    	
    	BookingDetail detail1 = Mockito.mock(BookingDetail.class);
    	Mockito.when(detail1.getState()).thenReturn(BookingState.CONFIRM);
    	Mockito.when(detail1.getPayload()).thenReturn(confirm);

    	Booking booking = new Booking(CollectionSupport.list(detail0, detail1));
    	
    	Assert.assertNotNull(booking.calcDocumentationCutoffDate());
    	Assert.assertEquals(booking.calcDocumentationCutoffDate(), siDueDate);
    }
    
    @Test
    public void testCalcNumContainersAndContainerTypes() {
    	BookingRequestContract request = Mockito.mock(BookingRequestContract.class);

    	Equipment e0a = new Equipment();
    	e0a.setCount(4);
    	e0a.setEquipmentSizeCode(new EquipmentSizeCode(null, TestSupport.genRandomString("EQ_SIZE_CODE_"), TestSupport.genRandomString("EQ_SIZE_CODE_DESC_")));
    	Equipment e0b = new Equipment();
    	e0b.setCount(5);
    	e0b.setEquipmentSizeCode(new EquipmentSizeCode(null, TestSupport.genRandomString("EQ_SIZE_CODE_"), TestSupport.genRandomString("EQ_SIZE_CODE_DESC_")));
    	List<Equipment> equipment0 = CollectionSupport.list(e0a, e0b);
    	Mockito.when(request.calcEquipment()).thenReturn(equipment0);

    	BookingDetail detail0 = Mockito.mock(BookingDetail.class);
    	Mockito.when(detail0.getState()).thenReturn(BookingState.REQUEST);
    	Mockito.when(detail0.getPayload()).thenReturn(request);

    	Booking booking0 = new Booking(detail0);

    	// request has one set of equipment
    	
    	Assert.assertNotNull(booking0.calcNumContainers());
    	Assert.assertEquals(booking0.calcNumContainers(), new Integer(9));
    	Assert.assertNotNull(booking0.calcContainerTypes());
    	Assert.assertEquals(booking0.calcContainerTypes().size(), 2);
    	Assert.assertEquals(booking0.calcContainerTypes().get(0), e0a.getEquipmentSizeCode().getSizeCodeValue());
    	Assert.assertEquals(booking0.calcContainerTypes().get(1), e0b.getEquipmentSizeCode().getSizeCodeValue());

    	Equipment e1a = new Equipment();
    	e1a.setCount(2);
    	e1a.setEquipmentSizeCode(new EquipmentSizeCode(null, TestSupport.genRandomString("EQ_SIZE_CODE_"), TestSupport.genRandomString("EQ_SIZE_CODE_DESC_")));
    	Equipment e1b = new Equipment();
    	e1b.setCount(3);
    	e1b.setEquipmentSizeCode(new EquipmentSizeCode(null, TestSupport.genRandomString("EQ_SIZE_CODE_"), TestSupport.genRandomString("EQ_SIZE_CODE_DESC_")));
    	List<Equipment> equipment1 = CollectionSupport.list(e1a, e1b);
    	
    	ConfirmPendingMessage confirm = Mockito.mock(ConfirmPendingMessage.class);
    	Mockito.when(confirm.calcEquipment()).thenReturn(equipment1);
    	
    	BookingDetail detail1 = Mockito.mock(BookingDetail.class);
    	Mockito.when(detail1.getState()).thenReturn(BookingState.CONFIRM);
    	Mockito.when(detail1.getPayload()).thenReturn(confirm);

    	Booking booking1 = new Booking(CollectionSupport.list(detail0, detail1));
    	
    	// confirm has another another
    	
    	Assert.assertNotNull(booking1.calcNumContainers());
    	Assert.assertEquals(booking1.calcNumContainers(), new Integer(5));
    	Assert.assertNotNull(booking1.calcContainerTypes());
    	Assert.assertEquals(booking1.calcContainerTypes().size(), 2);
    	Assert.assertEquals(booking1.calcContainerTypes().get(0), e1a.getEquipmentSizeCode().getSizeCodeValue());
    	Assert.assertEquals(booking1.calcContainerTypes().get(1), e1b.getEquipmentSizeCode().getSizeCodeValue());
    	
    	CancelMessage cancel = Mockito.mock(CancelMessage.class);
    	
    	BookingDetail detail2 = Mockito.mock(BookingDetail.class);
    	Mockito.when(detail2.getState()).thenReturn(BookingState.CANCEL);
    	Mockito.when(detail2.getPayload()).thenReturn(cancel);
    	
    	Booking booking2 = new Booking(CollectionSupport.list(detail0, detail1, detail2));

    	// cancel reverts back to request
    	
    	Assert.assertNotNull(booking2.calcNumContainers());
    	Assert.assertEquals(booking2.calcNumContainers(), new Integer(9));
    	Assert.assertNotNull(booking2.calcContainerTypes());
    	Assert.assertEquals(booking2.calcContainerTypes().size(), 2);
    	Assert.assertEquals(booking2.calcContainerTypes().get(0), e0a.getEquipmentSizeCode().getSizeCodeValue());
    	Assert.assertEquals(booking2.calcContainerTypes().get(1), e0b.getEquipmentSizeCode().getSizeCodeValue());
    	
    	DeclineReplaceMessage decline = Mockito.mock(DeclineReplaceMessage.class);
    	
    	BookingDetail detail3 = Mockito.mock(BookingDetail.class);
    	Mockito.when(detail3.getState()).thenReturn(BookingState.DECLINE);
    	Mockito.when(detail3.getPayload()).thenReturn(decline);
    	
    	Booking booking3 = new Booking(CollectionSupport.list(detail0, detail1, detail3));

    	// and decline too

    	Assert.assertNotNull(booking3.calcNumContainers());
    	Assert.assertEquals(booking3.calcNumContainers(), new Integer(9));
    	Assert.assertNotNull(booking3.calcContainerTypes());
    	Assert.assertEquals(booking3.calcContainerTypes().size(), 2);
    	Assert.assertEquals(booking3.calcContainerTypes().get(0), e0a.getEquipmentSizeCode().getSizeCodeValue());
    	Assert.assertEquals(booking3.calcContainerTypes().get(1), e0b.getEquipmentSizeCode().getSizeCodeValue());

    }
    
    @Test
    public void testCalcFullContainerDropoffLocationAndCutoffDate() {
    	
    	LocalDateTime now = LocalDateTime.now();
    	
    	String fullContainerDropoffLocation = TestSupport.genRandomString("DROPOFF_LOCATION_");

    	BookingRequestContract request = Mockito.mock(BookingRequestContract.class);
    	
    	BookingDetail detail0 = Mockito.mock(BookingDetail.class);
    	Mockito.when(detail0.getState()).thenReturn(BookingState.REQUEST);
    	Mockito.when(detail0.getPayload()).thenReturn(request);

    	TransactionParty intermediateStopoffParty = TransactionParty.builder().partyRole(String.valueOf(PartyRole.IntermediateStopOff)).partyName1(TestSupport.genRandomString("LOCATION_")).build();
    	HaulageDate intermediateStopoffDate = new HaulageDate(now.plusDays(TestSupport.genRandomInt(5, 10)), HaulageDateType.StopOffPositioningDate);
    	HaulagePoint intermediateStopoffPoint = new HaulagePoint(intermediateStopoffParty, CollectionSupport.list(intermediateStopoffDate)); 

    	TransactionParty fullDropoffParty = TransactionParty.builder().partyRole(String.valueOf(PartyRole.FullDropOFF)).partyName1(fullContainerDropoffLocation).build();
    	HaulageDate fullDropoffDate = new HaulageDate(now.plusDays(TestSupport.genRandomInt(20, 30)), HaulageDateType.ClosingDate);
    	HaulagePoint fullDropoffPoint = new HaulagePoint(fullDropoffParty, CollectionSupport.list(fullDropoffDate));
    	
    	List<HaulagePoint> points = CollectionSupport.list(intermediateStopoffPoint, fullDropoffPoint);
    	
    	Equipment e0 = new Equipment();
    	e0.setHaulage(new EquipmentHaulage(null, points));
    	
    	ConfirmPendingMessage confirm = Mockito.mock(ConfirmPendingMessage.class);
    	Mockito.when(confirm.calcEquipment()).thenReturn(CollectionSupport.list(e0));

    	BookingDetail detail1 = Mockito.mock(BookingDetail.class);
    	Mockito.when(detail1.getState()).thenReturn(BookingState.CONFIRM);
    	Mockito.when(detail1.getPayload()).thenReturn(confirm);
    	
    	Equipment e1 = new Equipment();

    	BookingRequestContract amend = Mockito.mock(BookingRequestContract.class);
    	Mockito.when(amend.getBookingState()).thenReturn(BookingState.AMEND);
    	Mockito.when(amend.calcEquipment()).thenReturn(CollectionSupport.list(e1));

    	BookingDetail detail2 = Mockito.mock(BookingDetail.class);
    	Mockito.when(detail2.getState()).thenReturn(BookingState.AMEND);
    	Mockito.when(detail2.getPayload()).thenReturn(amend);

    	Booking booking = new Booking(CollectionSupport.list(detail0, detail1, detail2));
    	
    	Assert.assertNotNull(booking.calcFullContainerDropoffLocation());
    	Assert.assertEquals(booking.calcFullContainerDropoffLocation(), fullContainerDropoffLocation);
    	
    	Assert.assertNotNull(booking.calcFullContainerDropoffLocationCutoffDate());
    	Assert.assertEquals(booking.calcFullContainerDropoffLocationCutoffDate(), fullDropoffDate);

    }
    
    @Test
    public void testCalcContainerTypes() {
    	
    	BookingRequestContract request = Mockito.mock(BookingRequestContract.class);

    	BookingDetail detail0 = Mockito.mock(BookingDetail.class);
    	Mockito.when(detail0.getState()).thenReturn(BookingState.REQUEST);
    	Mockito.when(detail0.getPayload()).thenReturn(request);

    	Equipment e0 = new Equipment();
    	e0.setEquipmentSizeCode(new EquipmentSizeCode("", "22G0", "22G0 or Equivalent"));

    	Equipment e1 = new Equipment();
    	e1.setEquipmentSizeCode(new EquipmentSizeCode("", "45H1", "45H1 or Equivalent"));

    	ConfirmPendingMessage confirm = Mockito.mock(ConfirmPendingMessage.class);
    	Mockito.when(confirm.calcEquipment()).thenReturn(CollectionSupport.list(e0, e1));

    	BookingDetail detail1 = Mockito.mock(BookingDetail.class);
    	Mockito.when(detail1.getState()).thenReturn(BookingState.CONFIRM);
    	Mockito.when(detail1.getPayload()).thenReturn(confirm);
    	
    	Booking booking = new Booking(CollectionSupport.list(detail0, detail1));
    	
    	Assert.assertNotNull(booking.calcContainerTypes());
    	Assert.assertEquals(booking.calcContainerTypes().size(), 2);
    	Assert.assertTrue(booking.calcContainerTypes().contains("22G0"));
    	Assert.assertTrue(booking.calcContainerTypes().contains("45H1"));

    }
    
    @Test
    public void testCalcEnrichedLocations() {

    	BookingRequestContract request = Mockito.mock(BookingRequestContract.class);
    	
    	EnrichedAttributes requestEnrichedAttributes = Mockito.mock(EnrichedAttributes.class);
    	Mockito.when(requestEnrichedAttributes.getTransactionLocationInfoList()).thenReturn(
    			CollectionSupport.list(
    					TestSupport.genRandomEnrichedLocation(LocationType.PlaceOfReceipt, TestSupport.genRandomString("PLOR_")),
    					TestSupport.genRandomEnrichedLocation(LocationType.PlaceOfDelivery, TestSupport.genRandomString("PLOD_"))));

    	BookingDetail detail0 = Mockito.mock(BookingDetail.class);
    	Mockito.when(detail0.getState()).thenReturn(BookingState.REQUEST);
    	Mockito.when(detail0.getPayload()).thenReturn(request);
    	Mockito.when(detail0.getEnrichedAttributes()).thenReturn(requestEnrichedAttributes);

    	ConfirmPendingMessage confirm = Mockito.mock(ConfirmPendingMessage.class);

    	EnrichedAttributes confirmEnrichedAttributes = Mockito.mock(EnrichedAttributes.class);
    	Mockito.when(confirmEnrichedAttributes.getTransactionLocationInfoList()).thenReturn(
    			CollectionSupport.list(
    					TestSupport.genRandomEnrichedLocation(LocationType.PlaceOfLoad, TestSupport.genRandomString("POL_")),
    					TestSupport.genRandomEnrichedLocation(LocationType.PlaceOfDischarge, TestSupport.genRandomString("POD_"))));

    	BookingDetail detail1 = Mockito.mock(BookingDetail.class);
    	Mockito.when(detail1.getState()).thenReturn(BookingState.CONFIRM);
    	Mockito.when(detail1.getPayload()).thenReturn(confirm);
    	Mockito.when(detail1.getEnrichedAttributes()).thenReturn(confirmEnrichedAttributes);

    	BookingRequestContract amend = Mockito.mock(BookingRequestContract.class);
    	
    	BookingDetail detail2 = Mockito.mock(BookingDetail.class);
    	Mockito.when(detail2.getState()).thenReturn(BookingState.AMEND);
    	Mockito.when(detail2.getPayload()).thenReturn(amend);

    	Booking booking = new Booking(CollectionSupport.list(detail0, detail1, detail2));
    	
    	List<LocationAdditionalInfo> enrichedLocations = booking.calcEnrichedLocations();
    	
    	Assert.assertNotNull(enrichedLocations);
    	Assert.assertEquals(enrichedLocations.size(), 4);
    }
    
    @Test
    public void testCalcEnrichedParty() {

    	BookingRequestContract request = Mockito.mock(BookingRequestContract.class);
    	
    	List<TransactionParty> requestEnrichedParties = CollectionSupport.list(
				TransactionParty.builder()
				.partyRole(String.valueOf(PartyRole.Carrier))
				.partyName1(TestSupport.genRandomString("CARRIER_"))
				.partyScac(TestSupport.genRandomString("SCAC_"))
				.build());
    	EnrichedAttributes requestEnrichedAttributes = Mockito.mock(EnrichedAttributes.class);
    	Mockito.when(requestEnrichedAttributes.getTransactionPartyList()).thenReturn(requestEnrichedParties);

    	BookingDetail detail0 = Mockito.mock(BookingDetail.class);
    	Mockito.when(detail0.getState()).thenReturn(BookingState.REQUEST);
    	Mockito.when(detail0.getPayload()).thenReturn(request);
    	Mockito.when(detail0.getEnrichedAttributes()).thenReturn(requestEnrichedAttributes);

    	ConfirmPendingMessage confirm = Mockito.mock(ConfirmPendingMessage.class);

    	List<TransactionParty> confirmEnrichedParties = CollectionSupport.list(
				TransactionParty.builder()
				.partyRole(String.valueOf(PartyRole.Carrier))
				.partyName1(TestSupport.genRandomString("CARRIER_"))
				.partyScac(TestSupport.genRandomString("SCAC_"))
				.build());
    	EnrichedAttributes confirmEnrichedAttributes = Mockito.mock(EnrichedAttributes.class);
    	Mockito.when(requestEnrichedAttributes.getTransactionPartyList()).thenReturn(confirmEnrichedParties);

    	BookingDetail detail1 = Mockito.mock(BookingDetail.class);
    	Mockito.when(detail1.getState()).thenReturn(BookingState.CONFIRM);
    	Mockito.when(detail1.getPayload()).thenReturn(confirm);
    	Mockito.when(detail1.getEnrichedAttributes()).thenReturn(confirmEnrichedAttributes);

    	BookingRequestContract amend = Mockito.mock(BookingRequestContract.class);
    	
    	BookingDetail detail2 = Mockito.mock(BookingDetail.class);
    	Mockito.when(detail2.getState()).thenReturn(BookingState.AMEND);
    	Mockito.when(detail2.getPayload()).thenReturn(amend);

    	Booking booking = new Booking(CollectionSupport.list(detail0, detail1, detail2));
    	
    	TransactionParty carrier = booking.calcEnrichedParty(PartyRole.Carrier);
    	
    	Assert.assertNotNull(carrier);
    	Assert.assertEquals(carrier, confirmEnrichedParties.get(0));
    }
    
    @Test
    public void testCalcAllCompanyIdsWithAccess() {
    	
    	// request
    	List<TransactionParty> reqParties = CollectionSupport.list(
    			TransactionParty.builder().partyINTTRACompanyId("B").partyRole(PartyRole.Booker.name()).build(),
    			TransactionParty.builder().partyINTTRACompanyId("C1").partyRole(PartyRole.Carrier.name()).build());
    	BookingRequestContract req = new BookingRequestContract();
    	req.setBookingState(BookingState.REQUEST);
    	req.setParties(reqParties);
    	
    	// pending
    	List<TransactionParty> pendingParties = CollectionSupport.list(
    			TransactionParty.builder().partyINTTRACompanyId("B").partyRole(PartyRole.Booker.name()).build(),
    			TransactionParty.builder().partyINTTRACompanyId("C2").partyRole(PartyRole.Carrier.name()).build(),
    			TransactionParty.builder().partyINTTRACompanyId("S").partyRole(PartyRole.Shipper.name()).build());
    	ConfirmPendingMessage pending = new ConfirmPendingMessage();
    	pending.setBookingState(BookingState.PENDING);
    	pending.setParties(pendingParties);
    	
    	// confirm
    	List<TransactionParty> confParties = CollectionSupport.list(
    			TransactionParty.builder().partyINTTRACompanyId("C3").partyRole(PartyRole.Carrier.name()).build(),
    			TransactionParty.builder().partyINTTRACompanyId("S").partyRole(PartyRole.Booker.name()).build());
    	ConfirmPendingMessage conf = new ConfirmPendingMessage();
    	conf.setBookingState(BookingState.CONFIRM);
    	conf.setParties(confParties);

    	// confirm
    	List<TransactionParty> amendParties = CollectionSupport.list(
    			TransactionParty.builder().partyINTTRACompanyId("C3").partyRole(PartyRole.Carrier.name()).build());
    	BookingRequestContract amend = new BookingRequestContract();
    	amend.setBookingState(BookingState.AMEND);
    	amend.setParties(amendParties);
    	
    	// cancel
    	List<TransactionParty> cancelParties = CollectionSupport.list(
    			TransactionParty.builder().partyINTTRACompanyId("C3").partyRole(PartyRole.Carrier.name()).build());
    	CancelMessage cancel = new CancelMessage();
    	cancel.setParties(cancelParties);
    	
    	
    	// decline
    	List<TransactionParty> declineParties = CollectionSupport.list(
    			TransactionParty.builder().partyINTTRACompanyId("C3").partyRole(PartyRole.Carrier.name()).build());
    	DeclineReplaceMessage decline = new DeclineReplaceMessage();
    	decline.setBookingState(BookingState.DECLINE);
    	decline.setParties(declineParties);

    	List<Contract> contracts = CollectionSupport.list(req, pending, conf, amend, cancel, decline);
    	
    	List<BookingDetail> details = contracts.stream()
    			.map(x -> {
    			    BookingDetail detail = new BookingDetail();
    			    detail.setPayload(x);
    			    detail.setState(x.getBookingStateValue());
    			    detail.setEnrichedAttributes(EnrichedAttributes.builder()
                        .transactionPartyList(x.getTransactionParties())
                        .build());
    			    return detail;
    			})
    			.collect(Collectors.toList());
    	
    	Booking booking = new Booking(details);
    	
    	Set<String> companyIds = booking.calcAllCompanyIdsWithAccess();
    	
    	Assert.assertNotNull(companyIds);
    	// +1 for Inttra
    	Assert.assertEquals(companyIds.size(), 4);
    	Assert.assertTrue(companyIds.contains("B"));
    	Assert.assertTrue(companyIds.contains("S"));
    	Assert.assertTrue(companyIds.contains("C3"));

    }
    
    @Test
    public void testCalcFirstLegAndMainCarriageVesselNameAndConveyanceNumber() {

    	Location placeOfReceipt0 = newLocation(LocationType.PlaceOfReceipt, new LocationDate(LocationDateType.EstimatedDepartureDate, "20180401", DateFormat.CCYYMMDD), "USSAV");
    	Location placeOfDelivery0 = newLocation(LocationType.PlaceOfDelivery, new LocationDate(LocationDateType.EstimatedArrivalDate, "20180402", DateFormat.CCYYMMDD), "USSAV");
    	TransportLeg leg0a = newTransportLeg(BookingState.REQUEST, TransportStageType.PreCarriage, placeOfReceipt0, placeOfDelivery0);
    	TransportLeg leg0b = newTransportLeg(BookingState.REQUEST, TransportStageType.MainCarriage, placeOfReceipt0, placeOfDelivery0);
    	BookingDetail detail0 = newBookingDetailWithLocation(BookingState.REQUEST, null, null, leg0a, leg0b);
    	Booking booking0 = new Booking(detail0);
    	
    	// vessel/voyage comes from request
    	Assert.assertEquals(booking0.calcFirstLegConveyanceNumber(), leg0a.getConveyanceNumber());
    	Assert.assertEquals(booking0.calcMainCarriageConveyanceNumber(), leg0b.getConveyanceNumber());
    	Assert.assertEquals(booking0.calcFirstLegVesselName(), leg0a.getVesselName());
    	Assert.assertEquals(booking0.calcMainCarriageVesselName(), leg0b.getVesselName());

    	TransportLeg leg1a = newTransportLeg(BookingState.CONFIRM, TransportStageType.PreCarriage, placeOfReceipt0, placeOfDelivery0);
    	TransportLeg leg1b = newTransportLeg(BookingState.CONFIRM, TransportStageType.MainCarriage, placeOfReceipt0, placeOfDelivery0);
    	BookingDetail detail1 = newBookingDetailWithLocation(BookingState.CONFIRM, null, null, leg1a, leg1b);
    	Booking booking1 = new Booking(CollectionSupport.list(detail0, detail1));

    	// vessel/voyage comes from confirm
    	Assert.assertEquals(booking1.calcFirstLegConveyanceNumber(), leg1a.getConveyanceNumber());
    	Assert.assertEquals(booking1.calcMainCarriageConveyanceNumber(), leg1b.getConveyanceNumber());
    	Assert.assertEquals(booking1.calcFirstLegVesselName(), leg1a.getVesselName());
    	Assert.assertEquals(booking1.calcMainCarriageVesselName(), leg1b.getVesselName());
    	
    	// vessel/voyage comes from request when cancelled
    	BookingDetail detail2 = newBookingDetailWithLocation(BookingState.CANCEL, null, null, null);
    	Booking booking2 = new Booking(CollectionSupport.list(detail0, detail1, detail2));

    	Assert.assertEquals(booking2.calcFirstLegConveyanceNumber(), leg0a.getConveyanceNumber());
    	Assert.assertEquals(booking2.calcMainCarriageConveyanceNumber(), leg0b.getConveyanceNumber());
    	Assert.assertEquals(booking2.calcFirstLegVesselName(), leg0a.getVesselName());
    	Assert.assertEquals(booking2.calcMainCarriageVesselName(), leg0b.getVesselName());

    }
    
    @Test
    public void testCalcCarrierSourceBookingNumber() {
    	
    	String carrierSourceBookingNumber = TestSupport.genRandomString("CARRIER_SOURCE_BOOOKING_NUMBER_");
    	
    	BCReference ref0 = new BCReference(BCReferenceType.ConsigneeReferenceNumber, TestSupport.genRandomString("XXX_"));
    	BCReference ref1 = new BCReference(BCReferenceType.CarrierSourceBookingNumber, carrierSourceBookingNumber);
    	BCReference ref2 = new BCReference(BCReferenceType.BillOfLadingNumber, TestSupport.genRandomString("XXX_"));
    	
    	ConfirmPendingMessage confirm = new ConfirmPendingMessage();
    	confirm.setReferences(CollectionSupport.list(ref0, ref1, ref2));
    	
    	List<Contract> payloads = CollectionSupport.list(Mockito.mock(BookingRequestContract.class), 
    			Mockito.mock(ConfirmPendingMessage.class),
    			confirm,
    			Mockito.mock(DeclineReplaceMessage.class));
    	
    	List<BookingDetail> details = payloads.stream()
    			.map(x -> { BookingDetail detail = new BookingDetail(); detail.setPayload(x); return detail; })
    			.collect(Collectors.toList());
    	
    	Booking booking = new Booking(details);
    	
    	Assert.assertEquals(booking.calcCarrierSourceBookingNumber(), carrierSourceBookingNumber);
    	
    }
    
    @Test
    public void testIsEquivalentConfirm() throws Exception {
    	ConfirmPendingMessage p0 = TestSupport.getJsonResource("duplicate_confirm0.json", ConfirmPendingMessage.class);
    	BookingDetail detail0 = new BookingDetail(null, null, p0, new java.util.Date());

    	ConfirmPendingMessage p230 = TestSupport.getJsonResource("duplicate_confirm230.json", ConfirmPendingMessage.class);
    	
    	Assert.assertTrue(detail0.isEquivalent(p230));
    }
    
    @Test
    public void testIsEquivalent() throws Exception {
    	
    	String bookingId = TestSupport.genRandomString("BOOKING_");
    	String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_REFERENCE_");
    	BookingRequestContract request0 = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
    	BookingDetail detail0 = new BookingDetail(bookingId, inttraReferenceNumber, request0, new java.util.Date());
    	
    	// two identical messages are equivalent
    	BookingRequestContract request1 = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
    	Assert.assertTrue(detail0.isEquivalent(request1));
    	
    	// changing the ignored properties, still equivalent
    	BookingRequestContract request2 = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
    	request2.setMessageDate(new Date(LocalDateTime.now()));
    	request2.setCreationDate(new Date(LocalDateTime.now()));
    	request2.setPayloadID(TestSupport.genRandomString("PAYLOAD_ID"));
    	Assert.assertTrue(detail0.isEquivalent(request2));

    	// change any other property, not equivalent
    	BookingRequestContract request3 = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
    	request3.setCarrierReferenceNumber(TestSupport.genRandomString("CARRIER_REFERENCE_NUMBER_"));
    	Assert.assertFalse(detail0.isEquivalent(request3));
    }

    @Test
    public void testBookingHasDangerousGoods(){
        String bookingId = TestSupport.genRandomString("BOOKING_");
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_REFERENCE_");
        BookingRequestContract request0 = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
        request0.calcPackageDetails().stream().forEach(packageDetails -> {
            packageDetails.setDangerousGoods(null);
        });
        BookingDetail detail0 = new BookingDetail(bookingId, inttraReferenceNumber, request0, new java.util.Date());
        Booking booking0 = new Booking(detail0);
        Assert.assertNotNull(booking0);
        Assert.assertFalse(booking0.hasDangerousGoods());


        BookingRequestContract request1 = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
        List<PackageDetails> packageDetailsList = request1.calcPackageDetails();
        packageDetailsList.stream().forEach(packageDetails -> {
            packageDetails.setDangerousGoods(Collections.singletonList(DangerousGoods.builder().code(TestSupport.genRandomString("CODE_")).build()));
        });
        BookingDetail detail1 = new BookingDetail(bookingId, inttraReferenceNumber, request0, new java.util.Date());
        Booking booking1 = new Booking(detail1);
        Assert.assertNotNull(booking1);
        Assert.assertFalse(booking1.hasDangerousGoods());

    }

    @Test
    public void testCalcLatestShipperReferenceNumber() {
    	
        String bookingId = TestSupport.genRandomString("BOOKING_");
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_REFERENCE_");

    	String shipperReferenceNumberReq = TestSupport.genRandomString("SHIPPER_REF_");
    	String shipperReferenceNumberPending = TestSupport.genRandomString("SHIPPER_REF_");
    	String shipperReferenceNumberConfirm = TestSupport.genRandomString("SHIPPER_REF_");
    	String shipperReferenceNumberAmend = TestSupport.genRandomString("SHIPPER_REF_");

    	BookingRequestContract req = new BookingRequestContract();
    	req.setBookingState(BookingState.REQUEST);
    	req.addReference(new BRReference(BRReferenceType.ShipperReferenceNumber, shipperReferenceNumberReq));
    	BookingDetail detailReq = new BookingDetail(bookingId, inttraReferenceNumber, req, new java.util.Date());

    	ConfirmPendingMessage pending = new ConfirmPendingMessage();
    	pending.setBookingState(BookingState.PENDING);
    	pending.addReference(new BCReference(BCReferenceType.ShipperReferenceNumber, shipperReferenceNumberPending));
    	BookingDetail detailPending = new BookingDetail(bookingId, inttraReferenceNumber, pending, new java.util.Date());

    	ConfirmPendingMessage confirm = new ConfirmPendingMessage();
    	confirm.setBookingState(BookingState.PENDING);
    	confirm.addReference(new BCReference(BCReferenceType.ShipperReferenceNumber, shipperReferenceNumberConfirm));
    	BookingDetail detailConfirm = new BookingDetail(bookingId, inttraReferenceNumber, confirm, new java.util.Date());

    	BookingRequestContract amend = new BookingRequestContract();
    	amend.setBookingState(BookingState.AMEND);
    	amend.addReference(new BRReference(BRReferenceType.ShipperReferenceNumber, shipperReferenceNumberAmend));
    	BookingDetail detailAmend = new BookingDetail(bookingId, inttraReferenceNumber, amend, new java.util.Date());

    	Booking booking = new Booking(CollectionSupport.list(detailReq, detailPending, detailAmend, detailConfirm));
    	
    	List<String> shipperReferenceNumbers = booking.calcShipperReferenceNumbers();
    	
    	Assert.assertNotNull(shipperReferenceNumbers);
    	Assert.assertEquals(shipperReferenceNumbers.size(), 4);
    	Assert.assertTrue(shipperReferenceNumbers.contains(shipperReferenceNumberReq));
    	Assert.assertTrue(shipperReferenceNumbers.contains(shipperReferenceNumberPending));
    	Assert.assertTrue(shipperReferenceNumbers.contains(shipperReferenceNumberConfirm));
    	Assert.assertTrue(shipperReferenceNumbers.contains(shipperReferenceNumberAmend));
    	
    	String latestShipperReferenceNumber = booking.calcLatestShipperReferenceNumber();
    	
    	Assert.assertNotNull(latestShipperReferenceNumber);
    	Assert.assertEquals(latestShipperReferenceNumber, shipperReferenceNumberAmend);
    }
}
