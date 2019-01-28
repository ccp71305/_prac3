package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;

import java.util.ArrayList;
import java.util.List;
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

            //ShipmentId is present on outbound to Shippers.
            if (copyOfContract.getBookingStateValue().isCarrierStatus()) {
                BookingRequestContract requestAmend = booking.getLatestCustomerContract();
                if (requestAmend != null && requestAmend.getShipmentId() != null) {
                    if (copyOfContract.getBookingStateValue().isActive()) {
                        ConfirmPendingMessage message = (ConfirmPendingMessage) copyOfContract;
                        BCReference shipmentId = new BCReference(BCReferenceType.ShipmentID, requestAmend.getShipmentId());
                        message.addReference(shipmentId);
                    } else {
                        DeclineReplaceMessage message = (DeclineReplaceMessage) copyOfContract;
                        message.setShipmentId(requestAmend.getShipmentId());
                    }
                }
            }
            else { //OCBN on OB cancel to Carriers
                if(!copyOfContract.getBookingStateValue().isActive()){
                    CancelMessage cancelMessage = (CancelMessage) copyOfContract;
                    String carrierReferenceNumber = booking.calcCarrierReferenceNumber();
                    cancelMessage.setCarrierReferenceNumber(carrierReferenceNumber);
                }
            }

            supplementReferences(copyOfContract, booking);
        }
    }

    private static void supplementReferences(Contract copyOfContract, Booking booking) {
        // Confirm Reference Supplementation
        if (copyOfContract.getBookingStateValue() == BookingState.CONFIRM
            || copyOfContract.getBookingStateValue() == BookingState.PENDING
            || copyOfContract.getBookingStateValue() == BookingState.DECLINE
            || copyOfContract.getBookingStateValue() == BookingState.REPLACE) {

            // Supplementation for reference type - ShipmentId, SI, FF, ON, AGB
            Set<BCReference> allSupplementedReferences = booking.getDetails().stream()
                .map(BookingDetail::getPayload)
                .map(Contract::calcTransactionReferences)
                .flatMap(List::stream)
                .filter(r -> BCReferenceType.ContractPartyReferenceNumber.name().equals(r.calcReferenceType())
                    || BCReferenceType.FreightForwarderRefNumber.name().equals(r.calcReferenceType())
                    || BCReferenceType.PurchaseOrderNumber.name().equals(r.calcReferenceType())
                    || BCReferenceType.ShipperReferenceNumber.name().equals(r.calcReferenceType())
                    || BCReferenceType.ShipmentID.name().equals(r.calcReferenceType()))
                .map(r -> BCReference.builder()
                    .referenceType(BCReferenceType.valueOf(r.calcReferenceType()))
                    .referenceValue(r.getReferenceValue())
                    .build())
                .collect(Collectors.toSet());

            if (copyOfContract.getBookingStateValue() == BookingState.CONFIRM  || copyOfContract.getBookingStateValue() == BookingState.PENDING) {
                allSupplementedReferences.addAll(((ConfirmPendingMessage) copyOfContract).getReferences());
            }

            // Truncate if more than 98 (Note: Reserve 1 for INTTRA Reference)
            if (allSupplementedReferences.size() > 98) {
                // Shipment Id should not be discarded
                Set<BCReference> truncatedReferences = allSupplementedReferences.stream()
                    .filter(r -> isBookingNumberOrShipmentId(r))
                    .collect(Collectors.toSet());

                int retainSize = truncatedReferences.size();

                List<BCReference> otherReferences = allSupplementedReferences.stream()
                    .filter(r -> !isBookingNumberOrShipmentId(r))
                    .collect(Collectors.toList());

                for (int i = 0; i < 98 - retainSize && i < otherReferences.size(); i++) {
                    truncatedReferences.add(otherReferences.get(i));
                }

                allSupplementedReferences = truncatedReferences;
            }

            if (copyOfContract.getBookingStateValue() == BookingState.CONFIRM || copyOfContract.getBookingStateValue() == BookingState.PENDING) {
                ((ConfirmPendingMessage) copyOfContract).setReferences(new ArrayList<>(allSupplementedReferences));
            } else {
                ((DeclineReplaceMessage) copyOfContract).setReferences(new ArrayList<>(allSupplementedReferences));
            }
        }
    }

    private static boolean isBookingNumberOrShipmentId(BCReference reference) {
        return BCReferenceType.ShipmentID.name().equals(reference.calcReferenceType())
            || BCReferenceType.BookingNumber.name().equals(reference.calcReferenceType());
    }
}
