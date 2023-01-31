package com.inttra.mercury.sefeed.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionReference;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MoveType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ReferenceType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportPISETransactionType;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportSEPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PILocationIdentifierType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIMatchedCoreTransactionType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIMatchedCoreTransactionsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartiesWithAccessType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISETransLocLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISETransLocLocationsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISETransLocType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISETransactionContentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISETransactionDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISETransactionPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIShortLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.SETransLocLocationTypeValues;
import com.inttra.mercury.sefeed.dao.StatusEventHeaderInfo;
import com.inttra.mercury.sefeed.elasticsearch.BLESSearch;
import com.inttra.mercury.sefeed.util.CContentVO;
import com.inttra.mercury.sefeed.util.CPartiesWithAccessVO;
import com.inttra.mercury.sefeed.util.CVisibilityConstants;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
public class SupplementationService {

    private final BLESSearch blESSearch;

    @Inject
    public SupplementationService(BLESSearch blESSearch) {
        this.blESSearch = blESSearch;
    }

    public void supplementStatusEventsExport(ExportSEPartInt exportSEPartInt, CContentVO contentVO,
                                             StatusEventHeaderInfo statusEventHeaderInfo,
                                             Booking booking) {
        try {
            if (exportSEPartInt != null) {

                PISETransactionContentType content = Optional.ofNullable(exportSEPartInt).map(ExportSEPartInt::getTransactions)
                        .map(ExportSEPartInt.Transactions::getTransaction)
                        .map(ExportPISETransactionType::getContent).orElse(null);

                if (content != null) {
                    List<PIMatchedCoreTransactionType> transactionTypeList = Optional.ofNullable(content).map(PISETransactionContentType::getProperties)
                            .map(PISETransactionPropertiesType::getMatchedCoreTransactions)
                            .map(PIMatchedCoreTransactionsType::getTransaction).orElse(Collections.emptyList());


                    // ES Get start
                    List<PIEventReferenceType> references = Optional.ofNullable(content.getDetails())
                            .map(PISETransactionDetailsType::getEventDetails)
                            .map(PIEventDetailsType::getEventReferences)
                            .map(PIEventDetailsType.EventReferences::getReference)
                            .orElse(Collections.emptyList());

                    String bookingNumber = null;
                    String blNumber = null;
                    for (PIEventReferenceType reference : references) {
                        if (PIEventReferenceTypeValues.BOOKING_NUMBER.equals(reference.getType())) {
                            bookingNumber = reference.getValue();
                        } else if (PIEventReferenceTypeValues.BILL_OF_LADING_NUMBER.equals(reference.getType())) {
                            blNumber = reference.getValue();
                        }
                    }
                    log.info("carrierId =>" + statusEventHeaderInfo.getCarrierId());
                    log.info("bookingNumber =>" + bookingNumber);
                    log.info("blNumber =>" + blNumber);
                    List<String> blCompanies = blESSearch.getBLCompanies(statusEventHeaderInfo.getCarrierId(),
                            bookingNumber, blNumber);
                    log.info("blCompanies =>" + blCompanies);
                    // ES Get end

                    List<PIPartyIdentifierType> partiesWithAccessList = Optional.ofNullable(content.getProperties())
                            .map(PISETransactionPropertiesType::getPartiesWithAccess)
                            .map(PIPartiesWithAccessType::getPartyIdentifier)
                            .orElse(Collections.emptyList());

                    //append bl companies
                    for (String company : blCompanies) {
                        boolean found = false;
                        for (PIPartyIdentifierType partyIdentifierType : partiesWithAccessList) {
                            if (partyIdentifierType.getRole() == null && company.equals(partyIdentifierType.getValue())) {
                                found = true;
                            }
                        }
                        if (!found) {
                            PIPartyIdentifierType partyIdentifierType = new PIPartyIdentifierType();
                            partyIdentifierType.setType(PIPartyIdentifierTypeValues.INTTRA_COMPANY_ID);
                            partyIdentifierType.setValue(company);
                            partiesWithAccessList.add(partyIdentifierType);


                            final CPartiesWithAccessVO party = new CPartiesWithAccessVO();
                            party.setPartyIdentifierType(CVisibilityConstants.INTTRA_COMPANY_ID);

                            final BigDecimal companyId = new BigDecimal(company);
                            if (null != companyId) {
                                party.setPartyIdentifierValue(companyId.toString());
                            }
                            contentVO.getProperties().getParties().add(party);

                        }
                    }

                    // set frieghtForwarderReferenceNumber
                    setReferences(booking, content);

                    // set final destination flag
                    setFinalDestination(booking, content);
                }
            }
        } catch (Exception ex) {
            log.info("Exception occured during Supplementation: ", ex);
            // do not break if supplementation fails.
        }
    }

