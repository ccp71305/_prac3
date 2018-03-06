package com.inttra.mercury.booking.elasticsearch;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class IndexedBooking implements Record {
	
	private Date expiresOn;
	
	private List<String> companyIds;
	
	private LocalDate createdDateUtc;
	
	private LocalDate lastModifiedDateUtc;
	
	private BookingState state;
	
	private String bookerName;
	
	private String shipperName;
	
	private String forwarderName;
	
	private String consigneeName;
	
	private String contractPartyName;
	
	private String carrierName;
	
	private String inttraReferenceNumber;
	
	private String carrierReferenceNumber;
	
	private String contractNumber;
	
	private List<String> shipperReferenceNumbers;
	
	private List<String> forwarderReferenceNumbers;
	
	private List<String> purchaseOrderNumbers;
	
	private List<String> billOfLadingNumbers;
	
	private String tariffNumber;
	
	private List<String> contractPartyReferenceNumbers;
	
	private List<String> consigneeReferenceNumbers;
	
	private LocalDateTime vgmCutoffDate;
	
	private LocalDateTime documentationDueDate;
	
	private IndexedLocation portOfLoad;
	
	private LocalDateTime portOfLoadEstimatedDepartureDate;
	
	private LocalDateTime portOfLoadClosingDate;
	
	private IndexedLocation portOfDischarge;
	
	private LocalDateTime portOfDischargeEstimatedArrivalDate;
	
	private IndexedLocation carrierPortOfLoad;

	private LocalDateTime carrierPortOfLoadEstimatedDepartureDate;
	
	private LocalDateTime carrierPortOfLoadClosingDate;
	
	private IndexedLocation carrierPortOfDischarge;
	
	private LocalDateTime carrierPortOfDischargeEstimatedArrivalDate;
	
	private String carrierVesselName;
	
	private String carrierConveyanceNumber;
	
	private IndexedLocation placeOfReceipt;
	
	private LocalDateTime placeOfReceiptEstimatedDepartureDate;
	
	private IndexedLocation placeOfDelivery;
	
	private LocalDateTime placeOfDeliveryEstimatedArrivalDate;

	private String parentInttraReferenceId;
	
	private String vesselName;
	
	private String conveyanceNumber;
	
	private String shipmentId;
	
	private String lastModifiedBy;
	
	private boolean inttraOriginated = true;
	
	private Channel channel;
	
	public IndexedBooking(Booking booking) {

		expiresOn = booking.getExpiresOn();
		companyIds = booking.calcAllParties().stream().map(x -> x.getPartyId()).collect(Collectors.toList());

		// refer to numbered data elements defined at 
		// https://inttra.atlassian.net/wiki/spaces/TRIR/pages/101155090/Booking+Search
		
		createdDateUtc = booking.calcCreatedDateUtc(); // 1
		lastModifiedDateUtc = booking.calcLastModifiedDateUtc(); // 2
		state = booking.calcState(); // 4
		bookerName = booking.getBookerName(); // 5
		shipperName = booking.getShipperName(); // 6
		forwarderName = booking.getForwarderName(); // 7
		consigneeName = booking.getConsigneeName(); // 8
		contractPartyName = booking.getContractPartyName(); // 9
		carrierName = booking.getCarrierName(); // 10
		inttraReferenceNumber = booking.getBookingId(); // 11
		carrierReferenceNumber = booking.getCarrierReferenceNumber(); // 12 
		contractNumber = booking.calcContractNumber(); // 13
		shipperReferenceNumbers = booking.calcShipperReferenceNumbers(); // 14
		forwarderReferenceNumbers = booking.calcForwarderReferenceNumbers(); // 15
		purchaseOrderNumbers = booking.calcPurchaseOrderNumbers(); // 16
		billOfLadingNumbers = booking.calcBillOfLadingNumbers(); // 17
		tariffNumber = booking.calcTariffNumber(); // 18
		contractPartyReferenceNumbers = booking.calcContractPartyReferenceNumbers(); // 19
		consigneeReferenceNumbers = booking.calcConsigneeReferenceNumbers(); // 20
		vgmCutoffDate = booking.calcVgmCutoffDate(); // 21
		documentationDueDate = booking.calcDocumentationDueDate(); // 22
		Location location = booking.calcPortOfLoad(); 
		portOfLoad = location != null ? new IndexedLocation(location) : null; // 23
		portOfLoadEstimatedDepartureDate = toLocalDateTime(booking.calcPortOfLoadEstimatedDepartureDate()); // 24
		portOfLoadClosingDate = toLocalDateTime(booking.calcPortOfLoadClosingDate()); // 25
		location = booking.calcPortOfDischarge();
		portOfDischarge = location != null ? new IndexedLocation(location) : null; // 26
		portOfDischargeEstimatedArrivalDate = toLocalDateTime(booking.calcPortOfDischargeEstimatedArrivalDate()); // 27
		location = booking.calcCarrierPortOfLoad();
		carrierPortOfLoad = location != null ? new IndexedLocation(location) : null; // 28
		carrierPortOfLoadEstimatedDepartureDate = toLocalDateTime(booking.calcCarrierPortOfLoadEstimatedDepartureDate()); // 29
		carrierPortOfLoadClosingDate = toLocalDateTime(booking.calcCarrierPortOfLoadEstimatedClosingDate()); // 30
		location = booking.calcCarrierPortOfDischarge();
		carrierPortOfDischarge = location != null ? new IndexedLocation(location) : null; // 31
		carrierPortOfDischargeEstimatedArrivalDate = toLocalDateTime(booking.calcCarrierPortOfDischargeEstimatedArrivalDate()); // 32
		carrierVesselName =  booking.calcCarrierVesselName(); // 33
		carrierConveyanceNumber = booking.calcCarrierConveyanceNumber(); // 34
		location = booking.calcPlaceOfReceipt(); 
		placeOfReceipt = location != null ? new IndexedLocation(location) : null; // 35
		placeOfReceiptEstimatedDepartureDate = toLocalDateTime(booking.calcPlaceOfReceiptEstimatedDepartureDate()); // 36
		location = booking.calcPlaceOfDelivery(); 
		placeOfDelivery = location != null ? new IndexedLocation(location) : null; // 37
		placeOfDeliveryEstimatedArrivalDate = toLocalDateTime(booking.calcPlaceOfDeliveryEstimatedArrivalDate()); // 38
		parentInttraReferenceId = booking.getParentBookingId(); // XXX 39
		vesselName = booking.calcVesselName(); // 40
		conveyanceNumber = booking.calcConveyanceNumber(); // 41
		shipmentId =  booking.getShipmentId(); // 42
		lastModifiedBy = booking.calcLastModifiedBy(); // 43
		inttraOriginated =  booking.isInttraOriginated(); // 44
		// 45 not required?
		channel = booking.getChannel(); // 46
	}
	
	@Override
	public String getId() {
		return getInttraReferenceNumber();
	}
	
	static LocalDateTime toLocalDateTime(LocationDate locationDate) {
		if (locationDate != null && locationDate.getDateFormat() != null && locationDate.getDateValue() != null) {
			return locationDate.getDateFormat().toLocalDateTime(locationDate.getDateValue());
		}
		else {
			return null;
		}
	}
	
}
