package com.inttra.mercury.booking.model;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.types.BCHaulageDateType;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulageDate;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionReference;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.model.MultiVersionAttributes;
import com.inttra.mercury.booking.outbound.model.NotificationCollector;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.util.CollectionSupport;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@Slf4j
public class Booking {

	static final String PARTYID_ROLE_FRMT = "%s_%s";

	public static final String EMPTY_STR = "";

	private List<BookingDetail> details = new ArrayList<BookingDetail>();

	public Booking(BookingDetail detail) {
		this.details.add(detail);
	}

	public Booking(List<BookingDetail> details) {
		this.details.addAll(details);
	}

	public void addDetail(BookingDetail detail) {
		details.add(detail);
	}

	public Set<Party> calcValidRequestParties() {
		return CollectionSupport.list(
				SimpleParty.builder().partyRole(PartyRole.Shipper).partyId(getShipperId()).partyName1(getShipperName()).build(),
				SimpleParty.builder().partyRole(PartyRole.Forwarder).partyId(getForwarderId()).partyName1(getForwarderName()).build(),
				SimpleParty.builder().partyRole(PartyRole.Booker).partyId(getBookerId()).partyName1(getBookerName()).build())
				.stream()
				.filter(x -> x.getPartyId() != null)
				.collect(Collectors.toSet());
	}

	public TransactionParty calcBooker() {
		if (details != null && !details.isEmpty()) {
            return details.get(0).getEnrichedAttributes().getResolvedParty(PartyRole.Booker);
		}
		throw new IllegalStateException("Cannot find Booker on a valid Booking!");
	}


	public TransactionParty calcCarrier() {
        if (details != null && !details.isEmpty()) {
            TransactionParty carrier = null;

            // Carrier can be changed up until the first confirm
            // depends on confirm to pending or decline to pending is invalid
            if (details.get(details.size() -1).getState() == BookingState.PENDING) {
                carrier = details.get(details.size() -1).getEnrichedAttributes().getResolvedParty(PartyRole.Carrier);
				fixAddressMess(carrier);
                return carrier;
            }
            for (BookingDetail detail : details) {
                if (detail.getState().isCarrierStatus() &&
                    (detail.getState() == BookingState.DECLINE || detail.getState() == BookingState.CONFIRM)
                    && detail.getEnrichedAttributes() != null) {
                    carrier = detail.getEnrichedAttributes().getResolvedParty(PartyRole.Carrier);
                    fixAddressMess(carrier);
                    return carrier;
                }
            }

            if (carrier == null) {
                // Falls on the first request's resolved party
                BookingDetail request = details.get(0);
                EnrichedAttributes enrichedAttributes = request.getEnrichedAttributes();
                if (enrichedAttributes != null) {
                    carrier = enrichedAttributes.getResolvedParty(PartyRole.Carrier);
                    if (carrier != null) {
                        return carrier;
                    } else {
                        // Should never happen but keep this to make test cases consistent
                        log.error("Enrichment party should never be null");
                        return (TransactionParty) request.getPayload().getCarrier();
                    }
                } else {
                    // Should never happen but keep this to make test cases consistent
                    log.error("Enrichment party should never be null");
                    return (TransactionParty) request.getPayload().getCarrier();
                }
            }
        }
        return null;
    }
    
    private void fixAddressMess(TransactionParty party) {
		if (party == null) {
			return;
		}
		
		Address address = party.getAddress();
		if (address != null) {
			if (address.getStreet01() != null) {
				address.setUnstructuredAddress01(address.getStreet01());
				address.setStreet01(null);
			}
			if (address.getStreet02() != null) {
				address.setUnstructuredAddress02(address.getStreet02());
				address.setStreet02(null);
			}
		}
	}

	public boolean isCoreBooking() {return CollectionSupport.firstOrNull(details, BookingDetail::isCoreBooking);}

	public BookingState calcState() {
		return CollectionSupport.lastOrNull(details, BookingDetail::getState);
	}

	public String getBookingId() {
		return CollectionSupport.firstOrNull(details, BookingDetail::getBookingId);
	}

	public String getInttraReferenceNumber() {
		return CollectionSupport.firstOrNull(details, BookingDetail::getInttraReferenceNumber);
	}

	public java.util.Date getExpiresOn() {
		return CollectionSupport.firstOrNull(details, BookingDetail::getExpiresOn);
	}

	public String getBookerId() {
		return CollectionSupport.firstOrNull(details, BookingDetail::getBookerId);
	}

	public String getBookerName() {
		return CollectionSupport.firstOrNull(details, BookingDetail::getBookerName);
	}