    private void setFinalDestination(Booking booking, PISETransactionContentType content) {

        List<PISETransLocLocationType> seLocationDetails = Optional.ofNullable(content).map(PISETransactionContentType::getProperties)
                .map(PISETransactionPropertiesType::getTransport).map(PISETransLocType::getLocations)
                .map(PISETransLocLocationsType::getLocationDetails).orElse(Collections.emptyList());

        String finalLocationUnlocFromBooking = getFinalLocationUnloc(booking);

        if (seLocationDetails != null && !Strings.isNullOrEmpty(finalLocationUnlocFromBooking)) {
            seLocationDetails.stream().filter(Objects::nonNull).filter(loc -> SETransLocLocationTypeValues.PORT_OF_DISCHARGE.equals(loc.getLocationType()))
                    .filter(Objects::nonNull).forEach(seLoc -> {
                String unlocSE = getUnloc(seLoc);
                if (!Strings.isNullOrEmpty(unlocSE) && finalLocationUnlocFromBooking.equalsIgnoreCase(unlocSE)) {
                    seLoc.setFinalDestination(true);
                }
            });
        }
    }

    private String getFinalLocationUnloc(Booking booking) {
        if (booking != null && booking.getDetails() != null) {
            BookingDetail bkDetail = booking.getDetails().stream().filter(x -> BookingState.CONFIRM.equals(x.getState()))
                    .filter(Objects::nonNull).findFirst().orElse(null);

            if (bkDetail != null) {
                ConfirmPendingMessage confirmPendingMessage = (ConfirmPendingMessage) bkDetail.getPayload();
                EnrichedAttributes enrichedAttributes = bkDetail.getEnrichedAttributes();

                Location finalLocation = null;

                if (confirmPendingMessage != null) {
                    if (MoveType.DoorToDoor.equals(confirmPendingMessage.getMoveType()) || MoveType.PortToDoor.equals(confirmPendingMessage.getMoveType())) {
                        finalLocation = getFinalLocationForDoor(confirmPendingMessage);
                    } else if (MoveType.DoorToPort.equals(confirmPendingMessage.getMoveType()) || MoveType.PortToPort.equals(confirmPendingMessage.getMoveType())) {
                        finalLocation = getFinalLocationForPort(confirmPendingMessage);
                    }
                }

                return getUnloc(finalLocation, enrichedAttributes);
            }
        }
        return null;
    }

    /**
     * Final Location for Door-To-Port / Port-To-Port
     */
    private Location getFinalLocationForPort(ConfirmPendingMessage confirmPendingMessage) {
        if (confirmPendingMessage != null) {
            List<TransportLeg> transportLegs = confirmPendingMessage.calcTrasnportLegs();
            TransportLeg lastLeg = transportLegs != null && !transportLegs.isEmpty() ? transportLegs.get(transportLegs.size() - 1) : null;
            return lastLeg != null ? lastLeg.getEndLocation() : null;
        }
        return null;
    }

    /**
     * Final Location for Door-To-Door / Port-To-Door
     */
    private Location getFinalLocationForDoor(ConfirmPendingMessage confirmPendingMessage) {
        if (confirmPendingMessage != null) {
            List<TransportLeg> mainTransportLegs = confirmPendingMessage.calcTrasnportLegs().stream()
                    .filter(leg -> TransportStageType.MainCarriage.equals(leg.getStage()))
                    .collect(Collectors.toList());
            TransportLeg lastLeg = mainTransportLegs != null && !mainTransportLegs.isEmpty() ? mainTransportLegs.get(mainTransportLegs.size() - 1) : null;
            return lastLeg != null ? lastLeg.getEndLocation() : null;
        }
        return null;
    }

    private String getUnloc(Location location, EnrichedAttributes enrichedAttributes) {
        if (location != null && enrichedAttributes != null && enrichedAttributes.getTransactionLocationInfoList() != null) {
            return enrichedAttributes.getTransactionLocationInfoList().stream().filter(resolvedLoc ->
                    resolvedLoc.getIdentifierValue().equalsIgnoreCase(location.getIdentifierValue()) && resolvedLoc.getLocationIdentifierType().equals(location.getIdentifierType()))
                    .filter(Objects::nonNull).map(LocationAdditionalInfo::getGeography).filter(Objects::nonNull)
                    .map(Geography::getUnLocode).findFirst().orElse(null);
        }
        return null;
    }

