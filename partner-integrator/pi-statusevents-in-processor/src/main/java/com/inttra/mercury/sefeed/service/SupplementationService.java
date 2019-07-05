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
import com.inttra.mercury.common.schema.visibility.export.v1.PIMatchedTransactionIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIMatchedTransactionIdentifiersType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIMatchedTransactionTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISETransLocLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISETransLocLocationsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISETransLocType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISETransactionContentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISETransactionDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISETransactionPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIShortLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.SETransLocLocationTypeValues;
import com.inttra.mercury.sefeed.dao.BookingDao;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
public class SupplementationService {

    @Inject
    public SupplementationService() {
    }

    public void supplementStatusEventsExport(ExportSEPartInt exportSEPartInt, Booking booking) {
        try {
            if (exportSEPartInt != null) {

                PISETransactionContentType content = Optional.ofNullable(exportSEPartInt).map(ExportSEPartInt::getTransactions)
                        .map(ExportSEPartInt.Transactions::getTransaction)
                        .map(ExportPISETransactionType::getContent).orElse(null);

                if (content != null) {
                    List<PIMatchedCoreTransactionType> transactionTypeList = Optional.ofNullable(content).map(PISETransactionContentType::getProperties)
                            .map(PISETransactionPropertiesType::getMatchedCoreTransactions)
                            .map(PIMatchedCoreTransactionsType::getTransaction).orElse(Collections.emptyList());


                    // get inttrareference number -- BOOKING
                    //String bookingInttraReferenceNumber = getInttraReferenceNumber(transactionTypeList, PIMatchedTransactionTypeValues.BOOKING);
                    //Booking booking = getBooking(bookingInttraReferenceNumber);

                    // set frieghtForwarderReferenceNumber
                    setFrieghtForwarderReferenceNumber(booking, content);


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
        if(booking != null && booking.getDetails() != null) {
            BookingDetail bkDetail = booking.getDetails().stream().filter(x -> BookingState.CONFIRM.equals(x.getState()))
                    .filter(Objects::nonNull).findFirst().orElse(null);

            if(bkDetail != null) {
                ConfirmPendingMessage confirmPendingMessage = (ConfirmPendingMessage) bkDetail.getPayload();
                EnrichedAttributes enrichedAttributes = bkDetail.getEnrichedAttributes();

                Location finalLocation = null;

                if(confirmPendingMessage != null) {
                    if(MoveType.DoorToDoor.equals(confirmPendingMessage.getMoveType()) || MoveType.PortToDoor.equals(confirmPendingMessage.getMoveType())) {
                        finalLocation = getFinalLocationForDoor(confirmPendingMessage);
                    }
                    else if(MoveType.DoorToPort.equals(confirmPendingMessage.getMoveType()) || MoveType.PortToPort.equals(confirmPendingMessage.getMoveType())) {
                        finalLocation =  getFinalLocationForPort(confirmPendingMessage);
                    }
                }

                return getUnloc(finalLocation, enrichedAttributes);
            }
        }
        return  null;
    }

    /**
     *  Final Location for Door-To-Port / Port-To-Port
     */
    private Location getFinalLocationForPort(ConfirmPendingMessage confirmPendingMessage) {
        if(confirmPendingMessage != null) {
            List<TransportLeg> transportLegsSorted = confirmPendingMessage.calcTrasnportLegs().stream()
                    .filter(transLeg -> transLeg.getSequenceNumber() != null)
                    .sorted(Comparator.comparing(TransportLeg::getSequenceNumber))
                    .collect(Collectors.toList());
            TransportLeg lastLeg = transportLegsSorted != null && !transportLegsSorted.isEmpty() ? transportLegsSorted.get(transportLegsSorted.size() - 1) : null;
            return lastLeg != null ? lastLeg.getEndLocation() : null;
        }
        return null;
    }

    /**
     *  Final Location for Door-To-Door / Port-To-Door
     */
    private Location  getFinalLocationForDoor(ConfirmPendingMessage confirmPendingMessage) {
        if(confirmPendingMessage != null ) {
            List<TransportLeg> transportLegsSorted = confirmPendingMessage.calcTrasnportLegs().stream()
                    .filter(leg -> TransportStageType.MainCarriage.equals(leg.getStage()))
                    .filter(transLeg -> transLeg.getSequenceNumber() != null)
                    .sorted(Comparator.comparing(TransportLeg::getSequenceNumber))
                    .collect(Collectors.toList());
            TransportLeg lastLeg = transportLegsSorted != null && !transportLegsSorted.isEmpty() ? transportLegsSorted.get(transportLegsSorted.size() - 1) : null;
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

    private void setFrieghtForwarderReferenceNumber(Booking booking, PISETransactionContentType content) {
        Contract latestCustomerContract = booking.getLatestCustomerContract();
        if (latestCustomerContract != null) {
            String frieghtForwarderReferenceNumber = getReferenceValue(ReferenceType.FreightForwarderRefNumber, latestCustomerContract.calcTransactionReferences());

            if (!Strings.isNullOrEmpty(frieghtForwarderReferenceNumber)) {
                List<PIEventReferenceType> referenceList = Optional.ofNullable(content).map(PISETransactionContentType::getDetails)
                        .map(PISETransactionDetailsType::getEventDetails).map(PIEventDetailsType::getEventReferences)
                        .map(PIEventDetailsType.EventReferences::getReference).orElse(Collections.emptyList());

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