    public String getCarrierId() {
        Party carrier = calcCarrier();
        if (carrier != null && carrier.getPartyId() != null) {
            return carrier.getPartyId();
        } else if (details != null && !details.isEmpty()){
            return details.get(0).getCarrierId();
        } else {
            return null;
        }
    }

    public String getCarrierScac() {
        Party carrier = calcCarrier();
        if (carrier != null && carrier.getPartyScac() != null) {
            return carrier.getPartyScac();
        } else if (details != null && !details.isEmpty()){
            return details.get(0).getCarrierScac();
        } else {
            return null;
        }
    }

    public String getCarrierName() {
        Party carrier = calcCarrier();
        if (carrier != null && carrier.getPartyName() != null) {
            return carrier.getPartyName();
        } else if (details != null && !details.isEmpty()){
            return details.get(0).getCarrierName();
        } else {
            return null;
        }
    }

	public String getCarrierReferenceNumber() {
		return CollectionSupport.lastOrNull(details, BookingDetail::getCarrierReferenceNumber);
	}

	public String getShipmentId() {
		return CollectionSupport.lastOrNull(details, BookingDetail::getShipmentId);
	}

	public String getForwarderId() {
		return CollectionSupport.firstOrNull(details, BookingDetail::getForwarderId);
	}

	public String getForwarderName() {
		return CollectionSupport.firstOrNull(details, BookingDetail::getForwarderName);
	}

	public String getShipperId() {
		return CollectionSupport.firstOrNull(details, BookingDetail::getShipperId);
	}

	public String getShipperName() {
		return CollectionSupport.firstOrNull(details, BookingDetail::getShipperName);
	}

	public String getConsigneeId() {
		return CollectionSupport.lastOrNull(details, BookingDetail::getConsigneeId);
	}

	public String getConsigneeName() {
		return CollectionSupport.lastOrNull(details, BookingDetail::getConsigneeName);
	}

	public String getContractPartyId() {
		return CollectionSupport.lastOrNull(details, BookingDetail::getContractPartyId);
	}

	public String getContractPartyName() {
		return CollectionSupport.lastOrNull(details, BookingDetail::getContractPartyName);
	}

	public Channel getChannel() {
		return CollectionSupport.lastOrNull(details, BookingDetail::getChannel);
	}

	public OffsetDateTime calcCreatedDateUtc() {
		return CollectionSupport.firstOrNull(details, BookingDetail::getAudit).getCreatedDateUtc();
	}

	public String calcLastModifiedBy() {
		Audit a = CollectionSupport.lastOrNull(details, BookingDetail::getAudit);
		if (a != null) {
			return a.getCreatedBy();
		} else {
			return null;
		}
	}

	public OffsetDateTime calcLastModifiedDateUtc() {
		return CollectionSupport.lastOrNull(details, BookingDetail::getAudit).getCreatedDateUtc();
	}

	public List<TransportLeg> calcTransportLegs() {
		return calcTransportLegs(x -> true);
	}

	public List<TransportLeg> calcTransportLegs(Predicate<BookingDetail> filter) {
		return CollectionSupport.lastOrNull(details.stream()
				.filter(filter)
				.map(BookingDetail::getPayload)
				.collect(Collectors.toList()), Contract::calcTrasnportLegs);
	}

	public List<String> calcReferenceValues(Predicate<TransactionReference> filter) {
		return calcReferenceValues(filter, x -> true);
	}

	public List<String> calcReferenceValues(Predicate<TransactionReference> referenceFilter, Predicate<Contract> contractFilter) {
		return details.stream()
				.map(BookingDetail::getPayload)
				.filter(contractFilter)
				.flatMap(x -> Optional.ofNullable(x.calcTransactionReferences()).orElse(Collections.emptyList()).stream())
				.filter(referenceFilter)
				.map(TransactionReference::getReferenceValue)
				.collect(Collectors.toList());
	}

	public String calcLastReferenceValue(Predicate<TransactionReference> referenceFilter) {
		return calcLastReferenceValue(referenceFilter, x -> true);
	}

	public String calcLastReferenceValue(Predicate<TransactionReference> referenceFilter, Predicate<Contract> contractFilter) {
		List<String> referenceValues = calcReferenceValues(referenceFilter, contractFilter);
		if (referenceValues.isEmpty()) {
			return null;
		} else {
			return referenceValues.get(referenceValues.size() - 1);
		}
	}

	public List<Location> calcTransactionLocations(Predicate<BookingDetail> filter) {
		return details.stream()
				.filter(filter)
				.map(BookingDetail::getPayload)
				.flatMap(x -> Optional.ofNullable(x.getTransactionLocations()).orElse(Collections.emptyList()).stream())
				.collect(Collectors.toList());
	}

