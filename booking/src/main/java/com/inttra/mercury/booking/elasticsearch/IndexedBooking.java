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

public class IndexedBooking {
	
	private Booking booking;

	public IndexedBooking(Booking booking) {
		this.booking = booking;
	}
	
	public Date getExpiresOn() {
		return booking.getExpiresOn();
	}
	
	public List<String> getCompanyIds() {
		return booking.calcAllParties().stream().map(x -> x.getPartyId()).collect(Collectors.toList());
	}
	
	// refer to numbered data elements defined at 
	// https://inttra.atlassian.net/wiki/spaces/TRIR/pages/101155090/Booking+Search
	
	public LocalDate getCreatedDateUtc() {
		return booking.calcCreatedDateUtc(); // 1
	}
	
	public LocalDate getLastModifiedDateUtc() {
		return booking.calcLastModifiedDateUtc(); // 2 
	}
	
	public BookingState getState() {
		return booking.calcState(); // 4
	}
	
	public String getBookerName() { 
		return booking.getBookerName(); // 5
	}
	
	public String getShipperName() {
		return booking.getShipperName(); // 6
	}
	
	public String getForwarderName() {
		return booking.getForwarderName(); // 7
	}
	
	public String getConsigneeName() {
		return booking.getConsigneeName(); // 8
	}
	
	public String getContractPartyName() {
		return booking.getContractPartyName(); // 9
	}
	
	public String getCarrierName() {
		return booking.getCarrierName(); // 10
	}
	
	public String getInttraReferenceNumber() {
		return booking.getBookingId(); // 11
	}
	
	public String getCarrierReferenceNumber() {
		return booking.getCarrierReferenceNumber(); // 12 
	}
	
	public String getContractNumber() {
		return booking.calcLastReferenceValue(x -> BCReferenceType.ContractNumber.toString().equals(x.calcReferenceType()) || 
				BRReferenceType.ContractNumber.toString().equals(x.calcReferenceType())); // 13
	}
	
	public List<String> getShipperReferenceNumbers() {
		return booking.calcReferenceValues(x -> BCReferenceType.ShipperReferenceNumber.toString().equals(x.calcReferenceType()) || 
				BRReferenceType.ShipperReferenceNumber.toString().equals(x.calcReferenceType())); // 14
	}
	
	public List<String> getForwarderReferenceNumbers() {
		return booking.calcReferenceValues(x -> BCReferenceType.FreightForwarderRefNumber.toString().equals(x.calcReferenceType()) || 
				BRReferenceType.FreightForwarderRefNumber.toString().equals(x.calcReferenceType())); // 15
	}

	public List<String> getPurchaseOrderNumbers() {
		return booking.calcReferenceValues(x -> BCReferenceType.PurchaseOrderNumber.toString().equals(x.calcReferenceType()) || 
				BRReferenceType.PurchaseOrderNumber.toString().equals(x.calcReferenceType())); // 16
	}

	public List<String> getBillOfLadingNumbers() {
		return booking.calcReferenceValues(x -> BCReferenceType.BillOfLadingNumber.toString().equals(x.calcReferenceType()) || 
				BRReferenceType.BillOfLadingNumber.toString().equals(x.calcReferenceType())); // 17
	}
	
	public String getTariffNumber() {
		return booking.calcLastReferenceValue(x -> BCReferenceType.FreightTariffNumber.toString().equals(x.calcReferenceType()) || 
				BRReferenceType.FreightTariffNumber.toString().equals(x.calcReferenceType())); // 18
	}
	
	public List<String> getContractPartyReferenceNumbers() {
		return booking.calcReferenceValues(x -> BCReferenceType.ContractPartyReferenceNumber.toString().equals(x.calcReferenceType()) || 
				BRReferenceType.ContractPartyReferenceNumber.toString().equals(x.calcReferenceType())); // 19
	}

