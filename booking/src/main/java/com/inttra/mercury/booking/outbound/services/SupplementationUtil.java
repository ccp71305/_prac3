package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class SupplementationUtil {
    
    static void supplementOutboundContract(Contract copyOfContract, Booking booking) {
        if (booking != null) {
            //ensure inttraReference is present.
            copyOfContract.setInttraReference(booking.getInttraReferenceNumber());

            //carrier of record is set in outbound.
            List<TransactionParty> parties = copyOfContract.getTransactionParties();
            if (parties != null) {
                TransactionParty carrier = booking.calcCarrier();
                for (int i=0; i<parties.size(); i++) {
                    TransactionParty curr = parties.get(i);
                    if (curr.getPartyRole().equals(PartyRole.Carrier.name())
                            && !curr.getPartyId().equals(carrier.getPartyId())) {
                        parties.set(i, carrier);
                        break;
                    }
                }
            }

            //OCBN on OB cancel to Carriers
            if(!copyOfContract.getBookingStateValue().isCarrierStatus() && !copyOfContract.getBookingStateValue().isActive()){
                CancelMessage cancelMessage = (CancelMessage) copyOfContract;
                String carrierReferenceNumber = booking.calcCarrierReferenceNumber();
                cancelMessage.setCarrierReferenceNumber(carrierReferenceNumber);
            }

            BookingRequestContract requestAmend = booking.getLatestCustomerContract();
            if (requestAmend != null && requestAmend.getShipmentId() != null) {
                if (copyOfContract.getBookingStateValue() == BookingState.CONFIRM || copyOfContract.getBookingStateValue() == BookingState.PENDING) {
                    ConfirmPendingMessage message = (ConfirmPendingMessage) copyOfContract;
                    BCReference shipmentId = new BCReference(BCReferenceType.ShipmentID, requestAmend.getShipmentId());
                    message.addReference(shipmentId);
                } else if (copyOfContract.getBookingStateValue() == BookingState.REPLACE || copyOfContract.getBookingStateValue() == BookingState.DECLINE) {
                    DeclineReplaceMessage message = (DeclineReplaceMessage) copyOfContract;
                    message.setShipmentId(requestAmend.getShipmentId());
                    BCReference shipmentId = new BCReference(BCReferenceType.ShipmentID, requestAmend.getShipmentId());
                    message.addReference(shipmentId);
                } else if (copyOfContract.getBookingStateValue() == BookingState.CANCEL) {
                    CancelMessage message = (CancelMessage) copyOfContract;
                    message.setShipmentId(requestAmend.getShipmentId());
                }
            }

            supplementReferences(copyOfContract, booking);
        }
    }

    /**
     * 1. Collect latest active contract from both carrier and customer
     * 2. Supplemented Reference type - ShipmentId, SI, FF, ON, AGB
     * 3. Merge with latest carrier message
     * 4. ShipmentId and bookingNumber should be on top
     */
    static void supplementReferences(Contract copyOfContract, Booking booking) {
        // Confirm Reference Supplementation
        if (copyOfContract.getBookingStateValue().isCarrierStatus()) {

            // Supplementation for reference type - ShipmentId, SI, FF, ON, AGB
            List<Contract> supplementedContracts = new ArrayList<>();
            supplementedContracts.add(booking.getLatestCustomerContract());
            supplementedContracts.add(booking.getLatestCustomerContract());

            List<BCReference> allSupplementedReferences = supplementedContracts.stream()
                .filter(Objects::nonNull)
                .map(Contract::calcTransactionReferences)
                .flatMap(List::stream)
                .filter(r -> BCReferenceType.ContractPartyReferenceNumber.name().equals(r.calcReferenceType())
                    || BCReferenceType.FreightForwarderRefNumber.name().equals(r.calcReferenceType())
                    || BCReferenceType.PurchaseOrderNumber.name().equals(r.calcReferenceType())
                    || BCReferenceType.ShipperReferenceNumber.name().equals(r.calcReferenceType()))
                .map(r -> BCReference.builder()
                    .referenceType(BCReferenceType.valueOf(r.calcReferenceType()))
                    .referenceValue(r.getReferenceValue())
                    .build())
                .collect(Collectors.toList());

            allSupplementedReferences = mergeAndRemoveDuplicate(copyOfContract, allSupplementedReferences);
            allSupplementedReferences = reorderReferences(allSupplementedReferences);

            if (copyOfContract.getBookingStateValue() == BookingState.CONFIRM || copyOfContract.getBookingStateValue() == BookingState.PENDING) {
                ((ConfirmPendingMessage) copyOfContract).setReferences(new ArrayList<>(allSupplementedReferences));
            } else {
                ((DeclineReplaceMessage) copyOfContract).setReferences(new ArrayList<>(allSupplementedReferences));
            }
        }
    }

    /**
     * Merge contract references and supplemented references
     * Remove duplicate and retain the order of references
     */
    private static List<BCReference> mergeAndRemoveDuplicate(Contract contract, List<BCReference> supplementedReferences) {
        List<BCReference> result = new ArrayList<>();
        Set<BCReference> unique = new HashSet<>();

        List<BCReference> contractReference;
        if (contract.getBookingStateValue() == BookingState.CONFIRM  || contract.getBookingStateValue() == BookingState.PENDING) {
            contractReference = ((ConfirmPendingMessage) contract).getReferences();
        } else {
            contractReference = ((DeclineReplaceMessage) contract).getReferences();
        }

        for (BCReference reference : contractReference) {
            if (!unique.contains(reference)) {
                unique.add(reference);
                result.add(reference);
            }
        }
        for (BCReference reference : supplementedReferences) {
            if (!unique.contains(reference)) {
                unique.add(reference);
                result.add(reference);
            }
        }
        return result;
    }

    /**
     * Put booking number and shipment id on top, otherwise they may got truncated
     */
    private static List<BCReference> reorderReferences(List<BCReference> allSupplementedReferences) {
        List<BCReference> reorderedReferences = allSupplementedReferences.stream()
            .filter(r -> isBookingNumberOrShipmentId(r))
            .collect(Collectors.toList());

        for (BCReference reference : allSupplementedReferences) {
            if (!isBookingNumberOrShipmentId(reference)) {
                reorderedReferences.add(reference);
            }
        }

        return reorderedReferences;
    }

    private static boolean isBookingNumberOrShipmentId(BCReference reference) {
        return BCReferenceType.ShipmentID.name().equals(reference.calcReferenceType())
            || BCReferenceType.BookingNumber.name().equals(reference.calcReferenceType());
    }
}