	public Location calcPortOfLoad() {
		Optional<TransportLeg> mainCarriageLeg = calcTransportLegs()
				.stream()
				.filter(x -> x.getStage() == TransportStageType.MainCarriage)
				.findFirst();
		return mainCarriageLeg.map(TransportLeg::getStartLocation).orElse(null);
	}

	public LocationDate calcPortOfLoadEarliestDepartureDate() {
		return calcLocationDate(calcPortOfLoad(), LocationDateType.EarliestDepartureDate);
	}

	public LocationDate calcPortOfLoadEstimatedDepartureDate() {
		return calcLocationDate(calcPortOfLoad(), LocationDateType.EstimatedDepartureDate);
	}

	public Location calcPortOfDischarge() {
		List<TransportLeg> mainCarriageLegs = calcTransportLegs()
				.stream()
				.filter(x -> x.getStage() == TransportStageType.MainCarriage)
				.collect(Collectors.toList());
		if (mainCarriageLegs != null && !mainCarriageLegs.isEmpty()) {
			Optional<TransportLeg> mainCarriageLeg = Optional.of(mainCarriageLegs.get(mainCarriageLegs.size() - 1));
			return mainCarriageLeg.map(TransportLeg::getEndLocation).orElse(null);
		} else {
			return null;
		}
	}  

	public LocationDate calcPortOfDischargeEstimatedArrivalDate() {
		return calcLocationDate(calcPortOfDischarge(), LocationDateType.EstimatedArrivalDate);
	}

	public LocationDate calcPortOfDischargeLatestDeliveryDate() {
		return calcLocationDate(calcPortOfDischarge(), LocationDateType.LatestDeliveryDate);
	}

	public Optional<TransportLeg> calcFirstTransportLeg() {
		BookingState state = calcState();
		return calcFirstTransportLeg(state);
	}
	
	public Optional<TransportLeg> calcFirstTransportLeg(BookingState state) {
		switch (state) {
		case CANCEL:
			return Optional.ofNullable(calcTransportLegs(x -> x.getState() == BookingState.REQUEST || x.getState() == BookingState.AMEND))
					.orElse(Collections.emptyList())
					.stream()
					.findFirst();
		default:
			return Optional.ofNullable(calcTransportLegs())
					.orElse(Collections.emptyList())
					.stream()
					.findFirst();
		}
	}

	public Optional<TransportLeg> calcMainCarriageTransportLeg() {
		BookingState state = calcState();
		return calcMainCarriageTransportLeg(state);
	}
	
	public Optional<TransportLeg> calcMainCarriageTransportLeg(BookingState state) {
		switch (state) {
		case CANCEL:
			return Optional.ofNullable(calcTransportLegs(x -> x.getState() == BookingState.REQUEST || x.getState() == BookingState.AMEND))
					.orElse(Collections.emptyList())
					.stream()
					.filter(x -> x.getStage() == TransportStageType.MainCarriage)
					.findFirst();
		default:
			return Optional.ofNullable(calcTransportLegs())
					.orElse(Collections.emptyList())
					.stream()
					.filter(x -> x.getStage() == TransportStageType.MainCarriage)
					.findFirst();
		}
	}

	public String calcMainCarriageVesselName() {
		return calcMainCarriageTransportLeg().map(TransportLeg::getVesselName).orElse(null);
	}
	
	public String calcFirstLegVesselName() {
		return calcFirstTransportLeg().map(TransportLeg::getVesselName).orElse(null);
	}

	public String calcMainCarriageConveyanceNumber() {
		return calcMainCarriageTransportLeg().map(TransportLeg::getConveyanceNumber).orElse(null);
	}

	public String calcFirstLegConveyanceNumber() {
		return calcFirstTransportLeg().map(TransportLeg::getConveyanceNumber).orElse(null);
	}

	public Location calcPlaceOfReceipt() {
		BookingState state = calcState();
		return calcPlaceOfReceipt(state);
	}
	