	public List<String> getConsigneeReferenceNumbers() {
		return booking.calcReferenceValues(x -> BCReferenceType.ConsigneeReferenceNumber.toString().equals(x.calcReferenceType()) || 
				BRReferenceType.ConsigneeReferenceNumber.toString().equals(x.calcReferenceType())); // 20
	}
	
	public LocalDateTime getVgmCutoffDate() {
		return null; // 21 XXX
	}
	
	public LocalDateTime getDocumentationDueDate() {
		return null; // 22 XXX
	}

	public IndexedLocation getPortOfLoad() {
		Location location = booking.calcPortOfLoad(); 
		return location != null ? new IndexedLocation(location) : null; // 23
	}
	
	public LocalDateTime getPortOfLoadEstimatedDepartureDate() {
		return toLocalDateTime(booking.calcPortOfLoadEstimatedDepartureDate()); // 24
	}
	
	public LocalDateTime getPortOfLoadClosingDate() {
		return toLocalDateTime(booking.calcPortOfLoadClosingDate()); // 25
	}
	
	public IndexedLocation getPortOfDischarge() {
		Location location = booking.calcPortOfDischarge();
		return location != null ? new IndexedLocation(location) : null; // 26
	}
	
	public LocalDateTime getPortOfDischargeEstimatedArrivalDate() {
		return toLocalDateTime(booking.calcPortOfDischargeEstimatedArrivalDate()); // 27
	}
	
	public IndexedLocation getCarrierPortOfLoad() {
		Location location = booking.calcCarrierPortOfLoad();
		return location != null ? new IndexedLocation(location) : null; // 28
	}
	
	public LocalDateTime getCarrierPortOfLoadEstimatedDepartureDate() {
		return toLocalDateTime(booking.calcCarrierPortOfLoadEstimatedDepartureDate()); // 29
	}
	
	public LocalDateTime getCarrierPortOfLoadClosingDate() {
		return toLocalDateTime(booking.calcCarrierPortOfLoadEstimatedClosingDate()); // 30
	}

	public IndexedLocation getCarrierPortOfDischarge() {
		Location location = booking.calcCarrierPortOfDischarge();
		return location != null ? new IndexedLocation(location) : null; // 31
	}
	
	public LocalDateTime getCarrierPortOfDischargeEstimatedArrivalDate() {
		return toLocalDateTime(booking.calcCarrierPortOfDischargeEstimatedArrivalDate()); // 32
	}

	public String getCarrierVesselName() {
		return booking.calcCarrierVesselName(); // 33
	}
	
	public String getCarrierConveyanceNumber() {
		return booking.calcCarrierConveyanceNumber(); // 34
	}
	
	public IndexedLocation getPlaceOfReceipt() {
		Location location = booking.calcPlaceOfReceipt(); 
		return location != null ? new IndexedLocation(location) : null; // 35
	}
	
	public LocalDateTime getPlaceOfReceiptEstimatedDepartureDate() {
		return toLocalDateTime(booking.calcPlaceOfReceiptEstimatedDepartureDate()); // 36
	}

	public IndexedLocation getPlaceOfDelivery() {
		Location location = booking.calcPlaceOfDelivery(); 
		return location != null ? new IndexedLocation(location) : null; // 37
	}
	
	public LocalDateTime getPlaceOfDeliveryEstimatedArrivalDate() {
		return toLocalDateTime(booking.calcPlaceOfDeliveryEstimatedArrivalDate()); // 38
	}
	
	public String getParentInttraReferenceId() {
		return null; // XXX 39
	}
	
	public String getVesselName() {
		return booking.calcVesselName(); // 40
	}
	
	public String getConveyanceNumber() {
		return booking.calcConveyanceNumber(); // 41
	}

	public String getShipmentId() {
		return booking.getShipmentId(); // 42
	}
	
	public String getLastModifiedBy() {
		return booking.calcLastModifiedBy(); // 43
	}
	
	public boolean isInttraOriginated() {
		return true; // 44
	}
	
	// 45 not required?
	
	public Channel getChannel() {
		return booking.getChannel(); // 46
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