    private String getUnloc(PISETransLocLocationType seLocation) {
        return Optional.ofNullable(seLocation).map(PISETransLocLocationType::getLocation)
                .map(PIShortLocationType::getLocationIdentifier).map(PILocationIdentifierType::getValue)
                .orElse(null);
    }

    private void setReferences(Booking booking, PISETransactionContentType content) {
        Contract latestCustomerContract = booking.getLatestCustomerContract();
        if (latestCustomerContract != null) {
            List<PIEventReferenceType> referenceList = Optional.ofNullable(content).map(PISETransactionContentType::getDetails)
                    .map(PISETransactionDetailsType::getEventDetails).map(PIEventDetailsType::getEventReferences)
                    .map(PIEventDetailsType.EventReferences::getReference).orElse(Collections.emptyList());

            setFrieghtForwarderReferenceNumber(referenceList, latestCustomerContract);
            setShipmentID(referenceList, booking);
        }
    }

    private void setFrieghtForwarderReferenceNumber(List<PIEventReferenceType> referenceList, Contract latestCustomerContract) {
        String frieghtForwarderReferenceNumber = getReferenceValue(ReferenceType.FreightForwarderRefNumber, latestCustomerContract.calcTransactionReferences());
        if (!Strings.isNullOrEmpty(frieghtForwarderReferenceNumber)) {
            if (referenceList != null) {
                PIEventReferenceType frieghtForwarderReference = referenceList.stream().filter(Objects::nonNull)
                        .filter(ref -> PIEventReferenceTypeValues.FREIGHT_FORWARDER_REF_NUMBER.equals(ref.getType()))
                        .findFirst().orElse(null);

                if (frieghtForwarderReference != null) {
                    frieghtForwarderReference.setValue(frieghtForwarderReferenceNumber);
                } else {
                    frieghtForwarderReference = new PIEventReferenceType();
                    frieghtForwarderReference.setType(PIEventReferenceTypeValues.FREIGHT_FORWARDER_REF_NUMBER);
                    frieghtForwarderReference.setValue(frieghtForwarderReferenceNumber);
                    referenceList.add(frieghtForwarderReference);
                }
            }
        }
    }

    private void setShipmentID(List<PIEventReferenceType> referenceList, Booking booking) {
        if (booking.getShipmentId() != null) {
            PIEventReferenceType shipmentIdReference = new PIEventReferenceType();
            shipmentIdReference.setType(PIEventReferenceTypeValues.SHIPMENT_ID);
            shipmentIdReference.setValue(booking.getShipmentId());
            referenceList.add(shipmentIdReference);
        }
    }

/*
    private String getInttraReferenceNumber(List<PIMatchedCoreTransactionType> transactionTypeList, PIMatchedTransactionTypeValues transactionType) {
        if (transactionTypeList != null && !transactionTypeList.isEmpty()) {
            return transactionTypeList.stream().filter(Objects::nonNull).filter(txn -> transactionType.equals(txn.getType()))
                    .filter(Objects::nonNull).map(PIMatchedCoreTransactionType::getIdentifiers).filter(Objects::nonNull)
                    .filter(identfier -> PIMatchedTransactionIdentifierTypeValues.INTTRA_REFERENCE.equals(identfier.getType()))
                    .filter(Objects::nonNull).map(PIMatchedTransactionIdentifiersType::getValue).findFirst().orElse(null);
        }
        return null;
    }
*/
    /*
    private Booking getBooking(String inttraReferenceNumber) {
        if (!Strings.isNullOrEmpty(inttraReferenceNumber)) {
            List<BookingDetail> bookingDetailList = bookingDao.findByInttraReferenceNumber(inttraReferenceNumber);
            if (bookingDetailList != null && !bookingDetailList.isEmpty()) {
                return new Booking(bookingDetailList);
            }
        }
        throw new RuntimeException("No Booking Found for inttraReferenceNumber - " + inttraReferenceNumber);
    }
    */

    private String getReferenceValue(ReferenceType referenceType, List<TransactionReference> referenceList) {
        if (referenceList != null && !referenceList.isEmpty() && referenceType != null) {
            return referenceList.stream().filter(Objects::nonNull).filter(ref -> ref.calcReferenceType().equals(referenceType.name()))
                    .map(TransactionReference::getReferenceValue).findFirst().orElse(null);
        }
        return null;
    }

}