	public Location calcPlaceOfReceipt(BookingState state) {
		switch (state) {
		case REQUEST:
		case AMEND:
			List<Location> raLocations = calcTransactionLocations(x -> x.getState() == BookingState.REQUEST || x.getState() == BookingState.AMEND)
			.stream()
			.filter(x -> x.getLocationType() == LocationType.PlaceOfReceipt)
			.collect(Collectors.toList());
			if (raLocations != null && !raLocations.isEmpty()) {
				return raLocations.get(raLocations.size() - 1);
			} else {
				return null;
			}
		case PENDING:
		case CONFIRM:
			List<TransportLeg> legs = calcTransportLegs();
			if (legs != null && !legs.isEmpty()) {
				return legs.get(0).getStartLocation();
			} else {
				return calcPlaceOfReceipt(BookingState.REQUEST);
			}
		case CANCEL:
		case DECLINE:
		case REPLACE:
			List<Location> cdrLocations = calcTransactionLocations(x -> x.getState() == BookingState.REQUEST || x.getState() == BookingState.AMEND)
			.stream()
			.filter(x -> x.getLocationType() == LocationType.PlaceOfReceipt)
			.collect(Collectors.toList());
			if (cdrLocations != null && !cdrLocations.isEmpty()) {
				return cdrLocations.get(cdrLocations.size() - 1);
			} else {
				return null;
			}
		default:
			return null;
		}
	}

	public LocationDate calcPlaceOfReceiptEarliestDepartureDate() {
		return calcLocationDate(calcPlaceOfReceipt(), LocationDateType.EarliestDepartureDate);
	}
	
	public LocationDate calcPlaceOfReceiptEstimatedDepartureDate() {
		return calcLocationDate(calcPlaceOfReceipt(), LocationDateType.EstimatedDepartureDate);
	}

	public Location calcPlaceOfDelivery() {
		BookingState state = calcState();
		return calcPlaceOfDelivery(state);
	}
	public Location calcPlaceOfDelivery(BookingState state) {
		switch (state) {
		case REQUEST:
		case AMEND:
			List<Location> raLocations = calcTransactionLocations(x -> x.getState() == BookingState.REQUEST || x.getState() == BookingState.AMEND)
			.stream()
			.filter(x -> x.getLocationType() == LocationType.PlaceOfDelivery)
			.collect(Collectors.toList());
			if (raLocations != null && !raLocations.isEmpty()) {
				return raLocations.get(raLocations.size() - 1);
			} else {
				return null;
			}
		case PENDING:
		case CONFIRM:
			List<TransportLeg> legs = calcTransportLegs();
			if (legs != null && !legs.isEmpty()) {
				return legs.get(legs.size() - 1).getEndLocation();
			} else {
				return calcPlaceOfDelivery(BookingState.REQUEST);
			}
		case CANCEL:
		case DECLINE:
		case REPLACE:
			List<Location> cdrLocations = calcTransactionLocations(x -> x.getState() == BookingState.REQUEST || x.getState() == BookingState.AMEND)
			.stream()
			.filter(x -> x.getLocationType() == LocationType.PlaceOfDelivery)
			.collect(Collectors.toList());
			if (cdrLocations != null && !cdrLocations.isEmpty()) {
				return cdrLocations.get(cdrLocations.size() - 1);
			} else {
				return null;
			}
		default:
			return null;
		}
	}

	public LocationDate calcPlaceOfDeliveryEstimatedArrivalDate() {
		return calcLocationDate(calcPlaceOfDelivery(), LocationDateType.EstimatedArrivalDate);
	}

	public LocationDate calcPlaceOfDeliveryLatestDeliveryDate() {
		return calcLocationDate(calcPlaceOfDelivery(), LocationDateType.LatestDeliveryDate);
	}
	
	private LocationDate calcLocationDate(Location location, LocationDateType locationDateType) {
		if (location != null) {
			if (location.getLocationDate() != null
					&& location.getLocationDate().getType() != null
					&& location.getLocationDate().getType() == locationDateType) {
				return location.getLocationDate();
			}
		}
		return null;
	}

	public String calcLegSequenceNumber() {
		return calcMainCarriageTransportLeg().map(TransportLeg::getConveyanceNumber).orElse(null);
	}
	
	public String calcContractNumber() {
		return calcLastReferenceValue(x -> BCReferenceType.ContractNumber.toString().equals(x.calcReferenceType()) || 
				BRReferenceType.ContractNumber.toString().equals(x.calcReferenceType())); 
	}
	
	public List<String> calcShipperReferenceNumbers() {
		return calcReferenceValues(x -> BCReferenceType.ShipperReferenceNumber.toString().equals(x.calcReferenceType()) || 
				BRReferenceType.ShipperReferenceNumber.toString().equals(x.calcReferenceType())); 
	}
	
	public List<String> calcForwarderReferenceNumbers() {
		return calcReferenceValues(x -> BCReferenceType.FreightForwarderRefNumber.toString().equals(x.calcReferenceType()) || 
				BRReferenceType.FreightForwarderRefNumber.toString().equals(x.calcReferenceType())); 
	}
	
	public List<String> calcPurchaseOrderNumbers() {
		return calcReferenceValues(x -> BCReferenceType.PurchaseOrderNumber.toString().equals(x.calcReferenceType()) || 
				BRReferenceType.PurchaseOrderNumber.toString().equals(x.calcReferenceType()));
	}
	
	public List<String> calcBillOfLadingNumbers() {
		return calcReferenceValues(x -> BCReferenceType.BillOfLadingNumber.toString().equals(x.calcReferenceType()) || 
				BRReferenceType.BillOfLadingNumber.toString().equals(x.calcReferenceType()));
	}
	
	public String calcTariffNumber() {
		return calcLastReferenceValue(x -> BCReferenceType.FreightTariffNumber.toString().equals(x.calcReferenceType()) || 
				BRReferenceType.FreightTariffNumber.toString().equals(x.calcReferenceType()));
	}
	
	public List<String> calcContractPartyReferenceNumbers() {
		return calcReferenceValues(x -> BCReferenceType.ContractPartyReferenceNumber.toString().equals(x.calcReferenceType()) || 
				BRReferenceType.ContractPartyReferenceNumber.toString().equals(x.calcReferenceType()));
	}
	
	public List<String> calcConsigneeReferenceNumbers() {
		return calcReferenceValues(x -> BCReferenceType.ConsigneeReferenceNumber.toString().equals(x.calcReferenceType()) || 
				BRReferenceType.ConsigneeReferenceNumber.toString().equals(x.calcReferenceType()));
	}
	
	public LocationDate calcFirstLegCutoffDate() {
		return calcFirstTransportLeg().map(TransportLeg::getStartLocation).map(Location::getLocationDate).filter(x -> x.getType() == LocationDateType.EarliestDepartureDate).orElse(null); // XXX
	}
	
	public LocationDate calcMainCarriageCutoffDate() {
		return calcFirstTransportLeg().map(TransportLeg::getStartLocation).map(Location::getLocationDate).filter(x -> x.getType() == LocationDateType.EarliestDepartureDate).orElse(null); // XXX
	}
	
	public String calcParentInttraReferenceNumber() {
		return null; // XXX
	}
	
	public List<String> calcChildInttraReferenceNumbers() {
		return null; // XXX
	}
	
	public Date calcVgmCutoffDate() {
		return CollectionSupport.lastOrNull(details.stream().
				map(BookingDetail::getPayload)
				.collect(Collectors.toList()), Contract::calcVgmDueDate);
	}
	
	public Date calcDocumentationCutoffDate() {
		return CollectionSupport.lastOrNull(details.stream().
				map(BookingDetail::getPayload)
				.collect(Collectors.toList()), Contract::calcSiDueDate);
	}
	
	public String calcFullContainerDropoffLocation() {
		List<Equipment> equipment = calcEquipment(x -> x.getState() == BookingState.CONFIRM || x.getState() == BookingState.PENDING);
		if (equipment != null) {
			for (Equipment e : equipment) {
				EquipmentHaulage haulage = e.getHaulage();
				if (haulage != null) {
					List<HaulagePoint> points = haulage.getPoints();
					if (points != null) {
						for (HaulagePoint point : points) {
							TransactionParty party = point.getHaulageParty();
							if (party != null && party.calcPartyRole() == PartyRole.FullDropOFF) {
								return party.getPartyName();
							}
						}
					}
				}
			}
		}
		return null;
	}
	
	public List<Equipment> calcEquipment() {
		BookingState state = calcState();
		return calcEquipment(state);
	}
	
	public List<Equipment> calcEquipment(Predicate<BookingDetail> predicate) {
		return CollectionSupport.lastOrNull(details.stream().filter(predicate)
				.map(BookingDetail::getPayload)
				.collect(Collectors.toList()), Contract::calcEquipment);
	}
	
	public List<Equipment> calcEquipment(BookingState state) {
		switch (state) {
		case DECLINE:
		case CANCEL:
			return CollectionSupport.lastOrNull(details.stream().filter(x -> x.getState() == BookingState.REQUEST || x.getState() == BookingState.AMEND)
					.map(BookingDetail::getPayload)
					.collect(Collectors.toList()), Contract::calcEquipment);
		default:
			return CollectionSupport.lastOrNull(details.stream()
					.map(BookingDetail::getPayload)
					.collect(Collectors.toList()), Contract::calcEquipment);
		}
	}
	
	public Integer calcNumContainers() {
		return Optional.ofNullable(calcEquipment()).orElse(Collections.emptyList()).stream().collect(Collectors.summingInt(x -> x.getCount() != null ? x.getCount() : 0));
	}
	
	public Date calcFullContainerDropoffLocationCutoffDate() {
		List<Equipment> equipment = calcEquipment(x -> x.getState() == BookingState.CONFIRM || x.getState() == BookingState.PENDING);
		if (equipment != null) {
			for (Equipment e : equipment) {
				EquipmentHaulage haulage = e.getHaulage();
				if (haulage != null) {
					List<HaulagePoint> points = haulage.getPoints();
					if (points != null) {
						for (HaulagePoint point : points) {
							TransactionParty party = point.getHaulageParty();
							if (party != null && party.calcPartyRole() == PartyRole.FullDropOFF) {
								List<HaulageDate> dates = point.getDates();
								if (dates != null) {
									for (HaulageDate date : dates) {
										if (BCHaulageDateType.ClosingDate.toString().equals(date.getHaulageDateType())) { // ???
											return date;
										}
									}
								}
							}
						}
					}
				}
			}
		}
		return null;
	}
	
	public List<String> calcContainerTypes() {
		List<Equipment> equipment = calcEquipment();
		return Optional.ofNullable(equipment)
				.orElse(Collections.emptyList())
				.stream()
				.filter(x -> x.getEquipmentSizeCode() != null)
				.map(x -> x.getEquipmentSizeCode().getSizeCodeValue())
				.collect(Collectors.toList());
	}
	
	public String calcCreatedBy() {
		return Optional.ofNullable(CollectionSupport.firstOrNull(details, BookingDetail::getAudit)).map(Audit::getCreatedBy).orElse(null);
	}
	
	public String calcCreatedByFullName() {
		return Optional.ofNullable(CollectionSupport.firstOrNull(details, BookingDetail::getAudit)).map(Audit::getCreatedByFullName).orElse(null);
	}
		
	public List<LocationAdditionalInfo> calcEnrichedLocations() {
		return CollectionSupport.flatten(
				CollectionSupport.allOrEmptyList(
						CollectionSupport.allOrEmptyList(details, BookingDetail::getEnrichedAttributes),
						EnrichedAttributes::getTransactionLocationInfoList));
	}
	
	public LocationAdditionalInfo calcEnrichedLocation(Location location) {
		if (location != null) {
		List<LocationAdditionalInfo> enrichedLocations = calcEnrichedLocations();
		return Optional.ofNullable(enrichedLocations)
				.orElse(Collections.emptyList())
				.stream()
				.filter(x -> x.getIdentifierValue() != null && 
				x.getIdentifierValue().equalsIgnoreCase(location.getIdentifierValue()) &&
				x.getLocationType() == location.getLocationType())
				.findFirst()
				.orElse(null);
		} else {
			return null;
		}
	}
	
	public TransactionParty calcEnrichedParty(PartyRole partyRole) {
		for (int i = details.size() - 1; i >= 0; i--) {
			BookingDetail detail = details.get(i);
			EnrichedAttributes enrichedAttributes = detail.getEnrichedAttributes();
			if (enrichedAttributes != null) {
				List<TransactionParty> parties = enrichedAttributes.getTransactionPartyList();
				if (parties != null) {
					Optional<TransactionParty> carrier = parties.stream()
							.filter(x -> String.valueOf(partyRole).equals(x.getPartyRole()))
							.findFirst();
					if (carrier.isPresent()) {
						return carrier.get();
					}
				}
			}
		}
		return null;
	}
	
	public List<TransactionParty> calcAllHeaderPartiesFromEnrichedAttributes() {
		if (!details.isEmpty()) {
			BookingDetail lastVersion = details.get(details.size() - 1);
			MultiVersionAttributes multiVersionAttributes = lastVersion.getEnrichedAttributes().getMultiVersionAttributes();
			
			if (multiVersionAttributes.hasCodedParties()) {
				log.info("Number of coded parties is {} across all booking versions for booking id = {}, sequence number = {} and InttraReference number = {}"
					,multiVersionAttributes.numberOfCodedParties(), lastVersion.getBookingId(), lastVersion.getSequenceNumber(), lastVersion.getInttraReferenceNumber());
				
				log.info("Number of non-coded parties is {} across all booking versions for booking id = {}, sequence number = {} and InttraReference number = {}"
					,multiVersionAttributes.numberOfNonCodedParties(), lastVersion.getBookingId(), lastVersion.getSequenceNumber(), lastVersion.getInttraReferenceNumber());
				
				return multiVersionAttributes.getAllParties().collect(Collectors.toList());
			} else { 
				log.error("Coded Parties not found in MultiversionAttributes for Booking Detail having booking id = {} ,sequence number = {}, InttraReference number = {}", 
					lastVersion.getBookingId(), lastVersion.getSequenceNumber(), lastVersion.getInttraReferenceNumber());
			}
		}
		return Collections.emptyList();
	}
	
	public List<NotificationCollector> calcAllPushNotificationsFromEnrichedAttributes() {
		if (!details.isEmpty()) {
			BookingDetail lastVersion = details.get(details.size() -1);
			MultiVersionAttributes mva = lastVersion.getEnrichedAttributes().getMultiVersionAttributes();
			if (mva.hasPushNotificationDetails()) {
				log.info("Number of push notifications found is {} across all booking versions for booking id = {}, sequence number = {} and InttraReference number = {}"
					,mva.numOfPushNotificationRecords(), lastVersion.getBookingId(), lastVersion.getSequenceNumber(), lastVersion.getInttraReferenceNumber());
				return mva.getAllPushNotifications().collect(Collectors.toList());
			}
		}
		return Collections.emptyList();
	}

	public List<TransactionParty> calcAllHeaderParties() {
		Map<String, TransactionParty> transactionPartyMap = new HashMap<>();
		for (int index = 0; index < details.size(); index++) {
			Contract contract = details.get(index).getPayload();
			EnrichedAttributes enrichedAttributes = details.get(index).getEnrichedAttributes();

			for (TransactionParty party : contract.getTransactionParties()) {
				TransactionParty transactionParty = enrichedAttributes.getResolvedParty(party.calcPartyRole());

				// Incase party identifier is not provided.
				if (transactionParty == null) {
					transactionParty = TransactionParty.builder().partyRole(party.getPartyRole())
							.build();
				}

				// set the contacts from source.
				transactionParty.setContacts(party.getContacts());

				String mapKey = String.format(PARTYID_ROLE_FRMT, Strings.nullToEmpty(transactionParty.getPartyId()),
						transactionParty.calcPartyRole().toString());

				// For Carrier push notification, always get the latest TransactionParty from the carrier transaction
				if (PartyRole.Carrier.equals(party.calcPartyRole()) && contract.getBookingStateValue().isCarrierStatus()) {
					transactionPartyMap.put(mapKey, transactionParty);
				} else {
					if (!transactionPartyMap.containsKey(mapKey)) {
						transactionPartyMap.put(mapKey, transactionParty);
					} else {
						// override the party if the latest party has notification email address.
						if (!transactionParty.getPushNotificationEmailAddresses().isEmpty()) {
							transactionPartyMap.put(mapKey, transactionParty);
						}
					}
				}
			}
		}
		return transactionPartyMap.values().stream().collect(Collectors.toList());
	}

	public Set<String> calcAllCompanyIdsWithAccess() {
				
		final Set<BookingState> states = CollectionSupport.set(BookingState.REQUEST, BookingState.PENDING, BookingState.CONFIRM, BookingState.AMEND, BookingState.DECLINE);
		Set<String> allCompaniesAccess = details.stream()
		.filter(x -> states.contains(x.getState()))
		.map(x -> x.getEnrichedAttributes())
		.filter(x -> x != null)
		.map(x -> x.getTransactionPartyList())
		.filter(x -> x != null)
		.flatMap(x -> x.stream())
		.filter(x -> !String.valueOf(PartyRole.Carrier).equals(x.getPartyRole()))
		.map(x -> x.getPartyINTTRACompanyId())
		.filter(x -> x != null)
		.collect(Collectors.toSet());
		
		allCompaniesAccess.add(calcCarrier().getPartyId());

		//Allow Inttra Employees to view Bookings. 
		allCompaniesAccess.add("1000");

		return allCompaniesAccess;
	}

	public BookingDetail getLatestCustomerBookingDetail() {
		List<BookingDetail> bookingDetailList = getCustomerBookingDetails();
		if(bookingDetailList != null && !bookingDetailList.isEmpty()) {
	        return bookingDetailList.get(bookingDetailList.size() - 1);
        }
        return null;
    }

	public BookingDetail getEarliestCustomerBookingDetail() {
		List<BookingDetail> bookingDetailList = getCustomerBookingDetails();
		if(bookingDetailList != null && !bookingDetailList.isEmpty()) {
			return bookingDetailList.get(0);
		}
		return null;
	}

	private List<BookingDetail> getCustomerBookingDetails() {
		final List<BookingState> requestAmendStateList = Arrays.asList(BookingState.REQUEST, BookingState.AMEND);
		List<BookingDetail> bookingDetailList = details.stream().filter(detail -> requestAmendStateList.contains(detail.getState()))
			.collect(Collectors.toList());
		return bookingDetailList;
	}

	public BookingDetail getLatestCarrierBookingDetail() {

		// get Latest Active Booking Details (Pending, confirm)
		List<BookingDetail> bookingDetailList = details.stream()
				.filter(x -> x.getState().isCarrierStatus() && x.getState().isActive()).collect(Collectors.toList());
		return (bookingDetailList != null && !bookingDetailList.isEmpty() ?
				bookingDetailList.get(bookingDetailList.size() -1) : null);
	}
	
	public String calcCarrierReferenceNumber() {
		return CollectionSupport.lastOrNull(details, BookingDetail::getCarrierReferenceNumber);
	}

	public String getOriginalInttraReferenceNumber() {
		return CollectionSupport.lastOrNull(details, BookingDetail::getOriginalInttraReferenceNumber);
	}
	
	public String calcCarrierSourceBookingNumber() {
		return CollectionSupport.lastOrNull(details, x -> x.getPayload().calcCarrierSourceBookingNumber());
	}
	
	public boolean isEquivalent(Contract contract) {
		if (!details.isEmpty()) {
			BookingDetail last = details.get(details.size() - 1);
			return last.getState() == contract.getBookingStateValue() && last.isEquivalent(contract);
		} else {
			return false;
		}
	}
	
	public BookingRequestContract getLatestCustomerContract() {

		// get Latest Active Booking Details (Request, Amend)
		List<BookingDetail> bookingDetailList = details.stream()
				.filter(x -> !x.getState().isCarrierStatus() && x.getState().isActive()).collect(Collectors.toList());
		return (BookingRequestContract)(bookingDetailList != null && !bookingDetailList.isEmpty() ?
				bookingDetailList.get(bookingDetailList.size() -1).getPayload() : null);
	}

	public ConfirmPendingMessage getLatestCarrierContract() {

		// get Latest Active Booking Details (Pending, confirm)
		List<BookingDetail> bookingDetailList = details.stream()
				.filter(x -> x.getState().isCarrierStatus() && x.getState().isActive()).collect(Collectors.toList());
		return (ConfirmPendingMessage)(bookingDetailList != null && !bookingDetailList.isEmpty() ?
				bookingDetailList.get(bookingDetailList.size() -1).getPayload() : null);
	}

	public boolean hasDangerousGoods() {
        try {
            Contract latestCustomerContract = getLatestCustomerContract();
            if(latestCustomerContract != null) {
                return latestCustomerContract.calcPackageDetails().stream().anyMatch(PackageDetails::hasDangerousGoods);
            }
        } catch (Exception ex) {
			log.error("Error while checking dangerous goods in booking contract", ex);
            return false;
        }
        return false;
    }

	public boolean isNonInttraBooking() {
		return CollectionSupport.firstOrNull(details, x -> x.isNonInttraBooking());
	}
	
	public String calcLatestShipperReferenceNumber() {
		return calcLastReferenceValue(
				x -> String.valueOf(BRReferenceType.ShipperReferenceNumber).equals(x.calcReferenceType()),
				y -> !y.getBookingStateValue().isCarrierStatus());
	}

	public static String getWorkflowId(MetaData metadata){
		if(metadata != null && metadata.getWorkflowId()!=null){
			return metadata.getWorkflowId();
		}
		return EMPTY_STR;
	}


	public TransactionParty calcLatestCustomerVersionPartyByRole(PartyRole partyRole){

		Contract latestCustomerContract = getLatestCustomerContract();
		if(latestCustomerContract != null) {
			List<TransactionParty> custVersionParties = latestCustomerContract.getTransactionParties();
			if(custVersionParties != null){
				return custVersionParties.stream().
						filter(contractParty -> contractParty.getPartyRole().equals(partyRole.toString()))
						.findAny().orElse(null);
			}
		}
		return null;
	}

	public TransactionParty calcCustomerVersionPartyByRole(PartyRole partyRole) {

		// get Latest Active Booking Details (Request, Amend)
		List<BookingDetail> bookingDetailList = details.stream()
				.filter(x -> !x.getState().isCarrierStatus() && x.getState().isActive()).collect(Collectors.toList());
		Collections.reverse(bookingDetailList);
		if(bookingDetailList != null) {
			for(BookingDetail custVersion : bookingDetailList){

				if (custVersion != null && custVersion.getPayload() != null) {
					List<TransactionParty> custVersionParties = custVersion.getPayload().getTransactionParties();
					if (custVersionParties != null) {
						TransactionParty party =  custVersionParties.stream().
								filter(contractParty -> contractParty.getPartyRole().equals(partyRole.toString()))
								.findAny().orElse(null);
						if(party != null){
							return party;
						}
					}
				}
			}
		}
		return null;
	}

}
